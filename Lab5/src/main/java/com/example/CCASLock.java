package com.example;

import java.util.concurrent.atomic.AtomicInteger;

class CCASLock implements MyLock {

    private AtomicInteger state = new AtomicInteger(0);

    @Override
    public void lock() {
        while (true) {

            while (state.get() == 1) {

            }

            if (state.compareAndSet(0, 1)) {
                return;
            }

        }
    }

    @Override
    public void unlock() {
        state.set(0);
    }
}