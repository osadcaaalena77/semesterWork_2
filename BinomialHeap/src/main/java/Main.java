import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class Main {
    public static void main(String[] args) throws IOException {
        int n = 10000;
        int searchCount = 100;
        int deleteCount = 1000;
        Random rand = new Random(42);
        int[] data = new int[n];
        for (int i = 0; i < n; i++) data[i] = rand.nextInt(100000) + 1;

        BinomialHeap heap = new BinomialHeap();

        // Массивы для хранения результатов
        long[] insertTime = new long[n];
        long[] insertOps = new long[n];
        long[] searchTime = new long[searchCount];
        long[] searchOps = new long[searchCount];
        long[] deleteTime = new long[deleteCount];
        long[] deleteOps = new long[deleteCount];

        // 3. Вставка
        for (int i = 0; i < n; i++) {
            long t0 = System.nanoTime();
            heap.insert(data[i]);
            long t1 = System.nanoTime();
            insertTime[i] = t1 - t0;
            insertOps[i] = heap.ops;
        }

        // 4. Поиск
        for (int i = 0; i < searchCount; i++) {
            int idx = rand.nextInt(n);
            long t0 = System.nanoTime();
            heap.search(data[idx]);
            long t1 = System.nanoTime();
            searchTime[i] = t1 - t0;
            searchOps[i] = heap.ops;
        }

        // 5. Удаление
        for (int i = 0; i < deleteCount; i++) {
            int idx = rand.nextInt(n);
            long t0 = System.nanoTime();
            heap.delete(data[idx]);
            long t1 = System.nanoTime();
            deleteTime[i] = t1 - t0;
            deleteOps[i] = heap.ops;
        }

        // 6. Сохранение и вывод
        saveResults("INSERT", insertTime, insertOps);
        saveResults("SEARCH", searchTime, searchOps);
        saveResults("DELETE", deleteTime, deleteOps);

        printSummary("INSERT", insertTime, insertOps);
        printSummary("SEARCH", searchTime, searchOps);
        printSummary("DELETE", deleteTime, deleteOps);

    }

    private static void saveResults(String phase, long[] times, long[] opsArr) throws IOException {
        try (PrintWriter w = new PrintWriter(new FileWriter("results.txt", true))) {
            for (int i = 0; i < times.length; i++) {
                w.printf(phase, i + 1, times[i], opsArr[i]);
            }
        }
    }

    private static void printSummary(String phase, long[] times, long[] opsArr) {
        long sumTime = 0;
        long sumOps = 0;
        for (int i = 0; i < times.length; i++) {
            sumTime += times[i];
            sumOps += opsArr[i];
        }
        double time = (double) sumTime / times.length;
        double ops = (double) sumOps / opsArr.length;
        System.out.println("" + phase + " среднее : " + time + " нс, " + ops  + " операций");
    }
}

