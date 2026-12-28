package org.gfg.SpringSecurity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
public class Config {

    @Autowired
    PasswordEncoder passwordEncoder;

//    @Bean
//    public UserDetailsService userDetailsService(){
//
//        UserDetails user1 = User.builder().username("robin").password(passwordEncoder.encode("123456")).build();
//        UserDetails user2 = User.builder().username("john").password(passwordEncoder.encode("654321")).build();
//
//        return new InMemoryUserDetailsManager(user1, user2);
//    }


    @Bean
    public UserDetailsService userDetailsService(){
        return new CustomUserDetailsService();
    }

    @Autowired
    JwtUtil jwtUtil;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity){


        JwtFilter jwtFilter = new JwtFilter(jwtUtil, userDetailsService());

        httpSecurity.csrf(csrf->csrf.disable())
                //.httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth->
                        auth.requestMatchers("/hello","/createUser","/login").permitAll()
                                .requestMatchers("/protectedResource").authenticated()
                                .requestMatchers("/privateResource").hasRole("ADMIN"))
                .sessionManagement(session->session.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);

        return httpSecurity.build();
    }
}
