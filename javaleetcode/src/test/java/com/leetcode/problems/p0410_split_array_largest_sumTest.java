package com.leetcode.problems;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class p0410_split_array_largest_sumTest {

    @FunctionalInterface
    interface SplitArraySolver {
        int splitArray(int[] nums, int k);
    }

    private final p0410_split_array_largest_sum solution =
            new p0410_split_array_largest_sum();

    private void assertAllScenarios(SplitArraySolver solver) {
        // 1. LeetCode official examples & full k = 1..5 sweep on [7, 2, 5, 10, 8]
        assertEquals(32, solver.splitArray(new int[]{7, 2, 5, 10, 8}, 1));
        assertEquals(18, solver.splitArray(new int[]{7, 2, 5, 10, 8}, 2));
        assertEquals(14, solver.splitArray(new int[]{7, 2, 5, 10, 8}, 3));
        assertEquals(10, solver.splitArray(new int[]{7, 2, 5, 10, 8}, 4));
        assertEquals(10, solver.splitArray(new int[]{7, 2, 5, 10, 8}, 5));
        assertEquals(9, solver.splitArray(new int[]{1, 2, 3, 4, 5}, 2));
        assertEquals(4, solver.splitArray(new int[]{1, 4, 4}, 3));

        // 2. Zero-value edge cases (LC 410 allows 0 <= nums[i])
        assertEquals(0, solver.splitArray(new int[]{0}, 1));
        assertEquals(0, solver.splitArray(new int[]{0, 0, 0}, 2));
        assertEquals(0, solver.splitArray(new int[]{0, 0, 0, 0}, 4));
        assertEquals(5, solver.splitArray(new int[]{0, 0, 5, 0, 0}, 3));
        assertEquals(1, solver.splitArray(new int[]{1, 0, 0, 0, 1}, 2));
        assertEquals(10, solver.splitArray(new int[]{0, 10, 0}, 2));

        // 3. Single-element & extreme k boundaries (k == 1, k == nums.length)
        assertEquals(42, solver.splitArray(new int[]{42}, 1));
        assertEquals(1_000_000, solver.splitArray(new int[]{1_000_000}, 1));
        assertEquals(15, solver.splitArray(new int[]{1, 2, 3, 4, 5}, 1));
        assertEquals(5, solver.splitArray(new int[]{1, 2, 3, 4, 5}, 5));

        // 4. Tricky partition & bound cases (multi-element last part, wasted capacity, order matters)
        // [7] | [2, 5] -> 7 (catches DP bug that only checks length-1 last parts -> 9)
        assertEquals(7, solver.splitArray(new int[]{7, 2, 5}, 2));
        // ceilAvg = 15, maxValue = 10, answer = 20 (inside tight upper bound L + M - 1 = 24)
        assertEquals(20, solver.splitArray(new int[]{10, 10, 10}, 2));
        assertEquals(19, solver.splitArray(new int[]{9, 10, 9}, 2));
        assertEquals(20, solver.splitArray(new int[]{10, 20}, 2));
        // Optimal cap 10 can pack [1, 1] and [10] in 2 parts even though k = 3
        assertEquals(10, solver.splitArray(new int[]{1, 1, 10}, 3));
        assertEquals(10, solver.splitArray(new int[]{10, 1, 1}, 3));
        // Elements cannot be reordered
        assertEquals(11, solver.splitArray(new int[]{1, 10, 1}, 2));
        assertEquals(3, solver.splitArray(new int[]{2, 3, 1, 1, 1, 1, 1}, 5));

        // 5. Strictly increasing, strictly decreasing, exponential, all-equal, and heavy outliers
        assertEquals(9, solver.splitArray(new int[]{1, 2, 3, 4, 5, 6}, 3));
        assertEquals(9, solver.splitArray(new int[]{6, 5, 4, 3, 2, 1}, 3));
        assertEquals(32, solver.splitArray(new int[]{1, 2, 4, 8, 16, 32}, 2));
        assertEquals(14, solver.splitArray(new int[]{7, 7, 7, 7, 7}, 3));
        assertEquals(14, solver.splitArray(new int[]{7, 7, 7, 7, 7, 7}, 3));
        assertEquals(1_000_000, solver.splitArray(new int[]{1, 1, 1, 1, 1_000_000}, 2));
        assertEquals(1_000_002, solver.splitArray(new int[]{1_000_000, 1, 1, 1, 1_000_000}, 2));
    }

    private void assertMaxConstraintStressTest(SplitArraySolver solver) {
        // LeetCode max constraints: n = 1,000, nums[i] = 1,000,000 (total = 1,000,000,000), k <= 50
        int n = 1_000;
        int[] maxNums = new int[n];
        Arrays.fill(maxNums, 1_000_000);

        assertEquals(1_000_000_000, solver.splitArray(maxNums, 1));
        assertEquals(500_000_000, solver.splitArray(maxNums, 2));
        assertEquals(334_000_000, solver.splitArray(maxNums, 3));
        assertEquals(20_000_000, solver.splitArray(maxNums, 50));
    }

    // ==================== Tests for splitArray (Approach 1: Binary Search + Prefix Sum Jump) ====================

    @Test
    void testSplitArrayAllScenarios() {
        assertAllScenarios(solution::splitArray);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testSplitArrayMaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::splitArray);
    }

    // ==================== Tests for splitArray2 (Approach 2: Binary Search + Linear Greedy) ====================

    @Test
    void testSplitArray2AllScenarios() {
        assertAllScenarios(solution::splitArray2);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testSplitArray2MaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::splitArray2);
    }

    // ==================== Tests for splitArray3 (Approach 3: 2D Partition DP) ====================

    @Test
    void testSplitArray3AllScenarios() {
        assertAllScenarios(solution::splitArray3);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testSplitArray3MaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::splitArray3);
    }

    // ==================== Cross-Implementation Consistency Check ====================

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testAllImplementationsAgreeOnRandomizedInputs() {
        Random random = new Random(42);
        for (int trial = 0; trial < 200; trial++) {
            int n = random.nextInt(100) + 1;
            int[] nums = new int[n];
            // Mix dense random arrays and zero-heavy sparse arrays
            boolean sparseZeros = (trial % 4 == 0);
            for (int i = 0; i < n; i++) {
                nums[i] = (sparseZeros && random.nextBoolean()) ? 0 : random.nextInt(1_001);
            }
            int k = random.nextInt(Math.min(50, n)) + 1;

            int expected = solution.splitArray(nums, k);
            assertEquals(expected, solution.splitArray2(nums, k),
                    "Mismatch between splitArray and splitArray2 on trial " + trial);
            assertEquals(expected, solution.splitArray3(nums, k),
                    "Mismatch between splitArray and splitArray3 on trial " + trial);
        }
    }
}
