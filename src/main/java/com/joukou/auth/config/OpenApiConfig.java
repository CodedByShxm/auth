package com.joukou.auth.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Joukou Authentication API",
                version = "1.0.0",
                description = """
            ## Overview
            Enterprise-grade authentication and authorization API for the Joukou platform.
            
            ## Features
            - User registration and login
            - JWT-based authentication
            - Access and refresh token management
            - Secure token blacklisting on logout
            
            ## Authentication Flow
            1. **Register/Login**: Obtain access and refresh tokens
            2. **Access Protected Resources**: Include access token in Authorization header
            3. **Refresh Token**: Use refresh token to obtain new access token before expiration
            4. **Logout**: Invalidate tokens to end session
            
            ## Token Expiration
            - Access Token: 15 minutes
            - Refresh Token: 7 days
            """,
                contact = @Contact(
                        name = "Joukou API Support",
                        email = "api-support@joukou.com",
                        url = "https://joukou.com/support"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0.html"
                )
        ),
        servers = {
                @Server(
                        description = "Production Environment",
                        url = "https://api.joukou.com"
                ),
                @Server(
                        description = "Staging Environment",
                        url = "https://staging-api.joukou.com"
                ),
                @Server(
                        description = "Local Development",
                        url = "http://localhost:8080"
                )
        },
        security = {
        @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
}
)
@SecurityScheme(
        name = "Bearer Authentication",
        description = "JWT authentication scheme. Provide the token in the format: Bearer <token>",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}