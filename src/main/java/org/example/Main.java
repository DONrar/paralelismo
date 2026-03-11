package org.example;

/**
 * Taller: Concurrencia y Paralelismo en Java
 * Ejercicio 1 – Paralelismo
 *
 * Calcula la suma de los números del 1 al 1,000,000
 * dividiendo el trabajo en 4 hilos que operan en paralelo.
 */
public class Main {
    /**
     * Runnable que suma un rango de enteros y almacena el resultado parcial.
     */
    static class SumadorParcial implements Runnable {
        private final long inicio;
        private final long fin;
        private long resultado;

        public SumadorParcial(long inicio, long fin) {
            this.inicio = inicio;
            this.fin = fin;
        }

        @Override
        public void run() {
            resultado = 0;
            for (long i = inicio; i <= fin; i++) {
                resultado += i;
            }
            System.out.printf("Hilo %-20s calculó rango [%,d – %,d] → parcial = %,d%n",
                    Thread.currentThread().getName(), inicio, fin, resultado);
        }

        public long getResultado() {
            return resultado;
        }
    }

    public static void main(String[] args) throws InterruptedException {

        // Definir los 4 rangos de trabajo
        SumadorParcial[] tareas = {
                new SumadorParcial(       1,  250_000),
                new SumadorParcial( 250_001,  500_000),
                new SumadorParcial( 500_001,  750_000),
                new SumadorParcial( 750_001, 1_000_000)
        };

        // Crear e iniciar los hilos
        Thread[] hilos = new Thread[tareas.length];
        for (int i = 0; i < tareas.length; i++) {
            hilos[i] = new Thread(tareas[i], "Hilo-" + (i + 1));
            hilos[i].start();
        }

        // Esperar a que todos los hilos finalicen (join)
        for (Thread hilo : hilos) {
            hilo.join();
        }

        // Sumar los resultados parciales
        long sumaTotal = 0;
        for (SumadorParcial tarea : tareas) {
            sumaTotal += tarea.getResultado();
        }

        System.out.println("─".repeat(60));
        System.out.printf("Suma total (1 al 1,000,000) = %,d%n", sumaTotal);

        // Verificación matemática: n*(n+1)/2
        long esperado = (long) 1_000_000 * 1_000_001 / 2;
        System.out.printf("Valor esperado  [n*(n+1)/2] = %,d%n", esperado);
        System.out.println("¿Resultado correcto? " + (sumaTotal == esperado ? "✔ SÍ" : "✘ NO"));
    }
}