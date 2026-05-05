package parallel;

import schedule.selfSchedule; 

public class CalculPI_Parallel_SelfSched {

    final static long N = 2_000_000_000;
    final static int numThreads = 4; 
    
    // On définit une taille de paquet (groupSize)
    final static long groupSize = 2_000_000; 

    // Instance du contremaître "Self-Scheduling"
    static selfSchedule dynamicSched = new selfSchedule(1, N, groupSize);

    public static void main(String args[]) {
        long startTime = System.currentTimeMillis();
        double piTotal = 1.0;

        Task[] task_array = new Task[numThreads];
        Thread[] thread_array = new Thread[numThreads];

        // 1. Création des tâches et des threads
        for (int i = 0; i < numThreads; i++) {
            task_array[i] = new Task();
            thread_array[i] = new Thread(task_array[i]);
        }

        // 2. Lancement des threads
        for (int i = 0; i < numThreads; i++) {
            thread_array[i].start();
        }

        // 3. Attente de la fin des calculs
        for (int i = 0; i < numThreads; i++) {
            try {
                thread_array[i].join();
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }

        // 4. Somme des résultats partiels
        for (int i = 0; i < numThreads; i++) {
            piTotal += task_array[i].pi;
        }

        long stopTime = System.currentTimeMillis();
        long elapsedTime = stopTime - startTime;

        System.out.println("PI = " + 4 * piTotal);
        System.out.println("N = " + N);
        System.out.println("Threads utilisés : " + numThreads);
        System.out.println("Temps d'exécution : " + elapsedTime + " ms (" + elapsedTime / 1000.0 + " s)");
    }

    static class Task implements Runnable {
        double pi = 0.0; // Résultat local à ce thread

        @Override
        public void run() {
            selfSchedule.LoopRange range;
            
            // Le thread demande un paquet, travaille, puis revient en demander un autre
            // jusqu'à ce que loopGetRange() renvoie null (plus de travail).
            while ((range = dynamicSched.loopGetRange()) != null) {
                for (long i = range.start; i <= range.end; i++) {
                    // Formule de Leibniz
                    pi += Math.pow(-1, i % 2) * 1.0 / (2.0 * ((double) i) + 1.0);
                }
            }
        }
    }
}