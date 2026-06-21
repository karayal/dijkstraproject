package model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Graph {
    public City[] cities;
    public int cityCount;

    // sparse jagged adjacency: each row only as wide as that node's degree
    private int[][] neighbors;
    private int[] degree;

    public Graph(String filePath) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        String[] firstLine = br.readLine().trim().split("\\s+");
        cityCount = Integer.parseInt(firstLine[0]);
        int edgeCount = Integer.parseInt(firstLine[1]);

        cities = new City[cityCount];
        // temp storage for edges before we know each node's degree
        int[] edgeU = new int[edgeCount];
        int[] edgeV = new int[edgeCount];
        degree = new int[cityCount];

        for (int i = 0; i < cityCount; i++) {
            String[] parts = br.readLine().trim().split("\\s+");
            cities[i] = new City(parts[0], Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
        }

        int validEdges = 0;
        for (int i = 0; i < edgeCount; i++) {
            String line = br.readLine();
            if (line == null || line.trim().isEmpty()) continue;
            String[] parts = line.trim().split("\\s+");
            int u = indexOf(parts[0]);
            int v = indexOf(parts[1]);
            if (u < 0) throw new IOException("Unknown city in edge: " + parts[0]);
            if (v < 0) throw new IOException("Unknown city in edge: " + parts[1]);
            if (u == v) continue; // skip self-loops
            edgeU[validEdges] = u;
            edgeV[validEdges] = v;
            validEdges++;
            degree[u]++;
            degree[v]++;
        }
        br.close();

        // allocate jagged array sized exactly to each node's degree
        neighbors = new int[cityCount][];
        int[] fill = new int[cityCount];
        for (int i = 0; i < cityCount; i++) neighbors[i] = new int[degree[i]];

        for (int i = 0; i < validEdges; i++) {
            int u = edgeU[i], v = edgeV[i];
            neighbors[u][fill[u]++] = v;
            neighbors[v][fill[v]++] = u;
        }
    }

    public int indexOf(String name) {
        for (int i = 0; i < cityCount; i++)
            if (cities[i].name.equals(name)) return i;
        return -1;
    }

    public int[] getNeighbors(int i) { return neighbors[i]; }

    public double edgeWeight(int u, int v) {
        return cities[u].distanceTo(cities[v]);
    }
}
