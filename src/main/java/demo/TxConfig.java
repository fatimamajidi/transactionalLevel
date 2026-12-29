package demo;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class TxConfig {
    @Bean
    PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        var manager = new JpaTransactionManager(emf);
        manager.setNestedTransactionAllowed(true); // off by default in JPA
        return manager;
    }
}
