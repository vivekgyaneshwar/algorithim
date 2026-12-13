package challenges;
import java.util.Arrays;
import java.util.PriorityQueue;

public class MeetingRooms {

    public  int minMeetingRooms(int[][] meetings) {

        if (meetings == null || meetings.length == 0) {
            return 0;
        }

        // Sort meetings by start time
        Arrays.sort(meetings,
            (a, b) -> Integer.compare(a[0], b[0]));

        // Min Heap stores meeting end times
        PriorityQueue<Integer> minHeap =
            new PriorityQueue<>();

        for (int[] meeting : meetings) {

            int start = meeting[0];
            int end = meeting[1];

            // Reuse rooms whose meetings have finished
            if (!minHeap.isEmpty()
                    && minHeap.peek() <= start) {
                minHeap.poll();
            }

            // Allocate room for current meeting
            minHeap.offer(end);
        }

        return minHeap.size();
    }

    public static void main(String[] args) {

        int[][] meetings = {
            {1, 5},
            {2, 6},
            {4, 8},
            {9, 12},
            {10, 15}
        };

        System.out.println(
            (new MeetingRooms()).minMeetingRooms(meetings)
        );
    }
}
