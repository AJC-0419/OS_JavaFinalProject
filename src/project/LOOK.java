package project;
import javax.swing.*;
import java.awt.*;

import javax.swing.*;
import java.awt.*;

public class LOOK {
	 private JFrame f;
	    private ChartPanel chart;
	    private int n;

	    public LOOK(int n) {
	        this.n = n;
	        f = new JFrame("Number Range and Rectangles");
	        chart = new ChartPanel();
	        chart.setBackground(Color.WHITE);
	    }

	    public void startDraw() {
	    	f.setResizable(false);
	        f.add(chart);
	        f.setSize(900, 250);
	        f.setLocationRelativeTo(null);
	        f.setVisible(true);
	    }

	    public static void main(String[] args) {
	        new LOOK(5).startDraw();
	    }

	    private class ChartPanel extends JPanel {
	        @Override
	        protected void paintComponent(Graphics g) {
	            super.paintComponent(g);

	            g.setColor(Color.BLACK);
	            g.drawLine(30, 60, 30 + 200 * 4, 60);

	            for (int i = 0; i <= 200; i += 10) {
	                int x = 30 + i * 4;
	                g.drawLine(x, 55, x, 65);
	                g.drawString("" + i, x - 8, 45);
	            }

	            for (int i = 0; i < n; i++) {
	                int x = 30 + i * 60;
	                g.drawRect(x, 110, 60, 40);
	                g.drawString("" + (i + 1), x + 27, 135);
	            }
	        }
	    }
	}