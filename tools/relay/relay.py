"""Self-hosted rendezvous for previously paired Melodia devices. Python 3.11+."""
import asyncio
import contextlib
import os
import re
import secrets
import ssl


async def pipe(reader, writer):
    while chunk := await reader.read(65536):
        writer.write(chunk)
        await writer.drain()


class Relay:
    def __init__(self, token):
        if not re.fullmatch(r"[A-Za-z0-9_-]{32,128}", token):
            raise ValueError("Set MELODIA_TOKEN to a 32–128 character random URL-safe token")
        self.token = token.encode("ascii")
        self.waiting = {}
        self.clients = 0

    async def handle(self, reader, writer):
        self.clients += 1
        try:
            if self.clients > 64:
                return
            header = await asyncio.wait_for(reader.readline(), 8)
            match = re.fullmatch(rb"(HOST|JOIN) ([A-Za-z0-9_-]{1,128}) ([A-Za-z0-9_-]{32,128})\n", header)
            if not match or not secrets.compare_digest(match[3], self.token):
                return
            channel = match[2]
            if match[1] == b"HOST":
                if channel in self.waiting:
                    return
                ready = asyncio.get_running_loop().create_future()
                self.waiting[channel] = ready
                try:
                    peer_reader, peer_writer, done = await asyncio.wait_for(ready, 55)
                finally:
                    if self.waiting.get(channel) is ready:
                        self.waiting.pop(channel)
                try:
                    writer.write(b"\x01")
                    peer_writer.write(b"\x01")
                    tasks = [asyncio.create_task(pipe(reader, peer_writer)),
                             asyncio.create_task(pipe(peer_reader, writer))]
                    try:
                        await asyncio.wait(tasks, return_when=asyncio.FIRST_COMPLETED)
                    finally:
                        for task in tasks:
                            task.cancel()
                        await asyncio.gather(*tasks, return_exceptions=True)
                finally:
                    if not done.done():
                        done.set_result(None)
            else:
                ready = self.waiting.pop(channel, None)
                if ready is None or ready.done():
                    return
                done = asyncio.get_running_loop().create_future()
                ready.set_result((reader, writer, done))
                await done
        except (ConnectionError, ValueError, TimeoutError, ssl.SSLError):
            pass
        finally:
            self.clients -= 1
            writer.close()
            with contextlib.suppress(OSError, TimeoutError):
                await asyncio.wait_for(writer.wait_closed(), 2)


async def main():
    tls = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.minimum_version = ssl.TLSVersion.TLSv1_2
    tls.load_cert_chain(os.environ["MELODIA_CERT"], os.environ["MELODIA_KEY"])
    relay = Relay(os.environ["MELODIA_TOKEN"])
    server = await asyncio.start_server(relay.handle, os.getenv("MELODIA_BIND", "0.0.0.0"),
                                        int(os.getenv("MELODIA_PORT", "9443")),
                                        ssl=tls, ssl_handshake_timeout=8, limit=512)
    async with server:
        await server.serve_forever()


if __name__ == "__main__":
    asyncio.run(main())
