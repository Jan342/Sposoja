package visualization;
import problems.TSP;

import javax.swing.*;
import java.awt.*;

public class TSPVisualization extends JPanel {
    private TSP.Tour bestTour;
    private final int margin = 30;
    private final int cityRadius = 4;
    private double minX = Double.MAX_VALUE;
    private double maxX = Double.MIN_VALUE;
    private double minY = Double.MAX_VALUE;
    private double maxY = Double.MIN_VALUE;

    public TSPVisualization() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);

        JFrame frame = new JFrame("TSP");

        frame.add(this);

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public void updateTour(TSP.Tour tour){
        this.bestTour = tour;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (bestTour == null)
            return;

        Graphics2D g2 = (Graphics2D) g;

        int drawableWidth = getWidth() - 2 * margin;
        int drawableHeight = getHeight() - 2 * margin;

        TSP.City[] cities = bestTour.getPath();
        for (TSP.City city : cities) {
            minX = Math.min(minX, city.x);
            maxX = Math.max(maxX, city.x);

            minY = Math.min(minY, city.y);
            maxY = Math.max(maxY, city.y);
        }

        double rangeX = maxX - minX;
        double rangeY = maxY - minY;

        double scaleX = rangeX == 0
                ? Double.POSITIVE_INFINITY
                : drawableWidth / rangeX;

        double scaleY = rangeY == 0
                ? Double.POSITIVE_INFINITY
                : drawableHeight / rangeY;

        double scale = Math.min(scaleX, scaleY);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));

        for (int i = 0; i < cities.length; i++) {

            TSP.City current = cities[i];
            TSP.City next = cities[(i + 1) % cities.length];

            int currentCityX = margin + (int) ((current.x - minX) * scale);
            int currentCityY = getHeight() - margin - (int) ((current.y - minY) * scale);

            int nextCityX = margin + (int) ((next.x - minX) * scale);
            int nextCityY = getHeight() - margin - (int) ((next.y - minY) * scale);
            g2.drawLine(currentCityX,currentCityY,nextCityX,nextCityY);
        }

        for(TSP.City city : cities){
            int currentCityX = margin + (int) ((city.x - minX) * scale);
            int currentCityY = getHeight() - margin - (int) ((city.y - minY) * scale);

            g2.setColor(Color.RED);

            g2.fillOval(currentCityX - cityRadius, currentCityY - cityRadius,cityRadius * 2, cityRadius * 2);
        }
    }
}
