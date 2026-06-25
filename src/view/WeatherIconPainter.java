package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

public class WeatherIconPainter implements Icon {

    private final String categoria;
    private final int width;
    private final int height;

    public WeatherIconPainter(String categoria, int size) {
        this.categoria = (categoria != null) ? categoria.toUpperCase() : "UNKNOWN";
        this.width = size;
        this.height = size;
    }

    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return height;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);

        double scaleX = width / 100.0;
        double scaleY = height / 100.0;
        g2.scale(scaleX, scaleY);

        switch (categoria) {
            case "SUNNY":
                drawSunny(g2);
                break;
            case "CLOUDY":
                drawCloudy(g2);
                break;
            case "RAINY":
                drawRainy(g2);
                break;
            case "STORM":
                drawStorm(g2);
                break;
            case "SNOW":
                drawSnow(g2);
                break;
            default:
                drawUnknown(g2);
                break;
        }

        g2.dispose();
    }

    private void drawSunny(Graphics2D g2) {
        // Sol central com gradiente dourado
        GradientPaint grad = new GradientPaint(30, 30, new Color(255, 223, 0), 70, 70, new Color(255, 128, 0));
        g2.setPaint(grad);
        
        Ellipse2D.Double sun = new Ellipse2D.Double(30, 30, 40, 40);
        g2.fill(sun);
        
        g2.setColor(new Color(255, 200, 0, 100));
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(28, 28, 44, 44));

        g2.setColor(new Color(255, 140, 0));
        g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
   
        for (int i = 0; i < 8; i++) {
            g2.rotate(Math.toRadians(45), 50, 50);
            g2.drawLine(50, 12, 50, 22);
        }
    }

    private void drawCloudy(Graphics2D g2) {
    
        g2.setPaint(new GradientPaint(20, 25, new Color(220, 225, 235), 65, 55, new Color(180, 190, 205)));
        fillCloud(g2, 25, 30, 1.0f);
        
    
        g2.setPaint(new GradientPaint(35, 40, new Color(255, 255, 255), 80, 75, new Color(220, 225, 235)));
        fillCloud(g2, 38, 43, 0.9f);
    }

    private void drawRainy(Graphics2D g2) {
      
        g2.setPaint(new GradientPaint(30, 20, new Color(150, 160, 180), 70, 60, new Color(80, 95, 115)));
        fillCloud(g2, 35, 30, 1.0f);

   
        g2.setColor(new Color(50, 150, 255));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
   
        g2.drawLine(35, 68, 30, 78);
        g2.drawLine(50, 72, 45, 82);
        g2.drawLine(65, 68, 60, 78);
    }

    private void drawStorm(Graphics2D g2) {
    
        g2.setPaint(new GradientPaint(30, 20, new Color(100, 110, 130), 70, 60, new Color(50, 55, 70)));
        fillCloud(g2, 35, 28, 1.0f);


        Path2D.Double lightning = new Path2D.Double();
        lightning.moveTo(50, 55);
        lightning.lineTo(38, 72);
        lightning.lineTo(48, 72);
        lightning.lineTo(40, 90);
        lightning.lineTo(60, 68);
        lightning.lineTo(50, 68);
        lightning.closePath();

        g2.setPaint(new GradientPaint(38, 60, new Color(255, 255, 0), 60, 85, new Color(255, 165, 0)));
        g2.fill(lightning);
        
        // Contorno do raio
        g2.setColor(new Color(255, 215, 0));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(lightning);
    }

    private void drawSnow(Graphics2D g2) {
   
        g2.setPaint(new GradientPaint(30, 20, new Color(170, 185, 200), 70, 60, new Color(120, 135, 150)));
        fillCloud(g2, 35, 30, 1.0f);

       
        g2.setColor(Color.WHITE);
        g2.fillOval(33, 68, 5, 5);
        g2.fillOval(48, 73, 5, 5);
        g2.fillOval(63, 68, 5, 5);
        g2.fillOval(40, 80, 4, 4);
        g2.fillOval(56, 80, 4, 4);
    }

    private void drawUnknown(Graphics2D g2) {
       
        g2.setPaint(new GradientPaint(20, 20, new Color(230, 230, 240), 80, 80, new Color(190, 190, 205)));
        g2.fillOval(20, 20, 60, 60);

        g2.setColor(new Color(150, 150, 170));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0));
        g2.drawOval(20, 20, 60, 60);

      
        g2.setColor(new Color(100, 100, 120));
        g2.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 40));
        g2.drawString("?", 42, 62);
    }

   
    private void fillCloud(Graphics2D g2, int cx, int cy, float scale) {
        g2.translate(cx, cy);
        g2.scale(scale, scale);

        Area cloud = new Area(new RoundRectangle2D.Double(-25, 10, 50, 20, 15, 15));
        cloud.add(new Area(new Ellipse2D.Double(-18, -2, 22, 22)));
        cloud.add(new Area(new Ellipse2D.Double(-2, -8, 26, 26)));
        cloud.add(new Area(new Ellipse2D.Double(10, 3, 16, 16)));

        g2.fill(cloud);

       
        g2.setColor(new Color(0, 0, 0, 30));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(cloud);

       
        g2.scale(1.0 / scale, 1.0 / scale);
        g2.translate(-cx, -cy);
    }
}
