package store;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.*;

@Configuration
public class Web implements WebMvcConfigurer {
    @Value("${FRONTEND_ORIGIN:http://127.0.0.1:5173}")
    private String origin;


    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins(origin)
            .allowedHeaders("Content-Type","Authorization")
            .allowedMethods("GET","POST","PUT");
    }

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor(){
            public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler) {
                res.setHeader("Cache-Control","no-store");
                return true;
            }
        }).addPathPatterns("/api/**");
    }
}
