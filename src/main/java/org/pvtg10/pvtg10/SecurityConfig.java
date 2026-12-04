package org.pvtg10.pvtg10;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorizeRequests ->
                authorizeRequests
                    .requestMatchers("/signup/company").authenticated()
                    .anyRequest().permitAll()
            )
            .formLogin(formLogin ->
                formLogin.permitAll()
            )
            .logout(logout ->
                logout.permitAll()
            )
            .csrf(csrf -> csrf.disable()); 

        return http.build();
    }
}
