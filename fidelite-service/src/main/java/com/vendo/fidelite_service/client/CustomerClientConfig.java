package com.vendo.fidelite_service.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Configuration du client HTTP déclaratif vers customer-service.
 *
 * - @LoadBalanced : active la résolution Eureka via lb://customer-service
 * - RestClientAdapter : adapte RestClient pour HttpServiceProxyFactory
 * - HttpServiceProxyFactory : génère le proxy de CustomerClient au démarrage
 */
@Configuration
public class CustomerClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public CustomerClient customerClient(RestClient.Builder builder) {
        RestClient restClient = builder
                .baseUrl("http://customer-service")
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(adapter)
                .build();

        return factory.createClient(CustomerClient.class);
    }
}
