package algorithm;

import model.Graph;

public class Dijkstra {
    private Graph graph;
    private double[] dist;
    private int[] prev;
    private int[] visitedGen; // visited if visitedGen[i] == currentGen
    private int currentGen = 0;
    private int[] touched; // only reset nodes that were modified
    private int touchedCount;

    public Dijkstra(Graph graph) {
        this.graph = graph;
        int n = graph.cityCount;
        dist = new double[n];
        prev = new int[n];
        visitedGen = new int[n];
        touched = new int[n];
        for (int i = 0; i < n; i++) dist[i] = Double.MAX_VALUE;
    }

    // returns path as array of city indices, or empty if no path
    public int[] findPath(int src, int dst) {
        reset();

        dist[src] = 0;
        prev[src] = -1;
        MinHeap pq = new MinHeap(graph.cityCount * 2);
        pq.insert(0, src);
        markTouched(src);

        while (!pq.isEmpty()) {
            int u = pq.extractMin();
            if (u == dst) break; // early termination
            if (visitedGen[u] == currentGen) continue;
            visitedGen[u] = currentGen;

            for (int v : graph.getNeighbors(u)) {
                double w = graph.edgeWeight(u, v);
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    markTouched(v);
                    pq.insert(dist[v], v);
                }
            }
        }

        return buildPath(src, dst);
    }

    public double getDistance(int dst) {
        return dist[dst];
    }

    // bump generation so all visitedGen entries are stale; reset only dist/prev
    private void reset() {
        currentGen++;
        for (int i = 0; i < touchedCount; i++) {
            int idx = touched[i];
            dist[idx] = Double.MAX_VALUE;
            prev[idx] = 0;
        }
        touchedCount = 0;
    }

    private void markTouched(int i) {
        touched[touchedCount++] = i;
    }

    private int[] buildPath(int src, int dst) {
        if (dist[dst] == Double.MAX_VALUE) return new int[0];
        // count path length
        int len = 0;
        int cur = dst;
        while (cur != -1) { len++; cur = prev[cur]; }

        int[] path = new int[len];
        cur = dst;
        for (int i = len - 1; i >= 0; i--) {
            path[i] = cur;
            cur = prev[cur];
        }
        return path;
    }
}
