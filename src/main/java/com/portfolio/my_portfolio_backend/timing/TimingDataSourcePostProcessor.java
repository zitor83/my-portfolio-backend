package com.portfolio.my_portfolio_backend.timing;

import org.springframework.beans.factory.config.BeanPostProcessor;

import javax.sql.DataSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Envuelve el DataSource para medir el tiempo de base de datos de cada petición:
 * obtener la conexión del pool y ejecutar cada consulta (métodos execute*).
 *
 * Funciona por debajo de JdbcTemplate, así que no hace falta tocar los repositorios.
 */
public class TimingDataSourcePostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof DataSource dataSource && !Proxy.isProxyClass(bean.getClass())) {
            return proxy(DataSource.class, (p, method, args) -> {
                if (method.getName().equals("getConnection")) {
                    Connection connection = timed(() -> invoke(dataSource, method, args));
                    return wrapConnection(connection);
                }
                return invoke(dataSource, method, args);
            });
        }
        return bean;
    }

    private static Connection wrapConnection(Connection connection) {
        return proxy(Connection.class, (p, method, args) -> {
            Object result = invoke(connection, method, args);
            if (result instanceof Statement statement && method.getReturnType().isInterface()) {
                return wrapStatement(statement, method.getReturnType());
            }
            return result;
        });
    }

    private static Object wrapStatement(Statement statement, Class<?> type) {
        return proxy(type, (p, method, args) -> method.getName().startsWith("execute")
                ? timed(() -> invoke(statement, method, args))
                : invoke(statement, method, args));
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(TimingDataSourcePostProcessor.class.getClassLoader(),
                new Class<?>[]{type}, handler);
    }

    private static Object invoke(Object target, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    @FunctionalInterface
    private interface Call<T> {
        T run() throws Throwable;
    }

    @SuppressWarnings("unchecked")
    private static <T> T timed(Call<?> call) throws Throwable {
        long start = System.nanoTime();
        try {
            return (T) call.run();
        } finally {
            RequestTimings.addDatabaseTime(System.nanoTime() - start);
        }
    }
}
