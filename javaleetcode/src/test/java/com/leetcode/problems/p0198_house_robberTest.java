package com.leetcode.problems;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.function.ToIntFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class p0198_house_robberTest {

    private final p0198_house_robber solution = new p0198_house_robber();

    private void assertAllScenarios(ToIntFunction<int[]> solver) {
        // 1. LeetCode official examples
        assertEquals(4, solver.applyAsInt(new int[]{1, 2, 3, 1}));
        assertEquals(12, solver.applyAsInt(new int[]{2, 7, 9, 3, 1}));

        // 2. Single-element & two-element boundaries (exercise dp[0] / dp[1] base cases)
        assertEquals(5, solver.applyAsInt(new int[]{5}));
        assertEquals(0, solver.applyAsInt(new int[]{0}));
        assertEquals(400, solver.applyAsInt(new int[]{400}));
        assertEquals(2, solver.applyAsInt(new int[]{1, 2}));
        assertEquals(2, solver.applyAsInt(new int[]{2, 1}));
        assertEquals(3, solver.applyAsInt(new int[]{3, 3}));

        // 3. Zero-value cases (LC 198 allows 0 <= nums[i])
        assertEquals(0, solver.applyAsInt(new int[]{0, 0, 0}));
        assertEquals(5, solver.applyAsInt(new int[]{0, 5, 0}));
        assertEquals(10, solver.applyAsInt(new int[]{5, 0, 0, 5}));

        // 4. Tricky: optimal path skips TWO houses in a row (greedy "every other house" fails)
        assertEquals(4, solver.applyAsInt(new int[]{2, 1, 1, 2}));     // pick idx 0, 3
        assertEquals(200, solver.applyAsInt(new int[]{100, 1, 1, 100}));
        assertEquals(200, solver.applyAsInt(new int[]{1, 100, 1, 1, 100, 1})); // pick idx 1, 4
        // Tricky: middle house beats both neighbours combined vs. the reverse
        assertEquals(3, solver.applyAsInt(new int[]{1, 3, 1}));
        assertEquals(4, solver.applyAsInt(new int[]{2, 3, 2}));
        // Odd-index sum beats even-index sum
        assertEquals(30, solver.applyAsInt(new int[]{1, 10, 1, 10, 1, 10}));

        // 5. Strictly increasing, strictly decreasing, all-equal (odd & even lengths)
        assertEquals(12, solver.applyAsInt(new int[]{1, 2, 3, 4, 5, 6}));
        assertEquals(12, solver.applyAsInt(new int[]{6, 5, 4, 3, 2, 1}));
        assertEquals(21, solver.applyAsInt(new int[]{7, 7, 7, 7, 7}));
        assertEquals(14, solver.applyAsInt(new int[]{7, 7, 7, 7}));
        assertEquals(1200, solver.applyAsInt(new int[]{400, 0, 400, 0, 400}));
    }

    private void assertMaxConstraintStressTest(ToIntFunction<int[]> solver) {
        // LeetCode max constraints: n = 100, nums[i] = 400 -> best = 50 * 400 = 20,000
        int[] allMax = new int[100];
        Arrays.fill(allMax, 400);
        assertEquals(20_000, solver.applyAsInt(allMax));

        // Alternating 400/0 starting at index 0 and at index 1
        int[] evenMax = new int[100];
        int[] oddMax = new int[100];
        for (int i = 0; i < 100; i++) {
            evenMax[i] = (i % 2 == 0) ? 400 : 0;
            oddMax[i] = (i % 2 == 1) ? 400 : 0;
        }
        assertEquals(20_000, solver.applyAsInt(evenMax));
        assertEquals(20_000, solver.applyAsInt(oddMax));

        // Beyond LC limits: n = 100,000 still linear, sum fits in int (50,000 * 400)
        int[] huge = new int[100_000];
        Arrays.fill(huge, 400);
        assertEquals(20_000_000, solver.applyAsInt(huge));
    }

    /** Exhaustive oracle: try every subset with no two adjacent bits set (small n only). */
    private static int bruteForce(int[] nums) {
        int n = nums.length;
        int best = 0;
        // O(2^n)
        for (int mask = 0; mask < (1 << n); mask++) { // see each house as bit, 0 for not rob, 1 for rub, left shift like add one more bit, so this loop try all possible even all not rob this choice.
            if ((mask & (mask >> 1)) != 0) continue; // adjacent houses robbed, right shift & original , if overlapped, not 0, that mean can skip to calculate sum.
            int sum = 0;
            // O(n)
            for (int i = 0; i < n; i++) { // check all bit, if & i equal 1 then calculate sum.
                if ((mask & (1 << i)) != 0) sum += nums[i];
            }
            best = Math.max(best, sum);
        }
        return best;
    }

    // ==================== Tests for rob (Approach 1: dp[i] = best for houses 0..i) ====================

    @Test
    void testRobAllScenarios() {
        assertAllScenarios(solution::rob);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testRobMaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::rob);
    }

    // ==================== Tests for rob2 (Approach 2: Offset dp[n + 1] with dummy head) ====================

    @Test
    void testRob2AllScenarios() {
        assertAllScenarios(solution::rob2);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testRob2MaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::rob2);
    }

    // ==================== Tests for rob3 (Approach 3: Rolling O(1) variables) ====================

    @Test
    void testRob3AllScenarios() {
        assertAllScenarios(solution::rob3);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testRob3MaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::rob3);
    }

    // ==================== Cross-Implementation Consistency vs. Brute-Force Oracle ====================

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testAllImplementationsMatchBruteForceOnRandomizedInputs() {
        Random random = new Random(42);
        for (int trial = 0; trial < 500; trial++) {
            int n = random.nextInt(15) + 1;
            int[] nums = new int[n];
            boolean sparseZeros = (trial % 4 == 0);
            for (int i = 0; i < n; i++) {
                nums[i] = (sparseZeros && random.nextBoolean()) ? 0 : random.nextInt(401);
            }

            int expected = bruteForce(nums);
            String input = Arrays.toString(nums);
            assertEquals(expected, solution.rob(nums), "rob mismatch on " + input);
            assertEquals(expected, solution.rob2(nums), "rob2 mismatch on " + input);
            assertEquals(expected, solution.rob3(nums), "rob3 mismatch on " + input);
        }
    }
}
