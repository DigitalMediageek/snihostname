package com.example.snihostname.tls;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;

import javax.net.ssl.ExtendedSSLSession;
import javax.net.ssl.SNIServerName;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.X509ExtendedKeyManager;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.List;

/**
 * Keymanager which allos to grab SNI name from TLS handshake and store it into SSL session
 */
@Slf4j
public class SniCapturingKeyManager extends X509ExtendedKeyManager {
    private final X509ExtendedKeyManager delegate;

    public SniCapturingKeyManager(X509ExtendedKeyManager delegate) {
        this.delegate = delegate;
    }

    /**
     * Grab SNI name here
     * @param keyType the key algorithm type name.
     * @param issuers the list of acceptable CA issuer subject names
     *          or null if it does not matter which issuers are used.
     * @param engine the <code>SSLEngine</code> to be used for this
     *          connection.  This parameter can be null, which indicates
     *          that implementations of this interface are free to
     *          select an alias applicable to any engine.
     * @return
     */
    @Override
    public String chooseEngineServerAlias(String keyType, Principal[] issuers, SSLEngine engine) {
        SSLSession session = engine.getHandshakeSession();
        String sessionString = null == session ? "(not set)" : Hex.encodeHexString(session.getId());
        log.info("Current SSL session: {}", sessionString);
        if (session instanceof ExtendedSSLSession extSession) {
            List<SNIServerName> sniNames = extSession.getRequestedServerNames();
            if (sniNames != null && !sniNames.isEmpty()) {
                String sni = new String(sniNames.get(0).getEncoded(), StandardCharsets.UTF_8);
                SniSessionCache.get().putHostname(session.getId(), sni);
                log.info("Sni capturing hostname {} for session {}", sni, sessionString);
            }
        }
        return delegate.chooseEngineServerAlias(keyType, issuers, engine);
    }

    /*
     * any bellow methods are just delegates
     */

    @Override
    public String chooseEngineClientAlias(String[] keyType, Principal[] issuers, SSLEngine engine) {
        return delegate.chooseEngineClientAlias(keyType, issuers, engine);
    }

    @Override
    public String[] getClientAliases(String s, Principal[] principals) {
        return delegate.getClientAliases(s, principals);
    }

    @Override
    public String chooseClientAlias(String[] strings, Principal[] principals, Socket socket) {
        return delegate.chooseClientAlias(strings, principals, socket);
    }

    @Override
    public String[] getServerAliases(String s, Principal[] principals) {
        return delegate.getServerAliases(s, principals);
    }

    @Override
    public String chooseServerAlias(String s, Principal[] principals, Socket socket) {
        return delegate.chooseServerAlias(s, principals, socket);
    }

    @Override
    public X509Certificate[] getCertificateChain(String s) {
        return delegate.getCertificateChain(s);
    }

    @Override
    public PrivateKey getPrivateKey(String s) {
        return delegate.getPrivateKey(s);
    }
}