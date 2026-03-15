package com.example.api_gateway.filter;

import org.springframework.boot.autoconfigure.rsocket.RSocketProperties;

import org.springframework.stereotype.Component;

import org.springframework.http.server.reactive.ServerHttpRequest;
import java.util.List;
import java.util.function.Predicate;


@Component
public class RouteValidator {
    public static final List<String> openAPIEndpoints=List.of("api/v1/auth/token");

    public Predicate<ServerHttpRequest> isSecured=req->openAPIEndpoints.stream().noneMatch(uri->req.getURI().getPath().contains(uri));
}
