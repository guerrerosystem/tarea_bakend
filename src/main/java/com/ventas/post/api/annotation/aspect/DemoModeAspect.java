package com.ventas.post.api.annotation.aspect;

import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.config.AppProperties;
import com.ventas.post.api.exception.DemoModeException;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class DemoModeAspect {

    private final AppProperties appProperties;

    @Before("@annotation(disableOnDemo)")
    public void bloquearSiDemo(DisableOnDemo disableOnDemo) {
        if (appProperties.isDemoMode()) {
            throw new DemoModeException();
        }
    }
}