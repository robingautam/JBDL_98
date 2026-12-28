package org.gfg.JBDL98_REDIS;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

@Configuration
public class Config {


    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {

        LettuceConnectionFactory lettuceConnectionFactory = new LettuceConnectionFactory();
        lettuceConnectionFactory.setHostName("redis-12368.c301.ap-south-1-1.ec2.cloud.redislabs.com");
        lettuceConnectionFactory.setPort(12368);
        lettuceConnectionFactory.setPassword("8Z7nKwHlJHKF6EMvjuirDgqWIWfUrMfA");
        return lettuceConnectionFactory;
    }
}
