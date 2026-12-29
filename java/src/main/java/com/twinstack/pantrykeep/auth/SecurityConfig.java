package com.twinstack.pantrykeep.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JsonAuthHandlers jsonAuth;
    private final ActorFilter actorFilter;
    private final String uiOrigin;
    private final String googleClientId;

    public SecurityConfig(
            JsonAuthHandlers jsonAuth,
            ActorFilter actorFilter,
            @Value("${pantrykeep.cors.allowed-origin}") String uiOrigin,
            @Value("${pantrykeep.google.client-id:}") String googleClientId) {
        this.jsonAuth = jsonAuth;
        this.actorFilter = actorFilter;
        this.uiOrigin = uiOrigin;
        this.googleClientId = googleClientId;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, GoogleOidcUserService googleUsers) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(CsrfConfigurer::spa)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/", "/error").permitAll()
                        .requestMatchers("/oauth2/**", "/login/oauth2/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/csrf", "/api/v1/auth/google-status").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers("/api/v1/auth/me", "/api/v1/auth/logout", "/api/v1/auth/password").authenticated()
                        .requestMatchers("/api/v1/admin", "/api/v1/admin/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/v1/members", "/api/v1/members/**")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/lookups")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/lookups/*")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/lookups/*")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/reports/waste").hasRole("HOUSEHOLD_OWNER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/reports/shop-month")
                        .hasAnyRole("SHOP_ADMIN", "SHOP_MEMBER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/reports/shop-overview")
                        .hasAnyRole("SHOP_ADMIN", "SHOP_MEMBER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/items/*/sell").hasRole("SHOP_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/items")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/items/*")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/items/*")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/items/*/stock")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/shopping")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/shopping/*/receive")
                        .hasAnyRole("HOUSEHOLD_OWNER", "SHOP_ADMIN")
                        .requestMatchers("/api/v1/**")
                        .hasAnyRole("HOUSEHOLD_OWNER", "HOUSEHOLD_MEMBER", "SHOP_ADMIN", "SHOP_MEMBER")
                        .anyRequest().permitAll())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jsonAuth)
                        .accessDeniedHandler(jsonAuth))
                .logout(logout -> logout.disable())
                .addFilterAfter(actorFilter, SecurityContextHolderFilter.class);

        if (googleConfigured()) {
            http.oauth2Login(oauth -> oauth
                    .userInfoEndpoint(info -> info.oidcUserService(googleUsers))
                    .successHandler(googleSuccess())
                    .failureHandler((request, response, exception) ->
                            response.sendRedirect(uiOrigin + "/login?error=google_cancelled")));
        }
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(uiOrigin));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
    @ConditionalOnExpression("!'${pantrykeep.google.client-id:}'.isBlank()")
    ClientRegistrationRepository googleClients(
            @Value("${pantrykeep.google.client-id}") String clientId,
            @Value("${pantrykeep.google.client-secret}") String clientSecret) {
        ClientRegistration google = ClientRegistration.withRegistrationId("google")
                .clientId(clientId)
                .clientSecret(clientSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("openid", "profile", "email")
                .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                .tokenUri("https://oauth2.googleapis.com/token")
                .userInfoUri("https://openidconnect.googleapis.com/v1/userinfo")
                .jwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                .userNameAttributeName(IdTokenClaimNames.SUB)
                .clientName("Google")
                .build();
        return new InMemoryClientRegistrationRepository(google);
    }

    private boolean googleConfigured() {
        return googleClientId != null && !googleClientId.isBlank();
    }

    private AuthenticationSuccessHandler googleSuccess() {
        return (request, response, authentication) -> {
            PantryPrincipal principal = (PantryPrincipal) authentication.getPrincipal();
            String path = principal.role().canUsePantry() ? "/dashboard" : "/pending";
            response.sendRedirect(uiOrigin + path);
        };
    }
}
