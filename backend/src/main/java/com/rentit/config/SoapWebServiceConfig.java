package com.rentit.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.util.List;

@EnableWs
@Configuration
public class SoapWebServiceConfig extends WsConfigurerAdapter {

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext context) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(context);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "availability")
    public DefaultWsdl11Definition availabilityWsdl(XsdSchema availabilitySchema) {
        return createWsdl(availabilitySchema, "AvailabilityPort", "http://rentit.com/ws/availability");
    }

    @Bean
    public XsdSchema availabilitySchema() {
        return new SimpleXsdSchema(new ClassPathResource("wsdl/availability.xsd"));
    }

    @Bean(name = "validation")
    public DefaultWsdl11Definition validationWsdl(XsdSchema validationSchema) {
        return createWsdl(validationSchema, "ValidationPort", "http://rentit.com/ws/validation");
    }

    @Bean
    public XsdSchema validationSchema() {
        return new SimpleXsdSchema(new ClassPathResource("wsdl/validation.xsd"));
    }

    @Bean(name = "pricing")
    public DefaultWsdl11Definition pricingWsdl(XsdSchema pricingSchema) {
        return createWsdl(pricingSchema, "PricingPort", "http://rentit.com/ws/pricing");
    }

    @Bean
    public XsdSchema pricingSchema() {
        return new SimpleXsdSchema(new ClassPathResource("wsdl/pricing.xsd"));
    }

    @Bean(name = "deposit")
    public DefaultWsdl11Definition depositWsdl(XsdSchema depositSchema) {
        return createWsdl(depositSchema, "DepositPort", "http://rentit.com/ws/deposit");
    }

    @Bean
    public XsdSchema depositSchema() {
        return new SimpleXsdSchema(new ClassPathResource("wsdl/deposit.xsd"));
    }

    @Bean(name = "lateReturn")
    public DefaultWsdl11Definition lateReturnWsdl(XsdSchema lateReturnSchema) {
        return createWsdl(lateReturnSchema, "LateReturnPort", "http://rentit.com/ws/lateReturn");
    }

    @Bean
    public XsdSchema lateReturnSchema() {
        return new SimpleXsdSchema(new ClassPathResource("wsdl/lateReturn.xsd"));
    }

    /**
     * Les XSD ne servent pas qu'à générer les WSDL : ils valident aussi chaque message entrant
     * ET sortant (types xs:date, énumérations, bornes). Un message invalide est refusé
     * automatiquement par un SOAP Fault de code « Client », avant même d'atteindre l'endpoint.
     */
    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        PayloadValidatingInterceptor validator = new PayloadValidatingInterceptor();
        validator.setSchemas(
                new ClassPathResource("wsdl/availability.xsd"),
                new ClassPathResource("wsdl/validation.xsd"),
                new ClassPathResource("wsdl/pricing.xsd"),
                new ClassPathResource("wsdl/deposit.xsd"),
                new ClassPathResource("wsdl/lateReturn.xsd"));
        validator.setValidateRequest(true);
        validator.setValidateResponse(true);
        validator.setAddValidationErrorDetail(true);
        try {
            validator.afterPropertiesSet();
        } catch (Exception e) {
            throw new IllegalStateException("Initialisation de la validation XSD des messages SOAP impossible", e);
        }
        interceptors.add(validator);
    }

    private DefaultWsdl11Definition createWsdl(XsdSchema schema, String portType, String namespace) {
        DefaultWsdl11Definition wsdl = new DefaultWsdl11Definition();
        wsdl.setPortTypeName(portType);
        wsdl.setLocationUri("/ws");
        wsdl.setTargetNamespace(namespace);
        wsdl.setSchema(schema);
        return wsdl;
    }
}
