package com.benin.evolved.common.utils;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/4 23:31
 */
public class DatabaseLock {
    private static final Lock lock = new ReentrantLock();

    public static void acquireLock() {
        lock.lock();
    }

    public static void releaseLock() {
        lock.unlock();
    }
}