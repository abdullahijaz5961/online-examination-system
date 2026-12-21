package com.exam.submission;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public final class DuplicateSubmissionGuard {

    private final Set<String> registeredKeys = new HashSet<>();
    private final Lock lock = new ReentrantLock();

    public boolean tryRegister(String submissionKey) {
        lock.lock();
        try {
            return registeredKeys.add(submissionKey);
        } finally {
            lock.unlock();
        }
    }

    public boolean isRegistered(String submissionKey) {
        lock.lock();
        try {
            return registeredKeys.contains(submissionKey);
        } finally {
            lock.unlock();
        }
    }

    public void release(String submissionKey) {
        lock.lock();
        try {
            registeredKeys.remove(submissionKey);
        } finally {
            lock.unlock();
        }
    }
}
