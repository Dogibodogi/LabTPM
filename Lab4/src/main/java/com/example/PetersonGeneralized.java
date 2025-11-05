package com.example;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class PetersonGeneralized {
    private static final int LIMIT = 150000;
    private static int n;

    private static AtomicIntegerArray level;
    private static AtomicIntegerArray victim;

    private static AtomicInteger counter;

    private static AtomicIntegerArray accessCount;

    static class CounterThread extends Thread {
        private int threadId;

        public CounterThread(int id) {
            this.threadId = id;
        }

        private void lock() {
            for (int L = 1; L < n; L++) {
                level.set(threadId, L);
                victim.set(L, threadId);

                boolean wait;
                do {
                    wait = false;
                    for (int k = 0; k < n; k++) {
                        if (k != threadId && level.get(k) >= L && victim.get(L) == threadId) {
                            wait = true;
                            break;
                        }
                    }
                } while (wait);
            }
        }

        private void unlock() {
            level.set(threadId, 0);
        }

        @Override
        public void run() {
            while (true) {
                lock();

                int currentValue = counter.get();
                if (currentValue >= LIMIT) {
                    unlock();
                    break;
                }

                counter.incrementAndGet();
                accessCount.incrementAndGet(threadId);

                unlock();
            }
        }
    }

    public static void test(int numThreads) throws InterruptedException {
        n = numThreads;

        level = new AtomicIntegerArray(n);
        victim = new AtomicIntegerArray(n);
        counter = new AtomicInteger(0);
        accessCount = new AtomicIntegerArray(n);

        for (int i = 0; i < n; i++) {
            level.set(i, 0);
            victim.set(i, 0);
            accessCount.set(i, 0);
        }

        Thread[] threads = new Thread[n];

        for (int i = 0; i < n; i++) {
            threads[i] = new CounterThread(i);
        }

        long startTime = System.currentTimeMillis();

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("Numar de thread-uri: " + n);
        System.out.println("Valoarea finala a contorului: " + counter.get());
        System.out.println("Durata totala de executie: " + duration + " ms");
        System.out.println("\nNumar de accese per thread:");

        int totalAccesses = 0;
        for (int i = 0; i < n; i++) {
            int accesses = accessCount.get(i);
            totalAccesses += accesses;
            System.out.println("  Thread " + i + ": " + accesses + " accese");
        }

        System.out.println("\nTotal accese: " + totalAccesses);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Algoritmul generalizat a lui Peterson:\n");

        test(2);
        test(4);
        test(6);
        test(15);
    }
}