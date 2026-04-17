package com.kh;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.BeanNameViewResolver;

import com.ultarischool.bbs.FileDownload;

/**
 * Spring MVC Java configuration.
 * Replaces src/main/webapp/WEB-INF/dispatcher-servlet.xml.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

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
    }
}
