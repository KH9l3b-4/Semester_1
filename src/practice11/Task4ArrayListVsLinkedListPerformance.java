package practice11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Завдання 2
 * Порівнює продуктивність вставки у список та демонструє сортування і представлення subList.
 * */

public class Task4ArrayListVsLinkedListPerformance {
    private static final int BENCHMARK_SIZE = 20_000;

    public static void main(String[] args) {
        System.out.println("================ БЕНЧМАРК ТА РОБОТА ЗІ СПИСКАМИ ================");
        benchmarkInsertionsAtBeginning();
        benchmarkInsertionsInMiddle();
        demonstrateSorting();
        demonstrateSubList();
        System.out.println("================================================================");
    }

    private static void benchmarkInsertionsAtBeginning() {
        long arrayNanos = measureInsertionAtBeginning(new ArrayList<>());
        long linkedNanos = measureInsertionAtBeginning(new LinkedList<>());

        System.out.printf("1. БЕНЧМАРК ВСТАВКИ У ПОЧАТОК СПИСКУ (на %,d елементів):%n",
                BENCHMARK_SIZE);
        printTimes(arrayNanos, linkedNanos);
        System.out.println("   (Висновок: LinkedList зазвичай виграє при частих вставках на початку.)\n");
    }

    private static void benchmarkInsertionsInMiddle() {
        long arrayNanos = measureInsertionInMiddle(new ArrayList<>());
        long linkedNanos = measureInsertionInMiddle(new LinkedList<>());

        System.out.printf("2. БЕНЧМАРК ВСТАВКИ В СЕРЕДИНУ СПИСКУ (на %,d елементів):%n",
                BENCHMARK_SIZE);
        printTimes(arrayNanos, linkedNanos);
        System.out.println();
    }

    private static long measureInsertionAtBeginning(List<Integer> list) {
        long startedAt = System.nanoTime();
        for (int i = 0; i < BENCHMARK_SIZE; i++) {
            list.add(0, i);
        }
        return System.nanoTime() - startedAt;
    }

    private static long measureInsertionInMiddle(List<Integer> list) {
        long startedAt = System.nanoTime();
        for (int i = 0; i < BENCHMARK_SIZE; i++) {
            list.add(list.size() / 2, i);
        }
        return System.nanoTime() - startedAt;
    }

    private static void printTimes(long arrayNanos, long linkedNanos) {
        System.out.printf("  - Час для ArrayList: %8.2f мс%n", arrayNanos / 1_000_000.0);
        System.out.printf("  - Час для LinkedList: %8.2f мс%n", linkedNanos / 1_000_000.0);
    }

    private static void demonstrateSorting() {
        List<Integer> values = new ArrayList<>(List.of(45, 12, 89, 3, 22, 67));
        System.out.println("3. СОРТУВАННЯ СПИСКУ:");
        System.out.println("   До сортування: " + values);
        Collections.sort(values);
        System.out.println("   Після сортування: " + values);
    }

    private static void demonstrateSubList() {
        List<Integer> values = new ArrayList<>(List.of(3, 12, 22, 45, 67, 89));
        List<Integer> subList = values.subList(1, 4);

        System.out.println("\n4. РОБОТА З subList():");
        System.out.println("   Оригінальний список: " + values);
        System.out.println("   Виділений subList (від індексу 1 до 4): " + subList);
        subList.set(0, 999);
        System.out.println("   Змінюємо елемент у subList на 999...");
        System.out.println("   Оновлений оригінальний список: " + values);
    }
}
