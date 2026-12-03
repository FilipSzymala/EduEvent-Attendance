package pl.io.notifications;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan(basePackages = "pl.io.notifications")
@EntityScan(basePackages = "pl.io.notifications.model")
@EnableScheduling
public class NotificationsModuleConfig {
}