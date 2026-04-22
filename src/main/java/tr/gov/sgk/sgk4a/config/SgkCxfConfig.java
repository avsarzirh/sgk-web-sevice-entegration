package tr.gov.sgk.sgk4a.config;

import org.apache.cxf.configuration.jsse.TLSClientParameters;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.transports.http.configuration.HTTPClientPolicy;
import org.apache.cxf.ext.logging.LoggingFeature;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Arrays;

import tr.gov.sgk.isegiris.tescil4a.ws.servisler.WSSgkIseGiris;
import tr.gov.sgk.istencikis.tescil4a.ws.servisler.WSSgkIstenCikis;

@Configuration
public class SgkCxfConfig {

    @Value("${sgk.wsdl.ise-giris}")
    private String iseGirisWsdlUrl;

    @Value("${sgk.wsdl.isten-cikis}")
    private String istenCikisWsdlUrl;

    @Value("${sgk.timeout.connect:10000}")
    private int connectTimeout;

    @Value("${sgk.timeout.receive:30000}")
    private int receiveTimeout;

    @Bean
    public WSSgkIseGiris iseGirisClient() {
        JaxWsProxyFactoryBean jaxWsProxyFactoryBean = new JaxWsProxyFactoryBean();
        jaxWsProxyFactoryBean.setServiceClass(WSSgkIseGiris.class);
        jaxWsProxyFactoryBean.setAddress(iseGirisWsdlUrl);

        // Logging Feature
        LoggingFeature loggingFeature = new LoggingFeature();
        loggingFeature.setPrettyLogging(true);
        jaxWsProxyFactoryBean.setFeatures(Arrays.asList(loggingFeature));

        WSSgkIseGiris client = (WSSgkIseGiris) jaxWsProxyFactoryBean.create();
        configureConduit(client);
        return client;
    }

    @Bean
    public WSSgkIstenCikis istenCikisClient() {
        JaxWsProxyFactoryBean jaxWsProxyFactoryBean = new JaxWsProxyFactoryBean();
        jaxWsProxyFactoryBean.setServiceClass(WSSgkIstenCikis.class);
        jaxWsProxyFactoryBean.setAddress(istenCikisWsdlUrl);

        // Logging Feature
        LoggingFeature loggingFeature = new LoggingFeature();
        loggingFeature.setPrettyLogging(true);
        jaxWsProxyFactoryBean.setFeatures(Arrays.asList(loggingFeature));

        WSSgkIstenCikis client = (WSSgkIstenCikis) jaxWsProxyFactoryBean.create();
        configureConduit(client);
        return client;
    }

    private void configureConduit(Object client) {
        HTTPConduit conduit = (HTTPConduit) ClientProxy.getClient(client).getConduit();
        HTTPClientPolicy policy = new HTTPClientPolicy();
        policy.setConnectionTimeout(connectTimeout);
        policy.setReceiveTimeout(receiveTimeout);
        conduit.setClient(policy);

        // SSL Trust for test environments (SGK test servers sometimes have certificate issues)
        TLSClientParameters tlsParams = new TLSClientParameters();
        tlsParams.setDisableCNCheck(true); // Disable hostname verification for test
        // Caution: Only for test mode as requested
        conduit.setTlsClientParameters(tlsParams);
    }
}
