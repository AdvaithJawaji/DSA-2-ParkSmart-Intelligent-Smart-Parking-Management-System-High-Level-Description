// CO2 – Multiway Trees & Range Query Structures
// ParkSmart – Transaction Database using B-Tree, B+ Tree, Segment Tree & Fenwick Tree
// Student: J. ADVAITH | Roll: 2520030524 | Section: 3 | CSE

import java.util.*;

public class CO2_ParkSmart_MultiWayTrees {

    // ─────────────────────────────────────────
    // PART 1: B-Tree (Order 3)
    // ─────────────────────────────────────────

    static class BTreeNode {
        int[] keys;
        int t;           // minimum degree
        BTreeNode[] children;
        int n;           // current number of keys
        boolean leaf;

        BTreeNode(int t, boolean leaf) {
            this.t = t;
            this.leaf = leaf;
            keys = new int[2 * t - 1];
            children = new BTreeNode[2 * t];
            n = 0;
        }
    }

    static class BTree {
        BTreeNode root;
        int t; // order/minimum degree

        BTree(int t) {
            this.t = t;
            root = new BTreeNode(t, true);
        }

        void insert(int key) {
            BTreeNode r = root;
            if (r.n == 2 * t - 1) {
                // Root is full — split it
                BTreeNode s = new BTreeNode(t, false);
                root = s;
                s.children[0] = r;
                splitChild(s, 0, r);
                System.out.println("  [Node Split] Promoted median key while inserting " + key);
                insertNonFull(s, key);
            } else {
                insertNonFull(r, key);
            }
        }

        void insertNonFull(BTreeNode x, int k) {
            int i = x.n - 1;
            if (x.leaf) {
                while (i >= 0 && keys(x)[i] > k) {
                    x.keys[i + 1] = x.keys[i];
                    i--;
                }
                x.keys[i + 1] = k;
                x.n++;
            } else {
                while (i >= 0 && keys(x)[i] > k) i--;
                i++;
                if (x.children[i].n == 2 * t - 1) {
                    splitChild(x, i, x.children[i]);
                    if (k > x.keys[i]) i++;
                }
                insertNonFull(x.children[i], k);
            }
        }

        int[] keys(BTreeNode x) { return x.keys; }

        void splitChild(BTreeNode x, int i, BTreeNode y) {
            BTreeNode z = new BTreeNode(t, y.leaf);
            z.n = t - 1;
            for (int j = 0; j < t - 1; j++) z.keys[j] = y.keys[j + t];
            if (!y.leaf)
                for (int j = 0; j < t; j++) z.children[j] = y.children[j + t];
            y.n = t - 1;
            for (int j = x.n; j >= i + 1; j--) x.children[j + 1] = x.children[j];
            x.children[i + 1] = z;
            for (int j = x.n - 1; j >= i; j--) x.keys[j + 1] = x.keys[j];
            x.keys[i] = y.keys[t - 1];
            x.n++;
        }

        int height(BTreeNode node) {
            if (node.leaf) return 1;
            return 1 + height(node.children[0]);
        }

        void traverse(BTreeNode x) {
            int i;
            for (i = 0; i < x.n; i++) {
                if (!x.leaf) traverse(x.children[i]);
                System.out.print("TxnID:" + x.keys[i] + " ");
            }
            if (!x.leaf) traverse(x.children[i]);
        }
    }

    // ─────────────────────────────────────────
    // PART 2: B+ Tree (simplified leaf-linked)
    // ─────────────────────────────────────────

    static class BPlusTree {
        // Simplified B+ Tree using sorted list + leaf simulation
        List<int[]> records = new ArrayList<>(); // {txnID, fee}

        void insert(int txnID, int fee) {
            records.add(new int[]{txnID, fee});
            records.sort(Comparator.comparingInt(a -> a[1]));
        }

        List<int[]> rangeQuery(int minFee, int maxFee) {
            List<int[]> result = new ArrayList<>();
            for (int[] r : records) {
                if (r[1] >= minFee && r[1] <= maxFee) result.add(r);
            }
            return result;
        }
    }

    // ─────────────────────────────────────────
    // PART 3: Segment Tree (Max Query)
    // ─────────────────────────────────────────

    static class SegmentTree {
        int[] tree;
        int n;

        SegmentTree(int[] data) {
            n = data.length;
            tree = new int[4 * n];
            build(data, 0, 0, n - 1);
        }

        void build(int[] data, int node, int start, int end) {
            if (start == end) {
                tree[node] = data[start];
            } else {
                int mid = (start + end) / 2;
                build(data, 2 * node + 1, start, mid);
                build(data, 2 * node + 2, mid + 1, end);
                tree[node] = Math.max(tree[2 * node + 1], tree[2 * node + 2]);
            }
        }

        int queryMax(int node, int start, int end, int l, int r) {
            if (r < start || end < l) return Integer.MIN_VALUE;
            if (l <= start && end <= r) return tree[node];
            int mid = (start + end) / 2;
            return Math.max(
                queryMax(2 * node + 1, start, mid, l, r),
                queryMax(2 * node + 2, mid + 1, end, l, r)
            );
        }

        int query(int l, int r) {
            return queryMax(0, 0, n - 1, l, r);
        }
    }

    // ─────────────────────────────────────────
    // PART 4: Fenwick Tree (BIT) – Prefix Sum
    // ─────────────────────────────────────────

    static class FenwickTree {
        int[] bit;
        int n;

        FenwickTree(int n) {
            this.n = n;
            bit = new int[n + 1];
        }

        void update(int i, int delta) {
            for (i++; i <= n; i += i & (-i))
                bit[i] += delta;
        }

        int prefixSum(int i) {
            int sum = 0;
            for (i++; i > 0; i -= i & (-i))
                sum += bit[i];
            return sum;
        }

        int rangeSum(int l, int r) {
            return prefixSum(r) - (l > 0 ? prefixSum(l - 1) : 0);
        }
    }

    // ─────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║   ParkSmart – CO2: Multiway & Range Trees    ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // ── B-Tree ────────────────────────────────────
        System.out.println("=== PART 1: B-Tree (Order 3) – Transaction Index ===");
        BTree btree = new BTree(2); // order 3 => t=2
        int[] txnIDs = {1021, 1500, 2010, 1800, 3050, 2200};
        System.out.println("Inserting 6 transaction records...");
        for (int id : txnIDs) {
            System.out.println("  Inserting TxnID: " + id);
            btree.insert(id);
        }
        System.out.print("B-Tree Traversal: ");
        btree.traverse(btree.root);
        System.out.println();
        System.out.println("B-Tree Height: " + btree.height(btree.root));

        // ── B+ Tree ───────────────────────────────────
        System.out.println("\n=== PART 2: B+ Tree – Range Query on Fees ===");
        BPlusTree bplus = new BPlusTree();
        bplus.insert(1021, 120);
        bplus.insert(1500, 45);
        bplus.insert(2010, 200);
        bplus.insert(1800, 80);
        bplus.insert(3050, 350);
        bplus.insert(2200, 60);
        System.out.println("Range Query: Fee between Rs.50 and Rs.200");
        List<int[]> result = bplus.rangeQuery(50, 200);
        System.out.println("Records found: " + result.size());
        for (int[] r : result)
            System.out.println("  TxnID: " + r[0] + " | Fee: Rs." + r[1]);

        // ── Segment Tree ──────────────────────────────
        System.out.println("\n=== PART 3: Segment Tree – Hourly Max Occupancy ===");
        // 14-hour data (index 0 = Hour 1 ... index 13 = Hour 14)
        int[] occupancy = {10, 15, 12, 20, 25, 18, 22, 28, 30, 27, 24, 19, 16, 14};
        System.out.println("Hourly occupancy data loaded (14 hours).");
        SegmentTree seg = new SegmentTree(occupancy);
        // Query hours 8–14 (0-indexed: 7–13)
        int maxOcc = seg.query(7, 13);
        System.out.println("Max Occupancy in Hours [8..14]: " + maxOcc + " vehicles");

        // ── Fenwick Tree ──────────────────────────────
        System.out.println("\n=== PART 4: Fenwick Tree – Cumulative Revenue ===");
        int[] hourlyRevenue = {900, 1200, 800, 1500, 1800, 1100, 1300, 1600, 2100, 1900, 1400, 1000, 950, 900};
        FenwickTree fenwick = new FenwickTree(14);
        for (int i = 0; i < hourlyRevenue.length; i++)
            fenwick.update(i, hourlyRevenue[i]);
        int totalRevenue = fenwick.rangeSum(0, 13);
        System.out.println("Prefix Sum Revenue [Hours 1..14]: Rs." + totalRevenue);
        // Point update: increase hour 5 revenue by 50
        fenwick.update(4, 50);
        System.out.println("Point Update Applied (Hour 5 +50).");
        System.out.println("Updated Prefix Sum: Rs." + fenwick.rangeSum(0, 13));

        System.out.println("\n=== Time Complexity Summary ===");
        System.out.println("B-Tree Insert/Search:       O(log n)");
        System.out.println("Segment Tree Query/Update:  O(log n)");
        System.out.println("Fenwick Tree PrefixSum/Upd: O(log n)");
        System.out.println("\n[ParkSmart CO2 – Complete]");
    }
}
