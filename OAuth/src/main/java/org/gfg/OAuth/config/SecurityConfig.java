package org.gfg.OAuth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity.oauth2Login(oauth->
                oauth.loginPage("/login.html")
                .defaultSuccessUrl("/get/data",true))
                .authorizeHttpRequests(auth->
                        auth.requestMatchers("/login.html").permitAll()
                                .anyRequest().authenticated()).build();

    }
}
