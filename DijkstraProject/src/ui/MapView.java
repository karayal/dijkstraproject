package ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import model.Graph;

public class MapView extends Canvas {
    private static final Color BG        = Color.web("#EFECE3");
    private static final Color LAND_CLR  = Color.web("#d6cfc0");
    private static final Color BORDER_CLR= Color.web("#7a9bbf");
    private static final Color EDGE_CLR  = Color.web("#4A70A9");
    private static final Color CITY_CLR  = Color.web("#4A70A9");
    private static final Color PATH_CLR  = Color.web("#e74c3c");
    private static final Color SEL_CLR   = Color.web("#e74c3c");
    private static final double CITY_R   = 7;

    private final Graph graph;
    private int[] path = new int[0];
    private int selectedSrc = -1, selectedDst = -1;

    private static final double MIN_LAT = 31.195;
    private static final double MAX_LAT = 31.600;
    private static final double MIN_LON = 34.195;
    private static final double MAX_LON = 34.580;

    private final double[] px, py;
    private final int[] drawnGen;
    private int drawGen = 0;

    private CityClickHandler clickHandler;

    private static final double[] BORDER_LAT = {
        // north tip
        31.5900, 31.5850,
        31.5700, 31.5500, 31.5300, 31.5100, 31.4900,
        31.4700, 31.4500, 31.4300, 31.4100, 31.3900,
        31.3700, 31.3500, 31.3300, 31.3100, 31.2900,
        31.2700,
        // south border (Egypt)
        31.2500, 31.2500,
        // west coast going north (Mediterranean)
        31.2700, 31.2900, 31.3100, 31.3300, 31.3600,
        31.3900, 31.4200, 31.4500, 31.4800, 31.5100,
        31.5300, 31.5500, 31.5700, 31.5850,
        31.5900
    };
    private static final double[] BORDER_LON = {
        // north tip
        34.5020, 34.5380,
        // east border (tight to Israel fence)
        34.5450, 34.5430, 34.5400, 34.5200, 34.5000,
        34.4800, 34.4600, 34.4300, 34.4100, 34.3900,
        34.3700, 34.3550, 34.3400, 34.3200, 34.2950,
        34.2650,
        // south
        34.2450, 34.2200,
        // west coast (Mediterranean shore)
        34.2100, 34.2050, 34.2050, 34.2100, 34.2150,
        34.2200, 34.2300, 34.2500, 34.2800, 34.3200,
        34.3600, 34.4000, 34.4400, 34.4750,
        34.5020
    };

    public MapView(double w, double h, Graph graph) {
        super(w, h);
        this.graph = graph;
        px = new double[graph.cityCount];
        py = new double[graph.cityCount];
        drawnGen = new int[graph.cityCount * graph.cityCount];
        precomputePixels();
        setOnMouseClicked(e -> handleClick(e.getX(), e.getY()));
    }

    public void precomputePixels() {
        double W = getWidth(), H = getHeight();
        for (int i = 0; i < graph.cityCount; i++) {
            px[i] = (graph.cities[i].lon - MIN_LON) / (MAX_LON - MIN_LON) * W;
            py[i] = (1.0 - (graph.cities[i].lat - MIN_LAT) / (MAX_LAT - MIN_LAT)) * H;
        }
    }

    private double[] proj(double lat, double lon) {
        double W = getWidth(), H = getHeight();
        return new double[]{
            (lon - MIN_LON) / (MAX_LON - MIN_LON) * W,
            (1.0 - (lat - MIN_LAT) / (MAX_LAT - MIN_LAT)) * H
        };
    }

    public void setPath(int[] path) { this.path = path; }
    public void setSelected(int src, int dst) { selectedSrc = src; selectedDst = dst; }
    public void setOnCityClickCallback(CityClickHandler h) { this.clickHandler = h; }

    public interface CityClickHandler { void handle(int cityIdx); }

    private void handleClick(double mx, double my) {
        int closest = -1; double minD = 18;
        for (int i = 0; i < graph.cityCount; i++) {
            double d = Math.hypot(px[i] - mx, py[i] - my);
            if (d < minD) { minD = d; closest = i; }
        }
        if (closest >= 0 && clickHandler != null) clickHandler.handle(closest);
    }

    public void draw() { render(getGraphicsContext2D()); }
    public void redrawTopLayers() { render(getGraphicsContext2D()); }

    private void render(GraphicsContext gc) {
        gc.setFill(BG);
        gc.fillRect(0, 0, getWidth(), getHeight());
        drawOutline(gc);
        drawEdges(gc);
        drawPath(gc);
        drawCities(gc);
    }

    private void drawOutline(GraphicsContext gc) {
        int n = BORDER_LAT.length;
        double[] bx = new double[n], by = new double[n];
        for (int i = 0; i < n; i++) {
            double[] p = proj(BORDER_LAT[i], BORDER_LON[i]);
            bx[i] = p[0]; by[i] = p[1];
        }
        gc.setFill(LAND_CLR);
        gc.fillPolygon(bx, by, n);
        gc.setStroke(BORDER_CLR);
        gc.setLineWidth(2.0);
        gc.strokePolygon(bx, by, n);
    }

    private void drawEdges(GraphicsContext gc) {
        gc.setStroke(EDGE_CLR);
        gc.setLineWidth(1.5);
        drawGen++;
        for (int u = 0; u < graph.cityCount; u++) {
            for (int v : graph.getNeighbors(u)) {
                int lo = Math.min(u,v), hi = Math.max(u,v);
                int key = lo * graph.cityCount + hi;
                if (drawnGen[key] == drawGen) continue;
                drawnGen[key] = drawGen;
                gc.strokeLine(px[u], py[u], px[v], py[v]);
            }
        }
    }

    private void drawPath(GraphicsContext gc) {
        if (path.length < 2) return;
        gc.setStroke(Color.web("#e74c3c", 0.35));
        gc.setLineWidth(9);
        for (int i = 0; i < path.length-1; i++)
            gc.strokeLine(px[path[i]], py[path[i]], px[path[i+1]], py[path[i+1]]);
        gc.setStroke(PATH_CLR);
        gc.setLineWidth(3.5);
        for (int i = 0; i < path.length-1; i++)
            gc.strokeLine(px[path[i]], py[path[i]], px[path[i+1]], py[path[i+1]]);
    }

    private void drawCities(GraphicsContext gc) {
        gc.setFont(Font.font("Arial", 10));
        for (int i = 0; i < graph.cityCount; i++) {
            if (graph.cities[i].name.startsWith("INT_")) continue;
            Color fill = (i == selectedSrc || i == selectedDst) ? SEL_CLR : CITY_CLR;
            gc.setFill(Color.WHITE);
            gc.fillOval(px[i]-CITY_R-1, py[i]-CITY_R-1, (CITY_R+1)*2, (CITY_R+1)*2);
            gc.setFill(fill);
            gc.fillOval(px[i]-CITY_R, py[i]-CITY_R, CITY_R*2, CITY_R*2);
            gc.setFill(Color.WHITE);
            gc.fillText(graph.cities[i].displayName(), px[i]+CITY_R+3, py[i]+5);
            gc.setFill(Color.BLACK);
            gc.fillText(graph.cities[i].displayName(), px[i]+CITY_R+2, py[i]+4);
        }
    }
}