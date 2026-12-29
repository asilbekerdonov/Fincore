package com.example.spring.core.security.handler;

import com.example.spring.core.shared.exception.ProblemDetailFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ProblemDetailFactory problemFactory;
    private final ProblemDetailWriter problemWriter;

    public CustomAccessDeniedHandler(ProblemDetailFactory problemFactory,
                                     ProblemDetailWriter problemWriter) {
        this.problemFactory = problemFactory;
        this.problemWriter = problemWriter;
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        ProblemDetail problem = problemFactory.create(
                HttpStatus.FORBIDDEN, "access-denied", "Forbidden",
                "You do not have permission to access this resource", "ACCESS_DENIED", request);

        problemWriter.write(response, problem);
    }
}