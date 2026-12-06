package com.leetcode.problems;

public class p0410_split_array_largest_sum {
    public int splitArray(int[] nums, int k) {
        // slice nums to k part, and make max part sum minimal
        // total sum is fixed, so we need make each part value as average as possible. how can we do ? we can decide each part's length.
        // but if there have edge high or low value, we only can make it as short or long as possible

        // and all value positive, so we can use prefix sum.

        // find least average and prefix

        int[] prefixSums = new int[nums.length+1]; // +1 for dummy head
        int maxValue = 0;
        int total = 0;
        for(int i = 0; i < nums.length; i++) {
            total += nums[i];
            prefixSums[i+1] = total;
            if(nums[i] > maxValue) {
                maxValue = nums[i];
            }
        }

        // prune
        if (total == 0) return 0;
        if (k == nums.length) return maxValue; // each element is its own subarray, so we only need fit least requirement to can carry max value.

        int leastAverage = Math.max (maxValue,(total - 1) / k + 1); // -1, +1 for int calculate ceiling, higher than this average only can slice <= k part.

        // but least average may not fit on each part, like average is 15 for [10, 20]  so we can keep try until 20 to slice array to two part.
        // but we also don't endless try, so we can try to find upper limit.

        int upperLimit = Math.min(total, leastAverage + maxValue - 1); // This is mean what make average can't work mostly because edge high, so we leave edge as buffer, besides that we can guarantee each slice at least have least average.

        // so we find out the scope and use binary search to boost the trial proceed.
        int l = leastAverage;
        int r = upperLimit;

        while (l < r) {
            int mid = l + (r - l) / 2; // division close to left so and l = mid + 1, so there would not be infinite l not change.

            if(averageCanHandlePrefix(prefixSums, k, mid)){
                r = mid;
            }
            else {
                l = mid + 1; // mid at least need meet k requirement, so we can give up mid at this point.
            }
        }

        // l definitely be minimal , because, when only 19 and 20 meet requirement, we chose 19, and that means one of slice can perfectly fit 19 so it and 20 have some empty space waste.

        return l; // because guarantee we have answer, so greedy trial a average value as answer to answer.
    }

    private boolean averageCanHandlePrefix(int[] prefixSums, int k, int averageValue) {
        int n = prefixSums.length - 1;
        int cur = 0;

        // this function's target is find out this average can slice nums to target parts.
        for (int p = 0; p < k; p++){

            // early exit, can check before this round handle (optional)
            int remaining = prefixSums[n] - prefixSums[cur];
            if (remaining <= averageValue) return true; // don't need another binary search
            if (remaining > (long) (k-p) * averageValue) return false;  // definitely can't fulfill need in remain days.


            // we can use normal loop, but because is assured ascending on prefix, we still can use binary search.

            // value
            int target = prefixSums[cur] + averageValue;

            // index
            int l = cur + 1; // because each average value at least can handle one element, so + 1 for that (optional), but this should combine with remaining <= averageValue to avoid overflow
            int r = n;

            while (l < r) {
                int mid = l + ( r - l + 1) / 2; // division would close to right to avoid l infinite not change. because we set l = mid when == target.
                // (prefixSums[mid] - prefixSums[cur] <= averageValue) can replace by this to avoid overflow (optional)
                if(prefixSums[mid] <= target) // we want to find the most right index in this slice to meet <= k part requirement, so we need contain mid.
                {
                    l = mid;
                }
                else { // > target, we don't need, so -1 , because that mean this slice can't reach this mid.
                    r = mid - 1;
                }
            }

            cur = l; // end at l = r, so cur also = r

            if (cur == n){ // this is mean this average value can slice nums to <= k part.
                return true;
            }
        }

        return false;
    }

    public int splitArray2(int[] nums, int k) {
        // slice nums to k part, and make max part sum minimal
        // total sum is fixed, so we need make each part value as average as possible. how can we do ? we can decide each part's length.
        // but if there have edge high or low value, we only can make it as short or long as possible

        int maxValue = 0;
        int total = 0;
        for (int num : nums) {
            total += num;
            if (num > maxValue) {
                maxValue = num;
            }
        }

        // prune
        if (total == 0) return 0;
        if (k == nums.length) return maxValue; // each element is its own subarray, so we only need fit least requirement to can carry max value.

        int leastAverage = Math.max (maxValue,(total - 1) / k + 1); // -1, +1 for int calculate ceiling, higher than this average only can slice <= k part.

        // but least average may not fit on each part, like average is 15 for [10, 20]  so we can keep try until 20 to slice array to two part.
        // but we also don't endless try, so we can try to find upper limit.

        int upperLimit = Math.min(total, leastAverage + maxValue - 1); // This is mean what make average can't work mostly because edge high, so we leave edge as buffer, besides that we can guarantee each slice at least have least average.

        // so we find out the scope and use binary search to boost the trial proceed.
        int l = leastAverage;
        int r = upperLimit;

        while (l < r) {
            int mid = l + (r - l) / 2; // division close to left so and l = mid + 1, so there would not be infinite l not change.

            if(averageCanHandle(nums, k, mid)){
                r = mid;
            }
            else {
                l = mid + 1; // mid at least need meet k requirement, so we can give up mid at this point.
            }
        }

        // l definitely be minimal , because, when only 19 and 20 meet requirement, we chose 19, and that means one of slice can perfectly fit 19 so it and 20 have some empty space waste.

        return l; // because guarantee we have answer, so greedy trial a average value as answer to answer.
    }

    private boolean averageCanHandle(int[] nums,int k, int averageValue) {
        int turns = 1; // basic one turn
        int cur = 0;
        for(int num : nums) {
            cur+= num;

            if(cur > averageValue){ // need next turn
                turns++;

                if(turns > k) return false; // over the requirement.
                cur = num;
            }
        }

        return true;
    }

    public int splitArray3(int[] nums, int k) {

        // find prefix
        int[] prefixSums = new int[nums.length+1]; // +1 for dummy head
        int maxValue = 0;
        int total = 0;
        for(int i = 0; i < nums.length; i++) {
            total += nums[i];
            prefixSums[i+1] = total;
            if(nums[i] > maxValue) {
                maxValue = nums[i];
            }
        }

        // prune (if element have negative value, these prune should not use)
        if (total == 0) return 0;
        if (k == nums.length) return maxValue;


        // declare dp
        // question, dp[j][i] : for 0 ~ i-1 elements, what is the minimal sum for slice to j parts ?
        // sub question, if I control the last part (every possible part of last part), we need find correspond  dp[j-1][i-x] (x for last part's length) to compare to find answer fo dp[j][i]
        // we need return dp[k][n]
        int n = nums.length;
        int[][] dp = new int[k+1][n+1]; // first column and row just the dummy elements, row for part, column for element.

        // fill base case
        for (int i = 1; i < prefixSums.length; i++){
            dp[1][i] = prefixSums[i];
        }

        // fill rows 2 to k (state , transition)
        for(int j = 2; j <= k; j++)
        {
            // fill the row by loop
            for(int i = j; i <= n; i++) // start from i = j, because i elements can be j parts, but 1 element can't be 2 parts. so skip the impossible part.
            {
                // fill the column one by one for this row
                int best = Integer.MAX_VALUE;
                for(int p = j - 1; p <= i - 1; p++) // p for elements before last part length, it at least j - 1 for 1 element 1 part to i - 1 for at least leave one element for last part.
                {
                    // find each potential last part for this point to compare
                    int lastPart = prefixSums[i] - prefixSums[p];
                    int candidate = Math.max(dp[j-1][p], lastPart);
                    best = Math.min(best, candidate);
                }
                dp[j][i] = best;
            }
        }

        // this method compare to approach 1 and 2, it can handle element be negative, when element be negative, binary search can't solve directly.
        return dp[k][n];
    }
}
