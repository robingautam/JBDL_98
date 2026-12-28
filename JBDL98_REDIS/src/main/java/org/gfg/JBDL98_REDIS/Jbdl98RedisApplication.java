package org.gfg.JBDL98_REDIS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.TimeUnit;

@SpringBootApplication
public class Jbdl98RedisApplication implements CommandLineRunner {


	@Autowired
	RedisTemplate<String,String> redisTemplate;

	public static void main(String[] args) {
		SpringApplication.run(Jbdl98RedisApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		redisTemplate.opsForValue().set("name", "GFG", 10, TimeUnit.SECONDS);
		System.out.println("key set in redis");
		String value = redisTemplate.opsForValue().get("name");
		System.out.println(value);
	}



}
