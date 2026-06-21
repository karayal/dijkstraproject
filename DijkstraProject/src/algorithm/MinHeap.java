package algorithm;

// dynamic min-heap — doubles capacity when full
public class MinHeap {
    private double[] dist;
    private int[] node;
    private int size;

    public MinHeap(int initialCapacity) {
        dist = new double[initialCapacity];
        node = new int[initialCapacity];
        size = 0;
    }

    public void insert(double d, int n) {
        if (size == dist.length) grow();
        dist[size] = d;
        node[size] = n;
        bubbleUp(size++);
    }

    public int extractMin() {
        int minNode = node[0];
        size--;
        dist[0] = dist[size];
        node[0] = node[size];
        sinkDown(0);
        return minNode;
    }

    public double peekDist() { return dist[0]; }
    public boolean isEmpty() { return size == 0; }

    private void grow() {
        int newCap = dist.length * 2;
        double[] nd = new double[newCap];
        int[] nn = new int[newCap];
        System.arraycopy(dist, 0, nd, 0, size);
        System.arraycopy(node, 0, nn, 0, size);
        dist = nd;
        node = nn;
    }

    private void bubbleUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (dist[p] <= dist[i]) break;
            swap(i, p);
            i = p;
        }
    }

    private void sinkDown(int i) {
        while (true) {
            int left = 2 * i + 1, right = 2 * i + 2, smallest = i;
            if (left < size && dist[left] < dist[smallest]) smallest = left;
            if (right < size && dist[right] < dist[smallest]) smallest = right;
            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int a, int b) {
        double td = dist[a]; dist[a] = dist[b]; dist[b] = td;
        int tn = node[a]; node[a] = node[b]; node[b] = tn;
    }
}
