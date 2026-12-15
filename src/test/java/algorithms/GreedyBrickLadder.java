package algorithms;

import java.util.PriorityQueue;
import java.util.Scanner;

public class GreedyBrickLadder {

    /**
     * Returns the furthest building that can be reached.
     * A positive difference in height requires either one ladder or bricks.
     * The greedy choice is to use ladders for the largest required climbs.
     */
    public static int furthestBuilding(int[] heights, int bricks, int ladders) {
        if (heights == null) {
            throw new IllegalArgumentException("heights must not be null");
        }

        PriorityQueue<Integer> ladderClimbs = new PriorityQueue<>();

        for (int i = 1; i < heights.length; i++) {
            int climb = heights[i] - heights[i - 1];
            if (climb <= 0) {
                continue;
            }

            ladderClimbs.offer(climb);

            if (ladderClimbs.size() > ladders) {
                bricks -= ladderClimbs.poll();
            }

            if (bricks < 0) {
                return i - 1;
            }
        }

        return heights.length - 1;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter number of buildings: ");
        int n = scanner.nextInt();
        int[] heights = new int[n];

        System.out.println("Enter building heights:");
        for (int i = 0; i < n; i++) {
            heights[i] = scanner.nextInt();
        }

        System.out.print("Enter number of bricks: ");
        int bricks = scanner.nextInt();

        System.out.print("Enter number of ladders: ");
        int ladders = scanner.nextInt();

        int furthestBuilding = furthestBuilding(heights, bricks, ladders);
        System.out.println("Furthest building that can be reached: " + furthestBuilding);

        scanner.close();
    }

}
