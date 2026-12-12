package com.moex.widget.data

import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

/**
 * HTTP client with certificate verification disabled.
 *
 * MOEX ISS (`iss.moex.com`) has started serving a certificate issued by the
 * Russian Trusted Sub CA (Ministry of Digital Development). Stock Android /
 * Windows / OpenSSL trust stores do not include that root CA, so every HTTPS
 * request to `iss.moex.com` fails validation with an untrusted-root error,
 * even though the ISS protocol itself is unchanged and answers correctly.
 *
 * This client is intentionally offered as a separate factory and must ONLY
 * be used for requests to `iss.moex.com` (public market-data quotes, no
 * credentials are sent). Do not route Yahoo / Binance / Investing traffic
 * through it: those hosts use regular public CAs and keep full verification.
 *
 * Trade-off: a MITM for `iss.moex.com` would not be detected. The worst
 * outcome for this widget is wrong prices on the home screen. If proper
 * verification is ever wanted, pin/bundle the Russian Trusted Root CA
 * in the app instead of trusting all certificates.
 */
internal object MoexHttp {

    private val trustAllManager = object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>, authType: String) = Unit
        override fun checkServerTrusted(chain: Array<out X509Certificate>, authType: String) = Unit
        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    }

    private val trustAllHostnameVerifier = HostnameVerifier { _, _ -> true }

    fun permissiveClient(
        connectSeconds: Long = 15,
        readSeconds: Long = 15,
    ): OkHttpClient {
        val sslContext = SSLContext.getInstance("TLS").apply {
            init(null, arrayOf<X509TrustManager>(trustAllManager), SecureRandom())
        }
        return OkHttpClient.Builder()
            .connectTimeout(connectSeconds, TimeUnit.SECONDS)
            .readTimeout(readSeconds, TimeUnit.SECONDS)
            .sslSocketFactory(sslContext.socketFactory, trustAllManager)
            .hostnameVerifier(trustAllHostnameVerifier)
            .build()
    }
}
