package com.tinubu.insurance.policy.infrastructure.config;

import com.tinubu.insurance.policy.domain.command.PolicyCommand;
import org.axonframework.commandhandling.CommandBus;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.EventBus;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.messaging.Message;
import org.axonframework.modelling.command.CommandTargetResolver;
import org.axonframework.modelling.command.VersionedAggregateIdentifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

@Configuration
public class AxonConfig {

    private static final Logger log = LoggerFactory.getLogger("axon.messages");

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

    @EventListener(ApplicationReadyEvent.class)
    public void registerBusInterceptors(ApplicationReadyEvent event) {
        var ctx = event.getApplicationContext();

        ctx.getBean(CommandBus.class).registerDispatchInterceptor(messages -> (index, command) -> {
            log.info("[COMMAND] {} | aggregateId={}",
                    payloadType(command), aggregateId(command));
            return command;
        });

        ctx.getBean(EventBus.class).registerDispatchInterceptor(messages -> (index, event2) -> {
            log.info("[EVENT]   {} | aggregateId={}",
                    payloadType(event2), aggregateId(event2));
            return event2;
        });
    }

    @Bean
    public ConfigurerModule axonLoggingProjectionInterceptor() {
        return configurer -> configurer.eventProcessing(ep ->
                ep.registerDefaultHandlerInterceptor(
                        (config, processorName) -> (unitOfWork, chain) -> {
                            EventMessage<?> msg = (EventMessage<?>) unitOfWork.getMessage();
                            log.info("[PROJECTION] {} handling {}",
                                    processorName, payloadType(msg));
                            return chain.proceed();
                        }
                ));
    }

    private static String payloadType(Message<?> message) {
        return message.getPayloadType().getSimpleName();
    }

    private static String aggregateId(Message<?> message) {
        if (message instanceof CommandMessage<?> cmd) {
            return cmd.getMetaData().getOrDefault("aggregateIdentifier", "").toString();
        }
        if (message instanceof EventMessage<?> evt) {
            return evt.getMetaData().getOrDefault("aggregateIdentifier", "").toString();
        }
        return "";
    }
}
