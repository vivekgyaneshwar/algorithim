
package challenges;

public class MaximumSubarray {

    public static int maxSubArray(int[] nums) {

        int currentSum = nums[0];
        int maxSum = nums[0];

        int tempStart = 0;
        int start = 0;
        int end = 0;

        for (int i = 1; i < nums.length; i++) {

            // Decide whether to extend or start fresh
            if (nums[i] > currentSum + nums[i]) {
                currentSum = nums[i];
                tempStart = i;
            } else {
                currentSum += nums[i];
            }

            // Update global maximum and its indices
            if (currentSum > maxSum) {
                maxSum = currentSum;
                start = tempStart;
                end = i;
            }
        }

        System.out.println("Start index: " + start);
        System.out.println("End index: " + end);

        return maxSum;
    }

    public static void main(String[] args) {

        int[] nums = {-2, 1, -3, 4, -1, 2, 1, -5, 4};

        System.out.println("Maximum sum: " + maxSubArray(nums));
    }
}
