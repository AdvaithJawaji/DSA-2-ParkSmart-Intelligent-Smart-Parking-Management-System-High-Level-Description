// CO6 – Greedy Algorithms & Dynamic Programming
// ParkSmart – Reservation Scheduling & Revenue Optimization
// Student: J. ADVAITH | Roll: 2520030524 | Section: 3 | CSE

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

public class CO6_ParkSmart_GreedyDP {

    // ─────────────────────────────────────────
    // PART 1: Activity Selection (Greedy)
    //         Max non-overlapping reservations
    // ─────────────────────────────────────────

    static class Reservation {
        String id;
        int start, end;
        Reservation(String id, int start, int end) {
            this.id = id; this.start = start; this.end = end;
        }
    }

    static void activitySelection() {
        Reservation[] res = {
            new Reservation("R1", 8,  10),
            new Reservation("R2", 9,  12),
            new Reservation("R3", 10, 13),
            new Reservation("R4", 11, 15),
            new Reservation("R5", 13, 16)
        };

        // Sort by finish time (greedy criterion)
        Arrays.sort(res, Comparator.comparingInt(r -> r.end));

        System.out.println("Reservations (sorted by end time):");
        for (Reservation r : res)
            System.out.println("  " + r.id + ": [" + r.start + " - " + r.end + "]");

        List<String> selected = new ArrayList<>();
        int lastEnd = Integer.MIN_VALUE;
        for (Reservation r : res) {
            if (r.start >= lastEnd) {
                selected.add(r.id);
                lastEnd = r.end;
            }
        }
        System.out.println("Selected Non-Overlapping Reservations: " + selected);
        System.out.println("Maximum reservations scheduled: " + selected.size());
    }

    // ─────────────────────────────────────────
    // PART 2: Fractional Knapsack (Greedy)
    //         Maximize revenue by slot capacity
    // ─────────────────────────────────────────

    static class SlotType {
        String name;
        double value;  // revenue per unit
        int capacity;
        SlotType(String name, double value, int capacity) {
            this.name = name; this.value = value; this.capacity = capacity;
        }
    }

    static void fractionalKnapsack() {
        SlotType[] slots = {
            new SlotType("SlotType-A", 8.0, 50),
            new SlotType("SlotType-B", 6.0, 40),
            new SlotType("SlotType-C", 4.0, 30)
        };
        int totalCapacity = 100;

        // Sort by value/weight (here weight = 1 per unit, so just sort by value)
        Arrays.sort(slots, (a, b) -> Double.compare(b.value, a.value));

        System.out.println("Slot Types (sorted by revenue/unit):");
        for (SlotType s : slots)
            System.out.println("  " + s.name + " | Value: Rs." + s.value + "/unit | Capacity: " + s.capacity);

        double totalRevenue = 0;
        int remaining = totalCapacity;
        for (SlotType s : slots) {
            if (remaining == 0) break;
            int take = Math.min(s.capacity, remaining);
            double fraction = (double) take / s.capacity;
            double rev = fraction * s.value * s.capacity;
            totalRevenue += rev;
            remaining -= take;
            System.out.println("  Took " + take + " units of " + s.name
                    + (take == s.capacity ? " (FULL)" : " (PARTIAL: " + String.format("%.0f", fraction * 100) + "%)")
                    + " | Revenue: Rs." + String.format("%.2f", rev));
        }
        System.out.printf("Maximum Revenue (Fractional Knapsack): Rs.%.2f%n", totalRevenue);
    }

    // ─────────────────────────────────────────
    // PART 3: 0/1 Knapsack (Dynamic Programming)
    //         Budget = Rs.500, select best projects
    // ─────────────────────────────────────────

    static void knapsack01() {
        String[] projects = {"Project-A", "Project-B", "Project-C", "Project-D"};
        int[] profit = {200, 100, 150, 300};
        int[] cost   = {200, 150, 150, 350};
        int budget = 500;
        int n = projects.length;

        int[][] dp = new int[n + 1][budget + 1];
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= budget; w++) {
                dp[i][w] = dp[i-1][w];
                if (cost[i-1] <= w)
                    dp[i][w] = Math.max(dp[i][w], dp[i-1][w - cost[i-1]] + profit[i-1]);
            }
        }

        // Trace back selected items
        List<String> chosen = new ArrayList<>();
        int w = budget;
        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i-1][w]) {
                chosen.add(projects[i-1]);
                w -= cost[i-1];
            }
        }

        System.out.println("Projects: " + Arrays.toString(projects));
        System.out.println("Profits:  " + Arrays.toString(profit));
        System.out.println("Costs:    " + Arrays.toString(cost));
        System.out.println("Budget:   Rs." + budget);
        System.out.println("Optimal Selection: " + chosen);
        System.out.println("Maximum Profit within Budget: Rs." + dp[n][budget]);
    }

    // ─────────────────────────────────────────
    // PART 4: LIS – Demand Trend Analysis (DP)
    // ─────────────────────────────────────────

    static void longestIncreasingSubsequence() {
        int[] demand = {45, 62, 38, 70, 55, 80, 72, 95};
        int n = demand.length;
        int[] dp = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dp, 1);
        Arrays.fill(parent, -1);

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (demand[j] < demand[i] && dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1;
                    parent[i] = j;
                }
            }
        }

        // Find max LIS length and ending index
        int maxLen = 0, endIdx = 0;
        for (int i = 0; i < n; i++) {
            if (dp[i] > maxLen) { maxLen = dp[i]; endIdx = i; }
        }

        // Trace back the LIS
        List<Integer> lis = new ArrayList<>();
        for (int i = endIdx; i >= 0; i = parent[i]) {
            lis.add(0, demand[i]);
            if (parent[i] == -1) break;
        }

        System.out.println("Demand Data: " + Arrays.toString(demand));
        System.out.println("LIS (Increasing Demand Trend): " + lis);
        System.out.println("LIS Length: " + maxLen);
        System.out.println("Peak Hours Forecast: Demand rises from " + lis.get(0) + " to " + lis.get(lis.size() - 1) + " vehicles");
    }

    // ─────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  ParkSmart – CO6: Greedy & DP Algorithms     ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        System.out.println("=== PART 1: Activity Selection (Greedy) ===");
        activitySelection();

        System.out.println("\n=== PART 2: Fractional Knapsack (Greedy) ===");
        fractionalKnapsack();

        System.out.println("\n=== PART 3: 0/1 Knapsack (Dynamic Programming) ===");
        knapsack01();

        System.out.println("\n=== PART 4: Longest Increasing Subsequence (DP) ===");
        longestIncreasingSubsequence();

        System.out.println("\n=== Time Complexity Summary ===");
        System.out.println("Activity Selection (Greedy): O(n log n)");
        System.out.println("Fractional Knapsack (Greedy): O(n log n)");
        System.out.println("0/1 Knapsack (DP): O(n * W) where W = budget");
        System.out.println("LIS (DP): O(n^2)");
        System.out.println("\n[ParkSmart CO6 – Complete]");
    }
}
