package features.insurancepolicy.application.config;

import com.tinubu.insurance.policy.domain.command.PolicyCommand;
import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventsourcing.eventstore.inmemory.InMemoryEventStorageEngine;
import org.axonframework.modelling.command.CommandTargetResolver;
import org.axonframework.modelling.command.VersionedAggregateIdentifier;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@SpringBootApplication
@ComponentScan(basePackages = {"com.tinubu.insurance.policy"})
@Import(TestSecurityConfig.class)
public class ApplicationTestConfig {

    @Bean
    public InMemoryEventStorageEngine eventStorageEngine() {
        return new InMemoryEventStorageEngine();
    }

    @Bean
    public ConfigurerModule subscribingProcessorConfigurerModule() {
        return configurer -> configurer.eventProcessing(
                ep -> ep.usingSubscribingEventProcessors()
        );
    }

    @Bean
    public CommandTargetResolver commandTargetResolver() {
        return command -> {
            PolicyCommand policyCommand = (PolicyCommand) command.getPayload();
            return new VersionedAggregateIdentifier(policyCommand.id(), null);
        };
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return new TestJwtDecoder();
    }
}
