package com.deliverytech.delivery_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DeliveryTech API")
                        .version("v1")
                        .description("API para o sistema de delivery da startup DeliveryTech. Esta API gerencia clientes, restaurantes, produtos e pedidos. - projeto ficcional para estudo e aprendizado.")
                        .contact(new Contact()
                                .name("Suporte DeliveryTech")
                                .email("suporte@deliverytech.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://springdoc.org")));
    }
}