package com.example.api_gateway.filter;

import com.example.api_gateway.dto.TokenValidationResponse;
import org.springframework.boot.autoconfigure.rsocket.RSocketProperties;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.AbstractNameValueGatewayFilterFactory;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;

@Component  // Fix 1: Register as a Spring bean
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final RouteValidator routeValidator;
    private final WebClient webClient;

    public AuthenticationFilter(RouteValidator routeValidator, WebClient.Builder webClientBuilder) {
        super(Config.class);  // Fix 2: Must call super(Config.class) in the only constructor
        this.routeValidator = routeValidator;
        this.webClient = webClientBuilder.baseUrl("http://localhost:8080").build();
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {


             System.out.println("recevied here");

            if(this.routeValidator.isSecured.test(exchange.getRequest())){

                String token=exchange.getRequest().getCookies().getFirst("JWT_TOKEN").getValue();

                System.out.println("token"+token);

                if(token==null){
                    throw new RuntimeException("JWT cookie missing");
                }

                return this.webClient.post().uri("http://localhost:8080/api/v1/auth/validate-token").cookie("JWT_TOKEN",token).retrieve().
                        bodyToMono(TokenValidationResponse.class).flatMap(tokenValidationResponse->{
                            if(!tokenValidationResponse.isValid()){

                                throw new RuntimeException("Invalid Token");

                            }

                            ServerHttpRequest request = exchange.getRequest()
                                    .mutate()
                                    .header("X-User-Name", tokenValidationResponse.getUsername())
                                    .header("X-User-Roles", String.join(",", tokenValidationResponse.getRoles()))
                                    .build();

                            return chain.filter(exchange.mutate().request(request).build());

                        });



            }


            return chain.filter(exchange);
        };
    }

    public static class AuthResponse {
        private String username;
        private List<String> roles;
        private boolean valid;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public List<String> getRoles() { return roles; }
        public void setRoles(List<String> roles) { this.roles = roles; }

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
    }

    public static class Config {
    }
}