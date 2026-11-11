package com.kh;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.BeanNameViewResolver;

import com.kh.api.JwtAuthInterceptor;
import com.kh.auth.ExamAccessInterceptor;
import com.ultarischool.bbs.FileDownload;

/**
 * Spring MVC Java configuration.
 * Replaces src/main/webapp/WEB-INF/dispatcher-servlet.xml.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Legacy endpoints reachable without logging in. */
    private static final String[] PUBLIC_LEGACY_PATHS = {
            "/login", "/loginView", "/logout",                 // legacy login flow (nginx sends these to the SPA)
            "/kakaoLogin", "/kakaologin", "/kakaocallback",    // OAuth redirects
            // Student exam flow: students arrive from exam/QR links, not as admins (identity: ExamAccessInterceptor)
            "/q", "/qr", "/SchoolTrip",
            "/examhj", "/examhj2", "/examresulthj", "/teststart", "/edmsaveexam",
            "/mexamhj", "/mexamhj1", "/mexamhj2", "/mexamhj3", "/mexamresulthj",
            "/error",
    };

    /** Student exam pages whose ?userid= must come from a signed link (or an admin preview). */
    private static final String[] STUDENT_EXAM_PATHS = {
            "/examhj", "/examhj2", "/examresulthj", "/teststart", "/edmsaveexam",
            "/mexamhj", "/mexamhj1", "/mexamhj2", "/mexamhj3", "/mexamresulthj",
    };

    private final JwtAuthInterceptor jwtAuthInterceptor;
    private final LegacyAuthInterceptor legacyAuthInterceptor;
    private final ExamAccessInterceptor examAccessInterceptor;
    private final String[] corsAllowedOrigins;
    private final String uploadRoot;

    public WebConfig(JwtAuthInterceptor jwtAuthInterceptor, LegacyAuthInterceptor legacyAuthInterceptor,
                     ExamAccessInterceptor examAccessInterceptor,
                     @Value("${app.cors.allowed-origins:}") String[] corsAllowedOrigins,
                     @Value("${app.upload.root}") String uploadRoot) {
        this.uploadRoot = uploadRoot;
        this.jwtAuthInterceptor = jwtAuthInterceptor;
        this.legacyAuthInterceptor = legacyAuthInterceptor;
        this.examAccessInterceptor = examAccessInterceptor;
        this.corsAllowedOrigins = corsAllowedOrigins;
    }

    /**
     * /api/** requires a JWT (except login). Every other controller (the legacy JSP screens) requires a login
     * session or a JWT. /api/surveypools is the legacy exam-preview XHR (assets/js/prev.js), which sends the
     * session cookie rather than a token, so it is checked by the legacy rule.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/surveypools", "/api/ai/callbacks/**", "/api/public/reports/**");
        registry.addInterceptor(legacyAuthInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/api/**", "/actuator/**")
                .excludePathPatterns(PUBLIC_LEGACY_PATHS);
        registry.addInterceptor(legacyAuthInterceptor)
                .addPathPatterns("/api/surveypools");
        registry.addInterceptor(examAccessInterceptor)
                .addPathPatterns(STUDENT_EXAM_PATHS);
    }

    /**
     * The FE normally reaches the API through its nginx proxy (same origin). CORS is only needed when
     * the FE is served from another origin; list those in CORS_ALLOWED_ORIGINS (comma-separated).
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (corsAllowedOrigins.length > 0) {
            registry.addMapping("/api/**")
                    .allowedOrigins(corsAllowedOrigins)
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("Authorization", "Content-Type");
        }
    }

    /**
     * BeanNameViewResolver allows controllers to return a Spring bean name as the view name.
     * Order 0 ensures it is checked before the InternalResourceViewResolver.
     */
    @Bean
    public BeanNameViewResolver beanNameViewResolver() {
        BeanNameViewResolver resolver = new BeanNameViewResolver();
        resolver.setOrder(0);
        return resolver;
    }

    /**
     * File download view bean (referenced by name "download" in controllers).
     */
    @Bean(name = "download")
    public FileDownload fileDownloadView() {
        return new FileDownload();
    }

    /**
     * Static resource handlers for assets and images served from META-INF/resources
     * (already handled by Spring Boot auto-configuration, but explicit mapping ensures
     * the old /assets/** and /images/** URLs keep working).
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/META-INF/resources/assets/");
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/META-INF/resources/images/");
        // Uploaded files (editor images, attachments, data/lecimg|testimg|prdimg), same URLs as production
        registry.addResourceHandler("/admin/**")
                .addResourceLocations(uploadAdminLocation());
    }

    private String uploadAdminLocation() {
        String uri = new java.io.File(uploadRoot, "admin").getAbsoluteFile().toURI().toString();
        return uri.endsWith("/") ? uri : uri + "/";
    }
}
