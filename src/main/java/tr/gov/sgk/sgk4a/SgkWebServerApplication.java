package tr.gov.sgk.sgk4a;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SgkWebServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SgkWebServerApplication.class, args);
    }
}
