
package com.digis.TheMovieDB.Config;

import com.digis.TheMovieDB.Interc.Session;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class Config implements WebMvcConfigurer {

    @Override
public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new Session())
            .addPathPatterns("/**")
            .excludePathPatterns("/Index/Login", "/css/**", "/js/**", "/images/**");
}

}
