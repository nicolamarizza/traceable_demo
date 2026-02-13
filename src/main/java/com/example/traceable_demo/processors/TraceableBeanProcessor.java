package com.example.traceable_demo.processors;

import com.example.traceable_demo.annotations.Traceable;
import org.aopalliance.intercept.MethodInterceptor;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventBuilder;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

import java.lang.reflect.Method;
import java.util.Arrays;

public class TraceableBeanProcessor implements BeanPostProcessor {

    @Override
    public @Nullable Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {

        // this bean is considered traceable if the annotation is found at the class level or at the method level for any method
        Traceable classAnnotation = bean.getClass().getAnnotation(Traceable.class);
        boolean isTraceable = classAnnotation != null
                || Arrays.stream(bean.getClass().getDeclaredMethods()).anyMatch(method -> method.isAnnotationPresent(Traceable.class));

        // if it's not traceable, return the default implementation
        if (!isTraceable)
            return BeanPostProcessor.super.postProcessBeforeInitialization(bean, beanName);

        ProxyFactory pf = new ProxyFactory(bean);
        pf.setTarget(bean);
        pf.setInterfaces(bean.getClass().getInterfaces());
        // define how the proxy should behave for any invocation
        pf.addAdvice((MethodInterceptor) invocation -> {

            Method method;
            try {
                // if the called method is an interface method, try getting the override method
                method = invocation.getThis().getClass().getDeclaredMethod(
                        invocation.getMethod().getName(),
                        invocation.getMethod().getParameterTypes());
            } catch (NoSuchMethodException e) {
                // if it doesn't exist, use the default implementation and exit
                return invocation.getMethod().invoke(invocation.getThis(), invocation.getArguments());
            }

            // try getting the method-level annotation if any, otherwise get the class-level annotation
            Traceable methodAnnotation = method.getAnnotation(Traceable.class);
            Traceable prioritizedAnnotation = methodAnnotation != null ? methodAnnotation : classAnnotation;

            boolean shouldMethodBeTraced = prioritizedAnnotation != null;
            LoggingEventBuilder loggingEventBuilder = null;

            if (shouldMethodBeTraced) {
                // get the logger for the proxied bean
                Logger log = LoggerFactory.getLogger(invocation.getThis().getClass());
                // set the log level depending on the annotation argument
                loggingEventBuilder = log.makeLoggingEventBuilder(prioritizedAnnotation.level() == Traceable.LogLevel.TRACE ? Level.TRACE : Level.DEBUG);
                loggingEventBuilder.log("Start {}", method.getName());
            }

            try {
                return method.invoke(invocation.getThis(), invocation.getArguments());
            } finally {
                if (shouldMethodBeTraced)
                    loggingEventBuilder.log("End {}", method.getName());
            }

        });

        return pf.getProxy(getClass().getClassLoader());
    }
}
