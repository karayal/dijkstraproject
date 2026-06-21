package ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import model.Graph;

public class ControlPanel extends VBox {
    public ComboBox<Integer> srcBox, dstBox;
    public Button runBtn;
    public TextArea pathArea;
    public Label distLabel;

    private final Graph graph;
    private final int[] cityIndices; // maps combobox position -> graph index

    public ControlPanel(Graph graph) {
        this.graph = graph;
        setSpacing(14);
        setPadding(new Insets(20));
        setPrefWidth(220);
        setStyle("-fx-background-color: #4A70A9;");

        // count non-intersection cities for dropdowns
        int count = 0;
        for (int i = 0; i < graph.cityCount; i++)
            if (!graph.cities[i].name.startsWith("INT_")) count++;
        cityIndices = new int[count];
        int idx = 0;
        for (int i = 0; i < graph.cityCount; i++)
            if (!graph.cities[i].name.startsWith("INT_")) cityIndices[idx++] = i;

        srcBox = buildCombo();
        dstBox = buildCombo();

        runBtn = new Button("Run");
        runBtn.setStyle(
            "-fx-background-color: #EFECE3; -fx-text-fill: #000000;" +
            "-fx-font-weight: bold; -fx-cursor: hand; -fx-pref-width: 180;"
        );

        pathArea = new TextArea();
        pathArea.setEditable(false);
        pathArea.setPrefRowCount(8);
        pathArea.setWrapText(true);
        pathArea.setStyle("-fx-font-size: 11; -fx-background-color: #8FABD4;");

        distLabel = styledLabel("Distance: —", true);

        Label title = new Label("Gaza Dijkstra");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        title.setTextFill(Color.web("#EFECE3"));

        getChildren().addAll(
            title,
            styledLabel("Source:", false), srcBox,
            styledLabel("Target:", false), dstBox,
            runBtn,
            styledLabel("Path:", false), pathArea,
            distLabel
        );
    }

    // returns the graph index of the selected city, or -1
    public int getSourceIndex() { return selectedGraphIndex(srcBox); }
    public int getTargetIndex() { return selectedGraphIndex(dstBox); }

    // select a city by its graph index (called on map click)
    public void selectSource(int graphIdx) { selectByGraphIndex(srcBox, graphIdx); }
    public void selectTarget(int graphIdx) { selectByGraphIndex(dstBox, graphIdx); }

    private int selectedGraphIndex(ComboBox<Integer> cb) {
        Integer pos = cb.getValue();
        return (pos == null) ? -1 : cityIndices[pos];
    }

    private void selectByGraphIndex(ComboBox<Integer> cb, int graphIdx) {
        for (int i = 0; i < cityIndices.length; i++) {
            if (cityIndices[i] == graphIdx) { cb.setValue(i); return; }
        }
        // graphIdx is an intersection node — don't select in dropdown
    }

    private ComboBox<Integer> buildCombo() {
        ComboBox<Integer> cb = new ComboBox<>();
        for (int i = 0; i < cityIndices.length; i++) cb.getItems().add(i);
        cb.setConverter(new javafx.util.StringConverter<Integer>() {
            public String toString(Integer pos) {
                return (pos == null) ? "" : graph.cities[cityIndices[pos]].displayName();
            }
            public Integer fromString(String s) { return null; }
        });
        cb.setStyle("-fx-background-color: #8FABD4; -fx-pref-width: 180;");
        return cb;
    }

    private Label styledLabel(String text, boolean bold) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", bold ? FontWeight.BOLD : FontWeight.NORMAL, 12));
        l.setTextFill(Color.web("#EFECE3"));
        return l;
    }
}
