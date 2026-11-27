package com.portfolio.my_portfolio_backend.timing;

/**
 * Tiempos de la petición en curso. Se guardan por hilo: en Spring MVC cada
 * petición se atiende de principio a fin en el mismo hilo.
 */
public final class RequestTimings {

    private static final ThreadLocal<RequestTimings> CURRENT = new ThreadLocal<>();

    private final long start = System.nanoTime();
    private long securityDone = -1;
    private long dbNanos;

    private RequestTimings() {
    }

    static RequestTimings start() {
        RequestTimings timings = new RequestTimings();
        CURRENT.set(timings);
        return timings;
    }

    static void clear() {
        CURRENT.remove();
    }

    /** Marca el momento en que termina la cadena de Spring Security. */
    public static void markSecurityDone() {
        RequestTimings timings = CURRENT.get();
        if (timings != null && timings.securityDone < 0) {
            timings.securityDone = System.nanoTime();
        }
    }

    /** Suma tiempo de base de datos (conexión y consultas). */
    public static void addDatabaseTime(long nanos) {
        RequestTimings timings = CURRENT.get();
        if (timings != null) {
            timings.dbNanos += nanos;
        }
    }

    long startNanos() {
        return start;
    }

    long securityDone() {
        return securityDone;
    }

    long databaseNanos() {
        return dbNanos;
    }
}
