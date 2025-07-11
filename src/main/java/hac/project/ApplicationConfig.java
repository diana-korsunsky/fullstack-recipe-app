package hac.project;

import hac.project.dto.CurrentPurchase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.context.annotation.SessionScope;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class ApplicationConfig  {


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(withDefaults())
                .csrf(withDefaults())

                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers( "/css/**","/js/**","/","/register","/index" , "/images/**","/adduser","/403").permitAll()
                        .requestMatchers("/main").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/admin/**","/addBook","/admin/recipe/**","/manageBooks","/editBook/**").hasRole("ADMIN")
                        .requestMatchers("/user/**","/card/api/**").hasRole("USER")

                )
                .formLogin((form) -> form
                                .loginPage("/login")
                        .defaultSuccessUrl("/main", true)   // if you want to redirect to a default controller after login (for example the controller may check ROLES and redirect accordingly)
                                 .permitAll()
                )
                .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        )



                .exceptionHandling(
                        (exceptionHandling) -> exceptionHandling
                                .accessDeniedPage("/403")
                );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }



    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers("/favicon.ico");
    }
    @Bean
    @SessionScope
    public CurrentPurchase currentPurchase(){
        return new CurrentPurchase();
    }



}