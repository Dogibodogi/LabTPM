package com.example;

import java.util.ArrayList;
import java.util.List;

public class LockTester {

    private static volatile int sharedCounter = 0;
    private static final int LIMIT = 1000000;

    static class WorkerThread extends Thread {
        private MyLock lock;
        public int increments = 0;

        public WorkerThread(MyLock lock, String name) {
            super(name);
            this.lock = lock;
        }

        @Override
        public void run() {
            while (true) {
                lock.lock();
                try {

                    if (sharedCounter >= LIMIT) {
                        break;
                    }
                    sharedCounter++;
                    increments++;
                } finally {
                    lock.unlock();
                }
            }
        }
    }

    public static void runTest(MyLock lock, int numThreads) {
        sharedCounter = 0;
        List<WorkerThread> threads = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            threads.add(new WorkerThread(lock, "Thread-" + i));
        }

        long startTime = System.nanoTime();

        for (Thread t : threads) {
            t.start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        System.out.println("--- Rezultate Test ---");
        System.out.println("Tip Lock: " + lock.getClass().getSimpleName());
        System.out.println("Numar Thread-uri: " + numThreads);
        System.out.println("Dimensiune Contor: " + LIMIT);
        System.out.println("Timp Total (ms): " + durationMs);
        System.out.println("Valoare Finala Contor Partajat: " + sharedCounter);

        System.out.println("Incrementari per thread:");
        long totalIncrements = 0;
        for (WorkerThread t : threads) {
            System.out.println("  " + t.getName() + ": " + t.increments);
            totalIncrements += t.increments;
        }
        System.out.println("Total incrementari (verificare): " + totalIncrements);
        System.out.println("------------------------\n");
    }

    public static void main(String[] args) {
        System.out.println("Rulare experimente...");

        runTest(new TASLock(), 4);
        runTest(new CCASLock(), 4);

        runTest(new TASLock(), 16);
        runTest(new CCASLock(), 16);
    }
}