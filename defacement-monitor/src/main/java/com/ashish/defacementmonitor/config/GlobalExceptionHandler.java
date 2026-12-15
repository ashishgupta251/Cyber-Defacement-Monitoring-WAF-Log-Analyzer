package com.ashish.defacementmonitor.config;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final ConcurrentLinkedDeque<Map<String, String>> recentErrors = new ConcurrentLinkedDeque<>();

    public static ConcurrentLinkedDeque<Map<String, String>> getRecentErrors() {
        return recentErrors;
    }

    @ExceptionHandler(Exception.class)
    public Object handleException(Exception ex, HttpServletRequest request) {
        String path = request != null ? request.getRequestURI() : "unknown";
        String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        log.error("Unhandled error on [{}]: {}", path, msg, ex);

        recentErrors.addFirst(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "path", path,
                "error", msg
        ));
        while (recentErrors.size() > 50) {
            recentErrors.removeLast();
        }

        if (path.startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error", "message", msg));
        }

        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("statusCode", "500");
        mav.addObject("errorTitle", "Something went wrong");
        mav.addObject("errorMessage", "An unexpected error occurred and has been logged.");
        return mav;
    }
}
