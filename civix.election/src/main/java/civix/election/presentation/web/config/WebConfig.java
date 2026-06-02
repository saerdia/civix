/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.presentation.web.config;

import civix.election.presentation.web.resolver.SessionArgumentResolver;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 *
 * @author A1047782
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SessionArgumentResolver sessionArgumentResolver;

    public WebConfig(SessionArgumentResolver sessionArgumentResolver) {
        this.sessionArgumentResolver = sessionArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(sessionArgumentResolver);
    }
}