package com.example.snihostname.tls;

import org.apache.tomcat.util.net.SSLHostConfigCertificate;
import org.apache.tomcat.util.net.jsse.JSSEUtil;

import javax.net.ssl.KeyManager;
import javax.net.ssl.X509ExtendedKeyManager;


/**
 * Another helper class to inject SniCapturingKeyManager into TLS handshake
 */
@SuppressWarnings("java:S3751") //Too much effort to test this class
public class SniCapturingJSSEUtil extends JSSEUtil {
    public SniCapturingJSSEUtil(SSLHostConfigCertificate cert) {
        super(cert);
    }

    @Override
    public KeyManager[] getKeyManagers() throws Exception {
        return new KeyManager[] { new SniCapturingKeyManager((X509ExtendedKeyManager)super.getKeyManagers()[0]) };
    }
}
