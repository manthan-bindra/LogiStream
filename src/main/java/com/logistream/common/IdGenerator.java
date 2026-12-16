package com.logistream.common;
import java.util.concurrent.atomic.AtomicLong;
public final class IdGenerator {
    private static final AtomicLong NEXT = new AtomicLong(1000);
    private IdGenerator() {}
    public static long next() { return NEXT.incrementAndGet(); }
}
