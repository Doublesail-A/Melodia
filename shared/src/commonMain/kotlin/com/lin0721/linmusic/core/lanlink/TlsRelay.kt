package com.lin0721.linmusic.core.lanlink

import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

@kotlinx.serialization.Serializable
data class RelayConfig(val host: String, val port: Int, val token: String) {
    init {
        require(host.length in 1..253 && host.split('.').all { label ->
            label.matches(Regex("[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?"))
        })
        require(port in 1..65535)
        require(token.matches(Regex("[A-Za-z0-9_-]{32,128}")))
    }

    override fun toString() = "RelayConfig(redacted)"
}

/** A rendezvous only. The normal paired-device authentication still runs over this socket. */
internal fun openRelay(raw: Socket, config: RelayConfig, desktopId: String, listen: Boolean): Socket {
    if (!desktopId.matches(Regex("[A-Za-z0-9_-]{1,128}"))) throw IOException("Invalid device ID")
    raw.connect(InetSocketAddress(config.host, config.port), 5000)
    raw.soTimeout = 8000
    val tls = (SSLSocketFactory.getDefault() as SSLSocketFactory)
        .createSocket(raw, config.host, config.port, true) as SSLSocket
    try {
        tls.sslParameters = tls.sslParameters.apply { endpointIdentificationAlgorithm = "HTTPS" }
        tls.startHandshake()
        val role = if (listen) "HOST" else "JOIN"
        tls.outputStream.write("$role $desktopId ${config.token}\n".toByteArray(Charsets.US_ASCII))
        tls.outputStream.flush()
        if (listen) tls.soTimeout = 65000
        if (tls.inputStream.read() != 1) throw IOException("Relay unavailable")
        return tls
    } catch (e: Exception) {
        runCatching { tls.close() }
        throw e
    }
}
