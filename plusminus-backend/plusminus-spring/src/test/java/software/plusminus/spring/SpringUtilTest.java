package software.plusminus.spring;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.plusminus.spring.config.SpringAutoconfig;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpringUtilTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(TestConfig.class);
        SpringUtil.register(context);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void constructorRegistersContext() {
        try (AnnotationConfigApplicationContext other =
                     new AnnotationConfigApplicationContext(TestConfig.class)) {
            new SpringUtil(other);
            assertSame(other, SpringUtil.getApplicationContext());
        }
    }

    @Test
    void getApplicationContextReturnsRegisteredContext() {
        assertSame(context, SpringUtil.getApplicationContext());
    }

    @Test
    void isRunningInSpringIsTrueWhenContextRegistered() {
        assertTrue(SpringUtil.isRunningInSpring());
    }

    @Test
    void registerRejectsNullContext() {
        assertThrows(NullPointerException.class, () -> SpringUtil.register(null));
    }

    @Test
    void registerSameContextKeepsIt() {
        SpringUtil.register(context);
        assertSame(context, SpringUtil.getApplicationContext());
    }

    @Test
    void registerDifferentContextReplacesIt() {
        try (AnnotationConfigApplicationContext other =
                     new AnnotationConfigApplicationContext(TestConfig.class)) {
            SpringUtil.register(other);
            assertSame(other, SpringUtil.getApplicationContext());
        }
    }

    @Test
    void getGenericTypeResolvesStaticallyDeclaredGeneric() {
        Class<?> type = SpringUtil.getGenericType(new StringHandler(), Handler.class);
        assertEquals(String.class, type);
    }

    @Test
    void getGenericTypeReturnsNullForUnresolvedGeneric() {
        Class<?> type = SpringUtil.getGenericType(new GenericHandler<String>(), Handler.class);
        assertNull(type);
    }

    @Test
    void resolveGenericTypeUsesStaticallyDeclaredGeneric() {
        Class<?> type = SpringUtil.resolveGenericType(new StringHandler(), Handler.class);
        assertEquals(String.class, type);
    }

    @Test
    void resolveGenericTypeFallsBackToBeanDefinition() {
        Handler<Integer> integerHandler = context.getBean("integerHandler", Handler.class);
        Class<?> type = SpringUtil.resolveGenericType(integerHandler, Handler.class);
        assertEquals(Integer.class, type);
    }

    @Test
    void resolveGenericTypeThrowsWhenBeanIsNotRegistered() {
        GenericHandler<String> orphan = new GenericHandler<>();
        assertThrows(IllegalStateException.class,
                () -> SpringUtil.resolveGenericType(orphan, Handler.class));
    }

    @Test
    void groupBeansByGenericType() {
        List<Handler<?>> beans = Arrays.asList(new StringHandler(), new LongHandler());
        Map<Class<?>, List<Handler<?>>> grouped = SpringUtil.groupBeansByGenericType(beans, Handler.class);
        assertEquals(2, grouped.size());
        assertTrue(grouped.get(String.class).get(0) instanceof StringHandler);
        assertTrue(grouped.get(Long.class).get(0) instanceof LongHandler);
    }

    @Test
    void beansToMapByGenericType() {
        List<Handler<?>> beans = Arrays.asList(new StringHandler(), new LongHandler());
        Map<Class<?>, Handler<?>> map = SpringUtil.beansToMapByGenericType(beans, Handler.class);
        assertEquals(2, map.size());
        assertTrue(map.get(String.class) instanceof StringHandler);
        assertTrue(map.get(Long.class) instanceof LongHandler);
    }

    @Test
    void beansToConcurrentMapByGenericType() {
        List<Handler<?>> beans = Arrays.asList(new StringHandler(), new LongHandler());
        Map<Class<?>, Handler<?>> map = SpringUtil.beansToConcurrentMapByGenericType(beans, Handler.class);
        assertEquals(2, map.size());
        assertTrue(map.get(String.class) instanceof StringHandler);
    }

    @Test
    void beansToConcurrentMapByGenericTypeThrowsOnDuplicateKey() {
        List<Handler<?>> beans = Arrays.asList(new StringHandler(), new StringHandler());
        assertThrows(IllegalStateException.class,
                () -> SpringUtil.beansToConcurrentMapByGenericType(beans, Handler.class));
    }

    interface Handler<T> {
    }

    static final class StringHandler implements Handler<String> {
    }

    static final class LongHandler implements Handler<Long> {
    }

    static final class GenericHandler<T> implements Handler<T> {
    }

    @Configuration
    static class TestConfig {

        @Bean
        Handler<Integer> integerHandler() {
            return new GenericHandler<>();
        }
    }
}
