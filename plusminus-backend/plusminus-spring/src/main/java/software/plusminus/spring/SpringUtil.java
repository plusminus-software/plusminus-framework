package software.plusminus.spring;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@SuppressWarnings("HideUtilityClassConstructor")
@Component
public class SpringUtil implements BeanPostProcessor {

    private static volatile ApplicationContext applicationContext;

    @SuppressWarnings("java:S1118")
    public SpringUtil(ApplicationContext applicationContext) {
        register(applicationContext);
    }

    @SuppressFBWarnings("ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD")
    static synchronized void register(ApplicationContext context) {
        Objects.requireNonNull(context, "ApplicationContext must not be null");
        if (applicationContext != null && applicationContext != context) {
            log.warn("SpringUtil.applicationContext is being replaced by a different context; "
                    + "SpringUtil assumes a single application context per JVM.");
        }
        applicationContext = context;
    }

    public static ApplicationContext getApplicationContext() {
        return applicationContext;
    }

    public static <T, B extends T> Map<Class<?>, List<B>> groupBeansByGenericType(List<B> beans, Class<T> type) {
        return beans.stream()
                .collect(Collectors.groupingBy(bean -> resolveGenericType(bean, type)));
    }

    public static <T, B extends T> Map<Class<?>, B> beansToMapByGenericType(List<B> beans, Class<T> type) {
        return beans.stream()
                .collect(Collectors.toMap(bean -> resolveGenericType(bean, type), Function.identity()));
    }

    public static <T, B extends T> Map<Class<?>, B> beansToConcurrentMapByGenericType(List<B> beans, Class<T> type) {
        return beans.stream()
                .collect(Collectors.toMap(
                        bean -> resolveGenericType(bean, type),
                        Function.identity(),
                        (a, b) -> {
                            throw new IllegalStateException(String.format(
                                    "Duplicated key for values: %s and %s", a, b));
                        },
                        ConcurrentHashMap::new));
    }

    @Nullable
    public static <T, B extends T> Class<?> getGenericType(B bean, Class<T> type) {
        ResolvableType resolvableType = ResolvableType.forClass(bean.getClass())
                .as(type);
        return resolvableType.getGeneric(0).resolve();
    }

    @SuppressWarnings("unchecked")
    public static <T, B> Class<T> resolveGenericType(B bean, Class<? super B> beanType) {
        Class<?> genericType = getGenericType(bean, beanType);
        if (genericType != null) {
            return (Class<T>) genericType;
        }

        genericType = SpringUtil.findBeanGenericType(bean, beanType);
        if (genericType == null) {
            throw new IllegalStateException("Cannot resolve generic type for '" + beanType
                    + "' bean: " + bean);
        }

        return (Class<T>) genericType;
    }

    public static boolean isRunningInSpring() {
        return SpringUtil.applicationContext != null;
    }

    private static <B> Class<?> findBeanGenericType(B bean, Class<? super B> beanType) {
        if (!SpringUtil.isRunningInSpring()) {
            throw new IllegalStateException("Cannot resolve generic type for '" + beanType
                    + "' object: " + bean);
        }

        ConfigurableListableBeanFactory beanFactory =
                (ConfigurableListableBeanFactory) applicationContext.getAutowireCapableBeanFactory();

        Map<String, ? super B> candidates = beanFactory.getBeansOfType(beanType);
        String beanName = null;

        for (Map.Entry<String, ? super B> candidate : candidates.entrySet()) {
            if (candidate.getValue() == bean) {
                beanName = candidate.getKey();
                break;
            }
        }

        if (beanName == null) {
            throw new IllegalStateException("Cannot determine bean name for '" + beanType
                    + "' bean: " + bean);
        }

        BeanDefinition bd = beanFactory.getMergedBeanDefinition(beanName);
        ResolvableType rt = bd.getResolvableType().as(beanType);
        return rt.getGeneric(0).resolve();
    }
}
