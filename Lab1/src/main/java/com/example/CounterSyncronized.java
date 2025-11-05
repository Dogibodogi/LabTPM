package com.example;

import java.util.concurrent.Semaphore;

public class CounterSyncronized {
    public static final int ITERATION_NUMBER=100000;

    public static class Counter {
        private int count;
        Semaphore semaphore;

        Counter() {
            this.count=0;
            this.semaphore=new Semaphore(1);
        }
        void increment() {
            semaphore.acquireUninterruptibly();
            count++;
            semaphore.release();
        }

         void decrement(){
            semaphore.acquireUninterruptibly();
            count--;
            semaphore.release();
        }

        public int get_count(){
            return count;
        }
    }

    public static class Incrementer extends Thread{

        private Counter counter;
        public  Incrementer(Counter counter) {
            this.counter=counter;
        }

        @Override
        public void run(){
            for(int i=0; i<ITERATION_NUMBER; i++){
                counter.increment();
            }
        }

    }

    public static class Decrementer extends Thread {
        private Counter counter;
        public  Decrementer(Counter counter) {
            this.counter=counter;
        }

        @Override
        public void run(){
            for(int i=0; i<ITERATION_NUMBER; i++){
                counter.decrement();
            }
        }

    }

    public static void Test(int n, int m) throws InterruptedException {
        Counter counter = new Counter();
        Thread[] threads = new Thread[n + m];
        int threadIndex = 0;

        for (int i = 0; i < n; i++) {
            threads[threadIndex++] = new Incrementer(counter);
        }

        for (int i = 0; i < m; i++) {
            threads[threadIndex++] = new Decrementer(counter);
        }

        long startTime = System.currentTimeMillis();

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long endTime = System.currentTimeMillis();

        long durationMs = endTime - startTime;

        long expectedValue = (long)(n - m) * ITERATION_NUMBER;
        int finalValue = counter.get_count();

        System.out.println("Valoarea asteptata: " + expectedValue);
        System.out.println("Valoarea finala a contorului: " + finalValue);
        System.out.println("Durata executiei: " + durationMs + " ms");
    }

    public static void main(String[] args) throws InterruptedException {

        Test(1, 1);
        Test(2, 2);
        Test(4, 4);
        Test(4, 2);
        Test(10,30);
    }

}
