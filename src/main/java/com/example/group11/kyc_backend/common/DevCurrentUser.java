package com.example.group11.kyc_backend.common;

import com.example.group11.kyc_backend.exception.BadRequestException;
import com.example.group11.kyc_backend.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class DevCurrentUser implements CurrentUser {
    @Override
    public Long getUserId() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            throw new UnauthorizedException("User is not logged in");
        }

        HttpServletRequest request = servletAttributes.getRequest();
        String header = request.getHeader("X-User-Id");
        if (header == null || header.isBlank()) {
            throw new UnauthorizedException("X-User-Id header is required");
        }

        try {
            long userId = Long.parseLong(header);
            if (userId <= 0) {
                throw new NumberFormatException();
            }
            return userId;
        } catch (NumberFormatException exception) {
            throw new BadRequestException("X-User-Id must be a positive number");
        }
    }
}
