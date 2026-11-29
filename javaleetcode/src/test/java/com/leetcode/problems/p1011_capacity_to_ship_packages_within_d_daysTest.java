package com.leetcode.problems;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class p1011_capacity_to_ship_packages_within_d_daysTest {

    @FunctionalInterface
    interface ShipCapacitySolver {
        int shipWithinDays(int[] weights, int days);
    }

    private final p1011_capacity_to_ship_packages_within_d_days solution =
            new p1011_capacity_to_ship_packages_within_d_days();

    private void assertAllScenarios(ShipCapacitySolver solver) {
        // 1. LeetCode official examples
        assertEquals(15, solver.shipWithinDays(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5));
        assertEquals(6, solver.shipWithinDays(new int[]{3, 2, 2, 4, 1, 4}, 3));
        assertEquals(3, solver.shipWithinDays(new int[]{1, 2, 3, 1, 1}, 4));

        // 2. Single-element & extreme days boundaries (days == 1, days == weights.length)
        assertEquals(1, solver.shipWithinDays(new int[]{1}, 1));
        assertEquals(500, solver.shipWithinDays(new int[]{500}, 1));
        assertEquals(15, solver.shipWithinDays(new int[]{1, 2, 3, 4, 5}, 1));
        assertEquals(5, solver.shipWithinDays(new int[]{1, 2, 3, 4, 5}, 5));

        // 3. Wasted empty space & optimal answer using strictly fewer than `days` days
        // ceilAvg = 15, maxWeight = 10, but capacity 15 needs 3 days -> answer is 20
        assertEquals(20, solver.shipWithinDays(new int[]{10, 10, 10}, 2));
        // Optimal capacity 10 ships [1, 1] and [10] in only 2 days (< days = 3)
        assertEquals(10, solver.shipWithinDays(new int[]{1, 1, 10}, 3));
        assertEquals(10, solver.shipWithinDays(new int[]{10, 1, 1}, 3));
        // Order matters (packages cannot be reordered)
        assertEquals(11, solver.shipWithinDays(new int[]{1, 10, 1}, 2));

        // 4. Strictly increasing, strictly decreasing, alternating, and all-equal sequences
        assertEquals(9, solver.shipWithinDays(new int[]{1, 2, 3, 4, 5, 6}, 3));
        assertEquals(9, solver.shipWithinDays(new int[]{6, 5, 4, 3, 2, 1}, 3));
        assertEquals(32, solver.shipWithinDays(new int[]{1, 2, 4, 8, 16, 32}, 2));
        assertEquals(10, solver.shipWithinDays(new int[]{5, 5, 5, 1, 1, 1}, 2));
        assertEquals(11, solver.shipWithinDays(new int[]{5, 1, 5, 1, 5, 1}, 2));
        assertEquals(14, solver.shipWithinDays(new int[]{7, 7, 7, 7, 7}, 3));
        assertEquals(14, solver.shipWithinDays(new int[]{7, 7, 7, 7, 7, 7}, 3));

        // 5. Heavy outlier packages & tight bound edge cases
        assertEquals(500, solver.shipWithinDays(new int[]{1, 1, 1, 1, 500}, 2));
        assertEquals(502, solver.shipWithinDays(new int[]{500, 1, 1, 1, 500}, 2));
        assertEquals(502, solver.shipWithinDays(new int[]{2, 500, 500, 2}, 3));
        assertEquals(19, solver.shipWithinDays(new int[]{9, 10, 9}, 2));
    }

    private void assertMaxConstraintStressTest(ShipCapacitySolver solver) {
        // LeetCode max constraints: N = 50,000, weights[i] = 500 (total = 25,000,000)
        int n = 50_000;
        int[] maxWeights = new int[n];
        for (int i = 0; i < n; i++) {
            maxWeights[i] = 500;
        }

        // days == 1 -> must carry all 25,000,000 in one ship
        assertEquals(25_000_000, solver.shipWithinDays(maxWeights, 1));
        // Tiny days (D << N, ideal case for Approach 3 Prefix Sum + Binary Search Jump)
        assertEquals(5_000_000, solver.shipWithinDays(maxWeights, 5));
        // Large days (D = N / 2, ideal case for Approach 2 linear scan)
        assertEquals(1_000, solver.shipWithinDays(maxWeights, 25_000));
        // Non-dividing large days (must fit 2 packages on some days -> 1000)
        assertEquals(1_000, solver.shipWithinDays(maxWeights, 33_333));
        // days == N -> one package per day
        assertEquals(500, solver.shipWithinDays(maxWeights, n));
    }

    // ==================== Tests for shipWithinDays (Approach 1: Basic Binary Search) ====================

    @Test
    void testShipWithinDaysAllScenarios() {
        assertAllScenarios(solution::shipWithinDays);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testShipWithinDaysMaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::shipWithinDays);
    }

    // ==================== Tests for shipWithinDays2 (Approach 2: Tighter Bounds + Early Exit) ====================

    @Test
    void testShipWithinDays2AllScenarios() {
        assertAllScenarios(solution::shipWithinDays2);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testShipWithinDays2MaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::shipWithinDays2);
    }

    // ==================== Tests for shipWithinDays3 (Approach 3: Prefix Sum + Binary Search Jump) ====================

    @Test
    void testShipWithinDays3AllScenarios() {
        assertAllScenarios(solution::shipWithinDays3);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testShipWithinDays3MaxConstraintStressTest() {
        assertMaxConstraintStressTest(solution::shipWithinDays3);
    }

    // ==================== Cross-Implementation Consistency Check ====================

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testAllImplementationsAgreeOnRandomizedInputs() {
        Random random = new Random(42);
        for (int trial = 0; trial < 200; trial++) {
            int n = random.nextInt(200) + 1;
            int[] weights = new int[n];
            for (int i = 0; i < n; i++) {
                weights[i] = random.nextInt(500) + 1;
            }
            int days = random.nextInt(n) + 1;

            int expected = solution.shipWithinDays(weights, days);
            assertEquals(expected, solution.shipWithinDays2(weights, days),
                    "Mismatch between shipWithinDays and shipWithinDays2 on trial " + trial);
            assertEquals(expected, solution.shipWithinDays3(weights, days),
                    "Mismatch between shipWithinDays and shipWithinDays3 on trial " + trial);
        }
    }
}
