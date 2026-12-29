package com.example.spring.core.security.handler;

import com.example.spring.core.shared.exception.ProblemDetailFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ProblemDetailFactory problemFactory;
    private final ProblemDetailWriter problemWriter;

    public JwtAuthenticationEntryPoint(ProblemDetailFactory problemFactory,
                                       ProblemDetailWriter problemWriter) {
        this.problemFactory = problemFactory;
        this.problemWriter = problemWriter;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        ProblemDetail problem = problemFactory.create(
                HttpStatus.UNAUTHORIZED, "unauthorized", "Unauthorized",
                "Authentication is required", "UNAUTHORIZED", request);

        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        problemWriter.write(response, problem);
    }
}