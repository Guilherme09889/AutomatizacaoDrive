package com.example.demo.config;


import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import com.example.demo.security.CustomUserDetailsService;
import com.example.demo.security.LoginSocialSucessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain (HttpSecurity http,
                                                    LoginSocialSucessHandler sucessHandler)
            throws Exception{
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(Customizer.withDefaults())
                //.httpBasic(Customizer.withDefaults())

                .authorizeHttpRequests(authorize -> {

                    //Endpoints do Admin
                    authorize.requestMatchers(HttpMethod.POST, "/admin/**")
                            .permitAll();

                    //Endpoints do User
                    authorize.requestMatchers(HttpMethod.POST,"/user/**")
                            .permitAll();


                    authorize.anyRequest().authenticated();
                })

                .oauth2Login(oauth2 -> {
                    oauth2.successHandler(sucessHandler);
                })

                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(10);
    }


    public UserDetailsService userDetailsService(PessoasRepository pessoasRepository,
                                                 UsersRepository usersRepository){
        return new CustomUserDetailsService(pessoasRepository, usersRepository);
    }
}
