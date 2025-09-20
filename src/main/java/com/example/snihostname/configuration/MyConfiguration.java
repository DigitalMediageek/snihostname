package com.example.snihostname.configuration;

import com.example.snihostname.tls.SniCapturingJSSEImplementation;
import com.example.snihostname.tls.SniSessionCache;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.Container;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Configuration
@Slf4j
public class MyConfiguration {

    public static final String JAKARTA_SERVLET_REQUEST_SSL_SESSION_ID = "jakarta.servlet.request.ssl_session_id";

    public static class MyFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
            log.info("hostname: {}", request.getRemoteHost());
            filterChain.doFilter(request, response);
            String sslSessionId = (String) request.getAttribute(JAKARTA_SERVLET_REQUEST_SSL_SESSION_ID);
            String sniHostName = null;
            if (null != sslSessionId) {
                log.info("SSL session id {}", sslSessionId);
                sniHostName = SniSessionCache.get().getHostname(sslSessionId);
                log.info("sniHostName {}", sniHostName);
            }
        }
    }

    @Bean
    public FilterRegistrationBean<MyFilter> myFilter() {
        FilterRegistrationBean<MyFilter> filterRegistrationBean = new FilterRegistrationBean<>();
        filterRegistrationBean.setFilter(new MyFilter());
        filterRegistrationBean.addUrlPatterns("/*");
        return filterRegistrationBean;
    }

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> sslContextCustomizer() {
        return factory -> factory.addContextCustomizers(context -> {
            for (var connector : Container.getService(context.getParent()).findConnectors()) {
                connector.setProperty("sslImplementationName", SniCapturingJSSEImplementation.class.getName());
            };
        });
    }
}
