/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.cube3d;
import javax.swing.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Cube3D extends JPanel implements MouseListener, MouseMotionListener {
    private int[][] vertices = {
            {-100, -100, -100}, {100, -100, -100},
            {100,  100, -100},  {-100,  100, -100},
            {-100, -100,  100}, {100, -100,  100},
            {100,  100,  100},  {-100,  100,  100}
    };

    private int[][] edges = {
            {0,1}, {1,2}, {2,3}, {3,0},
            {4,5}, {5,6}, {6,7}, {7,4},
            {0,4}, {1,5}, {2,6}, {3,7}
    };

    private double angleX = 0;
    private double angleY = 0;
    private double autoAngleX = 0;
    private double autoAngleY = 0;

    private boolean autoRotate = false;
    private Point lastMouse;

    // Timer quay tự động
    private final Timer timer;

    public Cube3D() {
        addMouseListener(this);
        addMouseMotionListener(this);

        // Tạo timer quay đều mỗi 16ms (≈60 FPS)
        timer = new Timer(16, e -> {
            if (autoRotate) {
                autoAngleX += 0.01;
                autoAngleY += 0.015;
                repaint();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth(), height = getHeight();
        int scale = 200;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double cosY = Math.cos(angleY + autoAngleY);
        double sinY = Math.sin(angleY + autoAngleY);
        double cosX = Math.cos(angleX + autoAngleX);
        double sinX = Math.sin(angleX + autoAngleX);

        Point[] points = new Point[vertices.length];
        for (int i = 0; i < vertices.length; i++) {
            int[] v = vertices[i];

            // Quay quanh trục Y
            double x = v[0] * cosY + v[2] * sinY;
            double z = -v[0] * sinY + v[2] * cosY;
            double y = v[1];

            // Quay quanh trục X
            double y2 = y * cosX - z * sinX;
            double z2 = y * sinX + z * cosX + 400; // thêm độ sâu

            int px = (int) (x * scale / z2) + width / 2;
            int py = (int) (y2 * scale / z2) + height / 2;
            points[i] = new Point(px, py);
        }

        // Vẽ các cạnh
        g2.setStroke(new BasicStroke(2));
        for (int[] e : edges) {
            Point p1 = points[e[0]];
            Point p2 = points[e[1]];
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        lastMouse = e.getPoint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        Point current = e.getPoint();
        int dx = current.x - lastMouse.x;
        int dy = current.y - lastMouse.y;

        angleY += dx * 0.01;
        angleX += dy * 0.01;

        lastMouse = current;
        repaint();
    }

    public void mouseReleased(MouseEvent e) {}
    public void mouseMoved(MouseEvent e) {}
    public void mouseClicked(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("3D Cube with Auto Rotation");
        Cube3D cube = new Cube3D();

        JButton btnToggle = new JButton("Toggle Auto Rotate");
        btnToggle.addActionListener(e -> cube.autoRotate = !cube.autoRotate);

        frame.setLayout(new BorderLayout());
        frame.add(cube, BorderLayout.CENTER);
        frame.add(btnToggle, BorderLayout.SOUTH);

        frame.setSize(600, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}


