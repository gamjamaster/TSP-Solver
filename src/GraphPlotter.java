import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.GridLayout;
import java.util.HashMap;

public class GraphPlotter {
    public HashMap<String, XYSeries> dpSeries = new HashMap<>();
    public HashMap<String, XYSeries> gaSeries = new HashMap<>();
    private JFreeChart dpChart;
    private JFreeChart gaChart;
    private ChartPanel dpPanel;
    private ChartPanel gaPanel;
    private JFrame frame;

    public GraphPlotter(String[] filenames) {
        XYSeriesCollection dpDataset = new XYSeriesCollection();
        XYSeriesCollection gaDataset = new XYSeriesCollection();
        for (String filename : filenames) {
            XYSeries dp = new XYSeries(filename);
            XYSeries ga = new XYSeries(filename);
            dpSeries.put(filename, dp);
            gaSeries.put(filename, ga);
            dpDataset.addSeries(dp);
            gaDataset.addSeries(ga);
        }
        dpChart = ChartFactory.createXYLineChart(
            "DP Comparison",
            "NFC",
            "Fitness Value",
            dpDataset
        );
        gaChart = ChartFactory.createXYLineChart(
            "GA Comparison",
            "NFC",
            "Fitness Value",
            gaDataset
        );

        XYPlot dpPlot = (XYPlot) dpChart.getPlot();
        dpPlot.setDomainAxis(new LogarithmicAxis("NFC (log)"));
        XYPlot gaPlot = (XYPlot) gaChart.getPlot();
        gaPlot.setDomainAxis(new LogarithmicAxis("NFC (log)"));
        dpPanel = new ChartPanel(dpChart);
        gaPanel = new ChartPanel(gaChart);
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.add(dpPanel);
        mainPanel.add(gaPanel);
        frame = new JFrame("TSP Algorithm Comparison");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(mainPanel);
        frame.pack();
        frame.setVisible(true);
    }
}