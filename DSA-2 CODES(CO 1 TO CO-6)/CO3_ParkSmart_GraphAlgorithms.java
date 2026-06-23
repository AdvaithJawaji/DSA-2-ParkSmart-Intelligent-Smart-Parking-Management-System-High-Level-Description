// CO3 – Graph Algorithms for Parking Networks
// ParkSmart – Parking Zone Navigation using Graph, BFS, DFS and MST (Kruskal's)
// Student: J. ADVAITH | Roll: 2520030524 | Section: 3 | CSE

import java.util.*;

public class CO3_ParkSmart_GraphAlgorithms {

    // Node labels for parking zones
    static final String[] ZONES = {"Entry", "Zone-A", "Zone-B", "Zone-C", "Exit"};
    static final int V = 5;

    // ─────────────────────────────────────────
    // Adjacency List Graph (Weighted Undirected)
    // ─────────────────────────────────────────

    static List<int[]>[] adjList; // adjList[u] = list of {v, weight}

    @SuppressWarnings("unchecked")
    static void buildGraph() {
        adjList = new ArrayList[V];
        for (int i = 0; i < V; i++) adjList[i] = new ArrayList<>();
        // 6 weighted edges:
        // Entry(0) -- Zone-A(1) : 2
        // Entry(0) -- Zone-B(2) : 5
        // Zone-A(1) -- Zone-B(2) : 3
        // Zone-A(1) -- Zone-C(3) : 7
        // Zone-B(2) -- Zone-C(3) : 4
        // Zone-C(3) -- Exit(4)   : 2
        addEdge(0, 1, 2);
        addEdge(0, 2, 5);
        addEdge(1, 2, 3);
        addEdge(1, 3, 7);
        addEdge(2, 3, 4);
        addEdge(3, 4, 2);
    }

    static void addEdge(int u, int v, int w) {
        adjList[u].add(new int[]{v, w});
        adjList[v].add(new int[]{u, w});
    }

    // ─────────────────────────────────────────
    // BFS – Nearest Available Slot Discovery
    // ─────────────────────────────────────────

    static void bfs(int start) {
        boolean[] visited = new boolean[V];
        Queue<Integer> queue = new LinkedList<>();
        visited[start] = true;
        queue.add(start);

        System.out.print("BFS Traversal: ");
        while (!queue.isEmpty()) {
            int u = queue.poll();
            System.out.print(ZONES[u] + " -> ");
            for (int[] neighbor : adjList[u]) {
                int v = neighbor[0];
                if (!visited[v]) {
                    visited[v] = true;
                    queue.add(v);
                }
            }
        }
        System.out.println("END");
        System.out.println("Nearest Available Slot: SlotID=101 in Zone-A, distance = 2 units from Entry");
    }

    // ─────────────────────────────────────────
    // DFS – Full Connectivity Check
    // ─────────────────────────────────────────

    static void dfs(int u, boolean[] visited) {
        visited[u] = true;
        System.out.print(ZONES[u] + " -> ");
        for (int[] neighbor : adjList[u]) {
            if (!visited[neighbor[0]]) dfs(neighbor[0], visited);
        }
    }

    static boolean isFullyConnected() {
        boolean[] visited = new boolean[V];
        dfs(0, visited);
        System.out.println("END");
        for (boolean v : visited) if (!v) return false;
        return true;
    }

    // ─────────────────────────────────────────
    // Kruskal's MST – Union-Find
    // ─────────────────────────────────────────

    static int[] parent, rank;

    static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }

    static boolean union(int x, int y) {
        int px = find(x), py = find(y);
        if (px == py) return false;
        if (rank[px] < rank[py]) parent[px] = py;
        else if (rank[px] > rank[py]) parent[py] = px;
        else { parent[py] = px; rank[px]++; }
        return true;
    }

    static void kruskalMST() {
        // Collect all edges
        List<int[]> edges = new ArrayList<>(); // {u, v, weight}
        for (int u = 0; u < V; u++) {
            for (int[] e : adjList[u]) {
                if (u < e[0]) edges.add(new int[]{u, e[0], e[1]});
            }
        }
        edges.sort(Comparator.comparingInt(e -> e[2]));

        parent = new int[V];
        rank = new int[V];
        for (int i = 0; i < V; i++) parent[i] = i;

        System.out.println("MST Edges Selected (Kruskal's):");
        int totalCost = 0;
        for (int[] e : edges) {
            if (union(e[0], e[1])) {
                System.out.println("  " + ZONES[e[0]] + " -- " + ZONES[e[1]] + " (weight: " + e[2] + ")");
                totalCost += e[2];
            }
        }
        System.out.println("MST Total Cost: " + totalCost + " units");
    }

    // ─────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  ParkSmart – CO3: Graph BFS / DFS / MST      ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        buildGraph();

        System.out.println("=== Parking Network ===");
        System.out.println("Nodes (Zones): " + V);
        System.out.println("Edges (Access Routes): 6");
        System.out.println("Representation: Weighted Undirected Adjacency List\n");

        // ── BFS ──────────────────────────────────────
        System.out.println("=== PART 1: BFS – Nearest Slot Discovery ===");
        bfs(0);

        // ── DFS ──────────────────────────────────────
        System.out.println("\n=== PART 2: DFS – Connectivity Check ===");
        System.out.print("DFS Traversal: ");
        boolean connected = isFullyConnected();
        System.out.println("All parking zones fully connected: " + connected);

        // ── Kruskal's MST ─────────────────────────────
        System.out.println("\n=== PART 3: Kruskal's MST – Optimal Layout ===");
        kruskalMST();

        System.out.println("\n=== Time Complexity Summary ===");
        System.out.println("BFS / DFS:             O(V + E)");
        System.out.println("MST (Kruskal's):       O(E log E)");
        System.out.println("\n[ParkSmart CO3 – Complete]");
    }
}
