package challenges;


import java.util.*;

public class IPO {

    public static int findMaximizedCapital(
            int k, int w, int[] profits, int[] capital) {

        // Min Heap: projects ordered by required capital
        PriorityQueue<int[]> minCapital =
            new PriorityQueue<>(
                (a, b) -> Integer.compare(a[0], b[0])
            );

        // Max Heap: affordable projects ordered by profit
        PriorityQueue<Integer> maxProfit =
            new PriorityQueue<>(Collections.reverseOrder());

        // Add all projects to Min Heap
        for (int i = 0; i < profits.length; i++) {
            minCapital.offer(
                new int[]{capital[i], profits[i]}
            );
        }

        // Select at most k projects
        for (int i = 0; i < k; i++) {

            // Move all affordable projects to Max Heap
            while (!minCapital.isEmpty()
                    && minCapital.peek()[0] <= w) {

                int[] project = minCapital.poll();
                maxProfit.offer(project[1]);
            }

            // No affordable project remains
            if (maxProfit.isEmpty()) {
                break;
            }

            // Select the project with maximum profit
            w += maxProfit.poll();
        }

        return w;
    }

    public static void main(String[] args) {
        int k = 3;
        int w = 2;

        int[] profits = {5, 3, 8, 6};
        int[] capital = {1, 2, 4, 3};

        System.out.println(
            findMaximizedCapital(k, w, profits, capital)
        );
    }
}

