package com.ritik.job.config;

import com.ritik.job.jwt.JwtConstant;
import com.ritik.job.jwt.JwtUtil;
import org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.time.Duration;

import static org.springframework.cloud.gateway.server.mvc.filter.Bucket4jFilterFunctions.rateLimit;

@Configuration
public class RouteConfig {

  private final JwtUtil jwtUtil;

  public RouteConfig(JwtUtil jwtUtil) {
    this.jwtUtil = jwtUtil;
  }

  @Bean
  public RouterFunction<ServerResponse> authRoutes() {
    return GatewayRouterFunctions.route("auth-routes")
      .route(RequestPredicates.path("/auth/**"), HandlerFunctions.http())
      .filter(rateLimit(10, Duration.ofMinutes(1), request -> "auth:" + request.servletRequest().getRemoteAddr()))
      .filter(LoadBalancerFilterFunctions.lb("job-portal-user-service"))
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> adminRoutes() {
    return GatewayRouterFunctions.route("admin-routes")
      .route(RequestPredicates.path("/api/admin/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-user-service"))
      .before(this::jwtAuthFilter)
      .before(request -> requireRole(request, "ROLE_ADMIN"))
      .build();
  }

  private ServerRequest requireRole(ServerRequest request, String roleAdmin) {
    String roles = request.headers().firstHeader("X-User-Role");
    if(roles == null || !roles.contains(roleAdmin)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied for role: " + roleAdmin);
    }
    return request;
  }

  @Bean
  public RouterFunction<ServerResponse> userServiceRoutes() {
    return GatewayRouterFunctions.route("user-service-routes")
      .route(RequestPredicates.path("/api/users/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-user-service"))
      .before(this::jwtAuthFilter)
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> companyServiceRoutes() {
    return GatewayRouterFunctions.route("company-service-routes")
      .route(RequestPredicates.path("/api/companies/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-company-service"))
      .before(this::jwtAuthFilter)
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> jobServiceRoutes() {
    return GatewayRouterFunctions.route("job-service-routes")
      .route(RequestPredicates.path("/api/jobs/**")
        .or(RequestPredicates.path("/api/job-categories"))
        .or(RequestPredicates.path("/api/job-skills"))
        .or(RequestPredicates.path("/api/job-tag")), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-job-service"))
      .before(this::jwtAuthFilter)
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> applicationServiceRoutes() {
    return GatewayRouterFunctions.route("application-service-routes")
      .route(RequestPredicates.path("/api/applications/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-application-service"))
      .before(this::jwtAuthFilter)
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> resumeServiceRoutes() {
    return GatewayRouterFunctions.route("resume-service-routes")
      .route(RequestPredicates.path("/api/resumes/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-resume-service"))
      .before(this::jwtAuthFilter)
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> preferenceServiceRoutes() {
    return GatewayRouterFunctions.route("preference-service-routes")
      .route(RequestPredicates.path("/api/preferences/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-preferences"))
      .before(this::jwtAuthFilter)
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> aiServiceRoutes() {
    return GatewayRouterFunctions.route("ai-service-routes")
      .route(RequestPredicates.path("/api/ai/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-ai-service"))
      .before(this::jwtAuthFilter)
      .build();
  }

  @Bean
  public RouterFunction<ServerResponse> notificationServiceRoutes() {
    return GatewayRouterFunctions.route("notification-service-routes")
      .route(RequestPredicates.path("/api/notification/**"), HandlerFunctions.http())
      .filter(userRateLimit())
      .filter(LoadBalancerFilterFunctions.lb("job-portal-notification-service"))
      .before(this::jwtAuthFilter)
      .build();
  }

  //JWT Filter -

  private ServerRequest jwtAuthFilter(ServerRequest request) {
    String authHeader = request.headers().firstHeader(JwtConstant.JWT_HEADER);

    if(authHeader == null || !authHeader.startsWith(JwtConstant.TOKEN_PREFIX)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid authorization header");
    }

    String token = authHeader.substring(JwtConstant.TOKEN_PREFIX.length());
    if(!jwtUtil.isTokenValid(token)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired JWT token");
    }
    String email = jwtUtil.extractEmail(token);
    String authorities = jwtUtil.extractAuthorities(token);
    Long userId = jwtUtil.extractUserId(token);

    return ServerRequest.from(request)
      .header("X-user-Id", String.valueOf(userId))
      .header("X-user-Email", email)
      .header("X-User-Role", authorities)
      .build();
  }

  private HandlerFilterFunction<ServerResponse, ServerResponse> userRateLimit() {
    return rateLimit(c -> c.setCapacity(60)
      .setPeriod(Duration.ofMinutes(1))
      .setKeyResolver(this::userKey));
  }

  private String userKey(ServerRequest request) {
    String header = request.headers().firstHeader(JwtConstant.JWT_HEADER);
    if(header != null && header.startsWith(JwtConstant.TOKEN_PREFIX)) {
      String token = header.substring(JwtConstant.TOKEN_PREFIX.length());
      if(jwtUtil.isTokenValid(token)) {
        return "user:" + jwtUtil.extractUserId(token);
      }
    }
    return "ip:" + request.servletRequest().getRemoteAddr();
  }
}
