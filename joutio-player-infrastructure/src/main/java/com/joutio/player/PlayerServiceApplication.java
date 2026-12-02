package com.joutio.player;

import com.joutio.player.infrastructure.properties.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Profile Service Application
 */
@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class PlayerServiceApplication {

    static void main(String[] args) {
        SpringApplication.run(PlayerServiceApplication.class, args);
    }
}
