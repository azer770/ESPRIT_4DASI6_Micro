package tn.esprit.messagerie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class MessagerieServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessagerieServiceApplication.class, args);
    }
}
