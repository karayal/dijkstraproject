package ui;

import algorithm.Dijkstra;
import javafx.scene.layout.BorderPane;
import model.Graph;

public class MainView extends BorderPane {
    private final Graph graph;
    private final Dijkstra dijkstra;
    private final MapView mapView;
    private final ControlPanel panel;

    private int srcIdx = -1, dstIdx = -1;
    private boolean pickingSrc = true;

    public MainView(Graph graph) {
        this.graph = graph;
        this.dijkstra = new Dijkstra(graph);

        mapView = new MapView(680, 680, graph);
        panel = new ControlPanel(graph);

        setCenter(mapView);
        setRight(panel);

        wireEvents();
        mapView.draw();
    }

    private void wireEvents() {
        // map click: alternate src/dst, skip setting dropdown for intersection nodes
        mapView.setOnCityClickCallback(idx -> {
            if (pickingSrc) {
                srcIdx = idx;
                panel.selectSource(idx);
            } else {
                dstIdx = idx;
                panel.selectTarget(idx);
            }
            pickingSrc = !pickingSrc;
            mapView.setSelected(srcIdx, dstIdx);
            mapView.redrawTopLayers();
        });

        // dropdowns use graph indices directly — no string lookups
        panel.srcBox.setOnAction(e -> {
            srcIdx = panel.getSourceIndex();
            mapView.setSelected(srcIdx, dstIdx);
            mapView.redrawTopLayers();
        });
        panel.dstBox.setOnAction(e -> {
            dstIdx = panel.getTargetIndex();
            mapView.setSelected(srcIdx, dstIdx);
            mapView.redrawTopLayers();
        });

        panel.runBtn.setOnAction(e -> runDijkstra());
    }

    private void runDijkstra() {
        if (srcIdx < 0 || dstIdx < 0) {
            panel.pathArea.setText("Pick source and target first.");
            return;
        }
        int[] path = dijkstra.findPath(srcIdx, dstIdx);
        if (path.length == 0) {
            panel.pathArea.setText("No path found.");
            panel.distLabel.setText("Distance: —");
            mapView.setPath(new int[0]);
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < path.length; i++) {
                if (i > 0) sb.append(" → ");
                sb.append(graph.cities[path[i]].displayName());
            }
            panel.pathArea.setText(sb.toString());
            panel.distLabel.setText(String.format("Distance: %.2f km", dijkstra.getDistance(dstIdx)));
            mapView.setPath(path);
        }
        mapView.redrawTopLayers();
    }
}
