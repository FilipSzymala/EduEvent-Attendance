package pl.io.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

import pl.io.notifications.NotificationsModuleConfig;

@SpringBootApplication
@EntityScan(basePackages = {
        "pl.io.backend.users.entities",
        "pl.io.notifications.model"
})
@Import(NotificationsModuleConfig.class)
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
