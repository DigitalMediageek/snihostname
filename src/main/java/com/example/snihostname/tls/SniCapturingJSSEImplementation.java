package com.example.snihostname.tls;

import org.apache.tomcat.util.net.SSLHostConfigCertificate;
import org.apache.tomcat.util.net.SSLUtil;
import org.apache.tomcat.util.net.jsse.JSSEImplementation;

/**
 * Helper class to inject SniCapturingKeyManager in TLS handshake
 */
public class SniCapturingJSSEImplementation extends JSSEImplementation {
    public SniCapturingJSSEImplementation() {
        super();
    }

    public SSLUtil getSSLUtil(SSLHostConfigCertificate certificate) {
        return new SniCapturingJSSEUtil(certificate);
    }
}