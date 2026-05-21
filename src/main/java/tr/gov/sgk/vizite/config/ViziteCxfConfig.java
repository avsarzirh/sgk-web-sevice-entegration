package tr.gov.sgk.vizite.config;

import com.service.ViziteGonder;
import org.apache.cxf.configuration.jsse.TLSClientParameters;
import org.apache.cxf.ext.logging.LoggingFeature;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.transports.http.configuration.HTTPClientPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class ViziteCxfConfig {

    @Value("${sgk.wsdl.vizite}")
    private String viziteWsdlUrl;

    @Value("${sgk.timeout.connect:10000}")
    private int connectTimeout;

    @Value("${sgk.timeout.receive:30000}")
    private int receiveTimeout;

    @Bean
    public ViziteGonder viziteClient() {
        JaxWsProxyFactoryBean jaxWsProxyFactoryBean = new JaxWsProxyFactoryBean();
        jaxWsProxyFactoryBean.setServiceClass(ViziteGonder.class);
        jaxWsProxyFactoryBean.setAddress(viziteWsdlUrl);

        LoggingFeature loggingFeature = new LoggingFeature();
        loggingFeature.setPrettyLogging(true);
        jaxWsProxyFactoryBean.setFeatures(Collections.singletonList(loggingFeature));

        ViziteGonder client = (ViziteGonder) jaxWsProxyFactoryBean.create();
        configureConduit(client);
        return client;
    }

    private void configureConduit(Object client) {
        HTTPConduit conduit = (HTTPConduit) ClientProxy.getClient(client).getConduit();
        HTTPClientPolicy policy = new HTTPClientPolicy();
        policy.setConnectionTimeout(connectTimeout);
        policy.setReceiveTimeout(receiveTimeout);
        conduit.setClient(policy);

        TLSClientParameters tlsParams = new TLSClientParameters();
        tlsParams.setDisableCNCheck(true);
        conduit.setTlsClientParameters(tlsParams);
    }
}
