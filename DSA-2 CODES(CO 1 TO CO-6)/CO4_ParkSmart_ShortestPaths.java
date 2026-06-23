// CO4 – Shortest Path Optimization
// ParkSmart – Optimal Parking Route using Dijkstra, Bellman-Ford, Floyd-Warshall & Topological Sort
// Student: J. ADVAITH | Roll: 2520030524 | Section: 3 | CSE

import java.util.*;

public class CO4_ParkSmart_ShortestPaths {

    // Node labels: Entry(0), Zone-A(1), Zone-B(2), Zone-C(3), Zone-D(4), Exit(5)
    static final String[] ZONES = {"Entry", "Zone-A", "Zone-B", "Zone-C", "Zone-D", "Exit"};
    static final int V = 6;
    static final int INF = Integer.MAX_VALUE / 2;

    // Weighted directed graph (adjacency list)
    static List<int[]>[] graph; // graph[u] = {v, weight}

    @SuppressWarnings("unchecked")
    static void buildGraph() {
        graph = new ArrayList[V];
        for (int i = 0; i < V; i++) graph[i] = new ArrayList<>();
        // 9 directed weighted edges
        addEdge(0, 1, 2);  // Entry -> Zone-A  : 2
        addEdge(0, 2, 6);  // Entry -> Zone-B  : 6
        addEdge(1, 2, 3);  // Zone-A -> Zone-B : 3
        addEdge(1, 3, 7);  // Zone-A -> Zone-C : 7
        addEdge(2, 3, 1);  // Zone-B -> Zone-C : 1
        addEdge(2, 4, 5);  // Zone-B -> Zone-D : 5
        addEdge(3, 4, 2);  // Zone-C -> Zone-D : 2
        addEdge(3, 5, 4);  // Zone-C -> Exit   : 4
        addEdge(4, 5, 3);  // Zone-D -> Exit   : 3
    }

    static void addEdge(int u, int v, int w) {
        graph[u].add(new int[]{v, w});
    }

    // ─────────────────────────────────────────
    // PART 1: Dijkstra's Algorithm
    // ─────────────────────────────────────────

    static void dijkstra(int src) {
        int[] dist = new int[V];
        int[] prev = new int[V];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[src] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{src, 0});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0], d = curr[1];
            if (d > dist[u]) continue;
            for (int[] edge : graph[u]) {
                int v = edge[0], w = edge[1];
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    pq.offer(new int[]{v, dist[v]});
                }
            }
        }

        System.out.println("Dijkstra's Shortest Distances from " + ZONES[src] + ":");
        for (int i = 0; i < V; i++)
            System.out.println("  " + ZONES[src] + " -> " + ZONES[i] + " : " + dist[i] + " units");

        // Print path to Zone-B (nearest available slot)
        System.out.print("Shortest Path to Zone-B (nearest slot): ");
        printPath(prev, 2);
        System.out.println("  Distance = " + dist[2] + " units");
    }

    static void printPath(int[] prev, int dest) {
        if (prev[dest] == -1) { System.out.print(ZONES[dest]); return; }
        printPath(prev, prev[dest]);
        System.out.print(" -> " + ZONES[dest]);
    }

    // ─────────────────────────────────────────
    // PART 2: Bellman-Ford Algorithm
    // ─────────────────────────────────────────

    static void bellmanFord(int src) {
        int[] dist = new int[V];
        Arrays.fill(dist, INF);
        dist[src] = 0;

        // Collect all edges
        List<int[]> edges = new ArrayList<>();
        for (int u = 0; u < V; u++)
            for (int[] e : graph[u]) edges.add(new int[]{u, e[0], e[1]});

        System.out.println("Bellman-Ford Relaxations from " + ZONES[src] + ":");
        for (int iter = 1; iter <= V - 1; iter++) {
            boolean updated = false;
            for (int[] e : edges) {
                int u = e[0], v = e[1], w = e[2];
                if (dist[u] != INF && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    updated = true;
                }
            }
            System.out.println("  Iteration " + iter + " complete.");
            if (!updated) break;
        }

        // Check for negative weight cycles
        boolean negCycle = false;
        for (int[] e : edges) {
            if (dist[e[0]] != INF && dist[e[0]] + e[2] < dist[e[1]]) {
                negCycle = true; break;
            }
        }
        System.out.println("Negative Weight Cycle Detected: " + negCycle);
        System.out.println("Entry -> Zone-C distance: " + dist[3] + " units");
    }

    // ─────────────────────────────────────────
    // PART 3: Floyd-Warshall Algorithm
    // ─────────────────────────────────────────

    static void floydWarshall() {
        int[][] dist = new int[V][V];
        for (int[] row : dist) Arrays.fill(row, INF);
        for (int i = 0; i < V; i++) dist[i][i] = 0;
        for (int u = 0; u < V; u++)
            for (int[] e : graph[u]) dist[u][e[0]] = Math.min(dist[u][e[0]], e[1]);

        for (int k = 0; k < V; k++)
            for (int i = 0; i < V; i++)
                for (int j = 0; j < V; j++)
                    if (dist[i][k] != INF && dist[k][j] != INF)
                        dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);

        System.out.println("Floyd-Warshall All-Pairs Shortest Path Matrix:");
        System.out.printf("  %8s", "");
        for (String z : ZONES) System.out.printf("%8s", z);
        System.out.println();
        for (int i = 0; i < V; i++) {
            System.out.printf("  %8s", ZONES[i]);
            for (int j = 0; j < V; j++) {
                if (dist[i][j] == INF) System.out.printf("%8s", "INF");
                else System.out.printf("%8d", dist[i][j]);
            }
            System.out.println();
        }
        System.out.println("Entry -> Exit optimal route: " + dist[0][5] + " units");
    }

    // ─────────────────────────────────────────
    // PART 4: Topological Sort (Kahn's BFS)
    // ─────────────────────────────────────────

    // Tasks: Inspection(0), Cleaning(1), Painting(2), Signage(3)
    static final String[] TASKS = {"Inspection", "Cleaning", "Painting", "Signage"};

    static void topologicalSort() {
        int taskCount = 4;
        List<Integer>[] dag = new ArrayList[taskCount];
        for (int i = 0; i < taskCount; i++) dag[i] = new ArrayList<>();
        // Dependencies: Inspection->Cleaning, Cleaning->Painting, Painting->Signage
        dag[0].add(1);
        dag[1].add(2);
        dag[2].add(3);

        int[] inDegree = new int[taskCount];
        for (int u = 0; u < taskCount; u++)
            for (int v : dag[u]) inDegree[v]++;

        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < taskCount; i++) if (inDegree[i] == 0) queue.add(i);

        System.out.print("Topological Sort (Maintenance Order): ");
        List<String> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(TASKS[u]);
            for (int v : dag[u]) if (--inDegree[v] == 0) queue.add(v);
        }
        System.out.println(String.join(" -> ", order));
    }

    // ─────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  ParkSmart – CO4: Shortest Path Algorithms   ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        buildGraph();

        System.out.println("=== Parking Network: 6 nodes, 9 directed edges ===\n");

        System.out.println("=== PART 1: Dijkstra's Algorithm ===");
        dijkstra(0);

        System.out.println("\n=== PART 2: Bellman-Ford Algorithm ===");
        bellmanFord(0);

        System.out.println("\n=== PART 3: Floyd-Warshall Algorithm ===");
        floydWarshall();

        System.out.println("\n=== PART 4: Topological Sort – Maintenance Tasks ===");
        topologicalSort();

        System.out.println("\n=== Time Complexity Summary ===");
        System.out.println("Dijkstra's:        O((V + E) log V)");
        System.out.println("Bellman-Ford:      O(V * E)");
        System.out.println("Floyd-Warshall:    O(V^3)");
        System.out.println("Topological Sort:  O(V + E)");
        System.out.println("\n[ParkSmart CO4 – Complete]");
    }
}
