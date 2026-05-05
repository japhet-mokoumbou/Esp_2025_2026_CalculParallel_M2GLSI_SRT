package parallel;

import schedule.guidedSelfSchedule;

public class CalculPI_Parallel_StaticGuidedSelf {

    final static int N          = 2_000_000_000;
    final static int numThreads = 4;
    final static int minSize    = 500_000;

    static guidedSelfSchedule guidedSched = new guidedSelfSchedule(1, N, numThreads, minSize);

    public static void main(String args[]) {
        long startTime = System.currentTimeMillis();
        double piTotal = 1.0;

        Task[]   task_array   = new Task[numThreads];
        Thread[] thread_array = new Thread[numThreads];

        for (int i = 0; i < numThreads; i++) {
            task_array[i]   = new Task();
            thread_array[i] = new Thread(task_array[i]);
        }

        for (int i = 0; i < numThreads; i++) {
            thread_array[i].start();
        }

        for (int i = 0; i < numThreads; i++) {
            try {
                thread_array[i].join();
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }

        for (int i = 0; i < numThreads; i++) {
            piTotal += task_array[i].pi;
        }

        long stopTime    = System.currentTimeMillis();
        long elapsedTime = stopTime - startTime;

        System.out.println("PI = " + 4 * piTotal);
        System.out.println("N  = " + N);
        System.out.println("Threads utilises    : " + numThreads);
        System.out.println("Taille chunk min    : " + minSize);
        System.out.println("Temps d'execution   : " + elapsedTime + " ms (" + elapsedTime / 1000.0 + " s)");
    }

    static class Task implements Runnable {
        double pi = 0.0;

        @Override
        public void run() {
            guidedSelfSchedule.LoopRange range;
            while ((range = guidedSched.loopGetRange()) != null) {
                for (int i = range.start; i <= range.end; i++) {
                    pi += Math.pow(-1, i % 2) * 1.0 / (2.0 * ((double) i) + 1.0);
                }
            }
        }
    }
}
