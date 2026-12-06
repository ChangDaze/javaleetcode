package com.leetcode.problems;

public class p0198_house_robber {
    public int rob(int[] nums) {

        // dp for the accumulated valid money rob for 0 ~ i houses.
        int[] dp = new int[nums.length];

        for (int i = 0; i < nums.length; i ++) {
            if(i == 0) {
                dp[i] = nums[0];
                continue;
            }else if (i == 1){
                dp[i] = Math.max(nums[0], nums[1]);
                continue;
            }

            // transition : can only rob not adjacent house, so compare adjacent + not rob this house and not adjacent + rob this house, which better.
            dp[i] = Math.max(dp[i - 1], dp[i-2] + nums[i]);
        }

        // If nums were empty, dp[nums.length - 1] would throw exception. but this question promises n ≥ 1 .
        return dp[nums.length - 1];
    }

    public int rob2(int[] nums) {

        // dp for the accumulated valid money rob for nums 0 ~ i-1 houses.
        int n = nums.length;
        int[] dp = new int[n+1]; // use dummy head to avoid keep checking special case in loop.
        dp[1] = nums[0]; // this is guaranteed length >= 1 .

        for (int i = 2; i <= n; i ++) {
            // transition : can only rob not adjacent house, so compare adjacent + not rob this house and not adjacent + rob this house, which better.
            dp[i] = Math.max(dp[i - 1], dp[i-2] + nums[i - 1]); // notice : dp i correspond to nums i - 1
        }

        return dp[n];
    }

    public int rob3(int[] nums) {

        // use rolling dp
        int prev2 = 0;
        int prev1 = 0;

        for (int num : nums) {
            // transition : can only rob not adjacent house, so compare adjacent + not rob this house and not adjacent + rob this house, which better.
            int cur = Math.max(prev1, prev2 + num);

            // rolling
            prev2 = prev1;
            prev1 = cur;
        }

        // return last cur
        return prev1;
    }
}
