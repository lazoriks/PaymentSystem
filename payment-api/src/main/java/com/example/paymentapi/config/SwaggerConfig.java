package payment-api.src.main.java.com.example.paymentapi.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI paymentApiDoc() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payment API")
                        .version("1.0.0")
                        .description("Simple REST API for managing payments (Demo for Fiserv onsite test)")
                        .contact(new Contact()
                                .name("Stepan Lazoryk")
                                .email("stepan.lazoryk.ua@gmail.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Dev Server")
                ));
    }
}

