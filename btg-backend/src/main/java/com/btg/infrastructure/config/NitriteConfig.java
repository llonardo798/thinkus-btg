package com.btg.infrastructure.config;

import org.dizitart.no2.Nitrite;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class NitriteConfig {

    @Value("${btg.database.name}")
    private String dbName;

    @Value("${btg.database.user}")
    private String dbUser;

    @Value("${btg.database.password}")
    private String dbPassword;

    @Bean(destroyMethod = "close")
    public Nitrite nitriteDb() {
        File dbFile = new File(dbName);
        return Nitrite.builder()
                .compressed()
                .filePath(dbFile)
                .openOrCreate(dbUser, dbPassword);
    }
}
