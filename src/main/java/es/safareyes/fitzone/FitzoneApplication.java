package es.safareyes.fitzone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "es.safareyes.fitzone")
public class FitzoneApplication {

    public static void main(String[] args) {
        SpringApplication.run(FitzoneApplication.class, args);
    }

}
