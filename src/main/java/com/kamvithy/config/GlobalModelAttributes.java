package com.kamvithy.config;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public void addCommonAttributes(Model model, HttpServletRequest request) {
        if (request != null) {
            model.addAttribute("currentPath", request.getRequestURI());
            StringBuilder url = new StringBuilder();
            String requestURL = request.getRequestURL() != null ? request.getRequestURL().toString() : null;
            if (requestURL != null) {
                url.append(requestURL);
            } else {
                url.append(request.getRequestURI());
            }
            String qs = request.getQueryString();
            if (qs != null && !qs.isEmpty()) {
                url.append('?').append(qs);
            }
            model.addAttribute("currentUrl", url.toString());
        }
    }
}
