package br.com.bluesoft.desafiov3.desafiov3.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.Collections;

@Configuration
@EnableSwagger2
public class SwaggerConfig {

    @Bean
    Docket api(){
        return new Docket(DocumentationType.SWAGGER_2)
                .select()
                .apis(RequestHandlerSelectors.basePackage("br.com.bluesoft.desafiov3.desafiov3"))
                .paths(PathSelectors.any())
                .build()
                .apiInfo(apiInfo());

    }

    private ApiInfo apiInfo(){
        return new ApiInfo(
                "API Desafio em Java 17",
                "Desafio melhorias PedidoController",
                "v3", "Terms Of Service Url",
                new Contact("Bruno Galdino", "br.com.bluesoft.desafio", "bruno2galdino@gmail.com"),
                "Lincença Bluesoft", "br.com.bluesoft.desafio", Collections.emptyList()
        );
    }

}

