package com.umesh.eventbooking.users.config;

import com.umesh.eventbooking.common.exception.SecurityExceptionHandler;
import com.umesh.eventbooking.users.filter.JwtAuthenticationFilter;
import com.umesh.eventbooking.users.service.CustomUserDetailsService;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
public class SecurityConfig {
    private final CustomUserDetailsService userDetailsService;
    private  final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityExceptionHandler securityExceptionHandler;
    public SecurityConfig (CustomUserDetailsService userDetailsService, JwtAuthenticationFilter jwtAuthenticationFilter,SecurityExceptionHandler exceptionHandler){
        this.userDetailsService=userDetailsService;
        this.jwtAuthenticationFilter=jwtAuthenticationFilter;
        this.securityExceptionHandler=exceptionHandler;
    }
    @Bean
  public SecurityFilterChain securityFilterChain(
        HttpSecurity http,AuthenticationProvider authenticationProvider) throws Exception {

    http
            .csrf(csrf -> csrf.csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
            )
                    .csrfTokenRequestHandler(
                            new CsrfTokenRequestAttributeHandler()
                    ))
            .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form->form.disable())
            .httpBasic(basic ->basic.disable())
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/users/register",
                            "/api/v1/auth/login",
                            "/api/v1/auth/refresh",
                            "api/v1/auth/logout"
                    ).permitAll()
                    .requestMatchers(HttpMethod.GET,"/api/v1/events/**").permitAll()
                    .requestMatchers(HttpMethod.GET,"/api/v1/categories/**").permitAll()
                    .requestMatchers("/api/v1/categories/**")
                    .hasAuthority("ADMIN")
                    .requestMatchers("/api/v1/admin/**")
                    .hasAuthority("ADMIN")
                    .requestMatchers("/api/v1/organizer/**")
                    .hasAnyAuthority("ORGANIZER","ADMIN")
                    .anyRequest().authenticated()
            )
            .exceptionHandling(exception->
                    exception.authenticationEntryPoint(securityExceptionHandler)
                    .accessDeniedHandler(securityExceptionHandler))
            .cors(Customizer.withDefaults());

    return http.build();
}
@Bean
public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter){
        FilterRegistrationBean<JwtAuthenticationFilter> registration=new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return  registration;
}
@Bean
public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder){
    DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
    provider.setPasswordEncoder(passwordEncoder);
    return  provider;
}
@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
}
}
