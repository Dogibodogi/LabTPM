package com.example;
import java.util.concurrent.atomic.AtomicBoolean;

class TASLock implements MyLock {
    private AtomicBoolean state = new AtomicBoolean(false);

    @Override
    public void lock() {

        while (state.getAndSet(true)) {
        }
    }

    @Override
    public void unlock() {
        state.set(false);
    }
}