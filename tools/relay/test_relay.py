import asyncio
import os
import ssl
import unittest

from relay import Relay


class RelayTest(unittest.IsolatedAsyncioTestCase):
    async def asyncSetUp(self):
        self.tls = None
        context = None
        if os.getenv("TEST_CERT"):
            context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
            context.load_cert_chain(os.environ["TEST_CERT"], os.environ["TEST_KEY"])
            self.tls = ssl.create_default_context(cafile=os.environ["TEST_CERT"])
        self.token = "a" * 40
        self.relay = Relay(self.token)
        self.server = await asyncio.start_server(self.relay.handle, "127.0.0.1", 0, ssl=context, limit=512)
        self.port = self.server.sockets[0].getsockname()[1]
        self.writers = []

    async def asyncTearDown(self):
        for w in self.writers:
            w.close()
        self.server.close()
        await self.server.wait_closed()

    async def connect(self, role, token=None, channel="desktop"):
        reader, writer = await asyncio.open_connection("127.0.0.1", self.port, ssl=self.tls)
        self.writers.append(writer)
        writer.write(f"{role} {channel} {token or self.token}\n".encode())
        await writer.drain()
        return reader, writer

    async def test_forward_and_cleanup(self):
        async with asyncio.timeout(5):
            host, desktop = await self.connect("HOST")
            while not self.relay.waiting:
                await asyncio.sleep(0.01)
            for role, token, channel in [("JOIN", "b" * 40, "desktop"), ("JOIN", None, "other"),
                                         ("PAIR", None, "desktop"), ("HOST", None, "desktop")]:
                invalid, _ = await self.connect(role, token, channel)
                self.assertEqual(await invalid.read(), b"")
            join, mobile = await self.connect("JOIN")
            self.assertEqual(await host.readexactly(1), b"\x01")
            self.assertEqual(await join.readexactly(1), b"\x01")
            data = bytes(range(256)) * 1024
            desktop.write(data)
            self.assertEqual(await join.readexactly(len(data)), data)
            mobile.write(b"reply")
            self.assertEqual(await host.readexactly(5), b"reply")
            desktop.close()
            self.assertEqual(await join.read(), b"")
            self.assertFalse(self.relay.waiting)
