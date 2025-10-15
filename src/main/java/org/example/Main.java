// src/main/java/org/example/Main.java

package org.example;

import java.lang.Thread;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class Main {

    // A simple deterministic scheduler that runs tasks immediately.
    static class DeterministicScheduler implements Executor {
        @Override
        public void execute(Runnable command) {
            System.out.println("[Scheduler] >> Running a task deterministically.");
            command.run();
            System.out.println("[Scheduler] << Task finished.");
        }
    }

    /**
     * This is the corrected helper method, adapted from the OpenJDK benchmark.
     * It correctly finds the internal VirtualThreadBuilder class and its constructor.
     */
    private static Thread.Builder.OfVirtual virtualThreadBuilder(Executor scheduler) {
        try {
            // This is the correct internal class name
            Class<?> clazz = Class.forName("java.lang.ThreadBuilders$VirtualThreadBuilder");
            Constructor<?> ctor = clazz.getDeclaredConstructor(Executor.class);
            ctor.setAccessible(true);
            return (Thread.Builder.OfVirtual) ctor.newInstance(scheduler);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException re) {
                throw re;
            }
            throw new RuntimeException(e);
        } catch (Exception e) {
            // Catch other reflection-related exceptions
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("--- Using the correct reflection method from OpenJDK tests ---");

        // 1. Create our custom scheduler
        Executor myScheduler = new DeterministicScheduler();

        // 2. Get the pre-configured builder using the correct helper method
        Thread.Builder.OfVirtual builder = virtualThreadBuilder(myScheduler);
        System.out.println("✅ Successfully created builder using the test helper method.");

        // 3. Use the builder to create a factory and run a thread
        ThreadFactory factory = builder.name("my-virtual-thread-", 0).factory();
        Thread virtualThread = factory.newThread(() -> {
            System.out.println("   [Thread] Hello from the virtual thread!");
        });

        virtualThread.start();
        virtualThread.join();

        System.out.println("\n--- Done ---");
    }
}