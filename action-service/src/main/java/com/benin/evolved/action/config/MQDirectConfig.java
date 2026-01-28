package com.benin.evolved.action.config;

import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/13 18:25
 */
@Configuration
public class MQDirectConfig {
    @Bean
    public DirectExchange directExchange(){
        return ExchangeBuilder.directExchange("message.direct").build();
    }
    @Bean
    public Queue directQueueFollow(){
        return new Queue("notify.follow");
    }

    @Bean
    public Queue directQueueComment(){
        return new Queue("notify.comment");
    }

    @Bean
    public Queue directQueueEvent(){
        return new Queue("notify.event");
    }

    @Bean
    public Queue directQueueGain(){
        return new Queue("notify.gain");
    }

    @Bean
    public Queue directQueueLike(){
        return new Queue("notify.like");
    }
    @Bean
    public Queue directQueueResource(){
        return new Queue("notify.resource");
    }
    @Bean
    public Queue directQueuePush(){
        return new Queue("message.push");
    }
}
