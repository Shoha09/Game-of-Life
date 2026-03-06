package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class Game extends JPanel implements ActionListener {

    int screenWidth = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().width; // 1536
    int screenHeight = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height + 40; // 824
    int tileSize = 4;
    int cols = screenWidth / tileSize; //
    int rows = screenHeight / tileSize; //
    int tilesAmount = cols * rows; //

    ArrayList<Point> gridPoints = new ArrayList<>();
    ArrayList<Color> gridColors = new ArrayList<>();
    ArrayList<Color> gridLiveSmoothColors = new ArrayList<>();
    ArrayList<Point> neighboursOffset = new ArrayList<>();
    HashMap<Point, Integer> mapOfIndexes = new HashMap<>();

    Random rand = new Random();
    Timer timer = new Timer( 25, this);

    int brushSize = 3;
    Color liveColor = new Color(0, 255, 255);
    Color deadColor = new Color(0, 0, 40);

    private void create() {
        // creating grid
        int x = 0, y = 0;
        for (int i = 0; i < (screenWidth / tileSize) * (screenHeight / tileSize) + 1; i++) {
            gridPoints.add(new Point(x, y));
            gridColors.add(deadColor);
            mapOfIndexes.put(new Point(x, y), i);

            x += tileSize;
            if(x >= screenWidth) { x = 0; y += tileSize; }
        }

        // creating grid smooth colors
        int row = 0;
        int smoothColorStep = rows / 510;
        int r = 255, g = 255, b = 255;
        for (int i = 0; i < gridPoints.size(); i++) {
            if(i == row) {
                row += smoothColorStep;
                if(r > 0) { r--; }
                else { g--; b--; }
                System.out.println(row);
            }
//            System.out.println(i);
//            System.out.println(row);
            gridLiveSmoothColors.add(new Color(r,
                    g,
                    b));
        }

        // creating checkNeighborsInt
        neighboursOffset.add(new Point(tileSize * -1, tileSize * -1));
        neighboursOffset.add(new Point(0, tileSize * -1));
        neighboursOffset.add(new Point(tileSize, tileSize * -1));
        neighboursOffset.add(new Point(tileSize * -1, 0));
        neighboursOffset.add(new Point(tileSize, 0));
        neighboursOffset.add(new Point(tileSize * -1, tileSize));
        neighboursOffset.add(new Point(0, tileSize));
        neighboursOffset.add(new Point(tileSize, tileSize));

        timer.start();
    }

    public Game() {
        create();
        printData();

        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.addMouseListener(new MouseHandler());
        this.addMouseMotionListener(new MouseHandler());
        this.addKeyListener(new KeyHandler());
        this.setFocusable(true);
    }

    private void draw(Graphics2D g2) {
        // grid
        for (int i = 0; i < gridPoints.size(); i++) {
            if(gridColors.get(i) == liveColor) { g2.setColor(gridLiveSmoothColors.get(i)); }
            else { g2.setColor(deadColor); }
            g2.fillRect(gridPoints.get(i).x, gridPoints.get(i).y, tileSize, tileSize);
        }

        // lines
        g2.setColor(liveColor);
        g2.setStroke(new BasicStroke(1));
        for (int i = 0; i < cols; i++) {
//            g2.drawLine(0, tileSize * i, screenWidth, tileSize * i);
//            g2.drawLine(i * tileSize, 0, i * tileSize, screenHeight);
        }

    }

    private void logic() {
        ArrayList<Color> newGridC = new ArrayList<>(gridColors); // Copy old state

        for (int i = 0; i < gridPoints.size(); i++) {
            int neighbours = 0;
            for (Point offset : neighboursOffset) {
                int index = mapOfIndexes.getOrDefault(new Point(gridPoints.get(i).x + offset.x, gridPoints.get(i).y + offset.y), -1);
                if (index >= 0 && index < gridColors.size() && gridColors.get(index) == liveColor) {
                    neighbours++;
                }
            }
            if (gridColors.get(i) == liveColor && (neighbours < 1 || neighbours > 5)) {
                newGridC.set(i, deadColor); // it dies
            } else if (gridColors.get(i) == deadColor && neighbours == 3) {
                newGridC.set(i, liveColor); // it resurrected
            }
        }

        gridColors = newGridC;
    }

    private class KeyHandler extends KeyAdapter {
        @Override
        public void keyReleased(KeyEvent e) {
            if(e.getKeyChar() == 'c') {
                gridColors.replaceAll(color -> deadColor);
            }

            if(e.getKeyChar() == '1') { brushSize = 1; }
            else if(e.getKeyChar() == '2') { brushSize = 2; }
            else if(e.getKeyChar() == '3') { brushSize = 3; }
        }
    }

    private class MouseHandler extends MouseAdapter {
        @Override
        public void mouseDragged(MouseEvent e) {

            for (int i = 0; i < gridPoints.size(); i++) {
                if(new Rectangle(e.getX(), e.getY(), 1, 1).intersects(new Rectangle(gridPoints.get(i).x, gridPoints.get(i).y, tileSize, tileSize))) {

                    if (brushSize == 1) {
                        gridColors.set(i, liveColor);
                    } else if (brushSize == 2) {
                        gridColors.set(i, liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y - tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x, gridPoints.get(i).y - tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y - tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y + tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x, gridPoints.get(i).y + tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y + tileSize)), liveColor);

                    } else if(brushSize == 3) {
                        // CORE
                        gridColors.set(i, liveColor);
                        //INNER
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y - tileSize)), liveColor); // inner
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x, gridPoints.get(i).y - tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y - tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y + tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x, gridPoints.get(i).y + tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y + tileSize)), liveColor);

                        // OUTER
                        // top
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y - tileSize * 2)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x, gridPoints.get(i).y - tileSize * 2)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y - tileSize * 2)), liveColor);
                        // left
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize * 2, gridPoints.get(i).y - tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize * 2, gridPoints.get(i).y)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize * 2, gridPoints.get(i).y + tileSize)), liveColor);
                        // right
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize * 2, gridPoints.get(i).y - tileSize)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize * 2, gridPoints.get(i).y)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize * 2, gridPoints.get(i).y + tileSize)), liveColor);
                        // bottom
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize, gridPoints.get(i).y + tileSize * 2)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x, gridPoints.get(i).y + tileSize * 2)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize, gridPoints.get(i).y + tileSize * 2)), liveColor);
                        // edges
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize * 2, gridPoints.get(i).y - tileSize * 2)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize * 2, gridPoints.get(i).y - tileSize * 2)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x - tileSize * 2, gridPoints.get(i).y + tileSize * 2)), liveColor);
                        gridColors.set(mapOfIndexes.get(new Point(gridPoints.get(i).x + tileSize * 2, gridPoints.get(i).y + tileSize * 2)), liveColor);
                    }
                }
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        logic();
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        draw(g2);
    }

    private void printData() {
        System.out.println("WIDTH " + screenWidth);
        System.out.println("HEIGHT " + screenHeight);
        System.out.println("COLUMNS " + cols);
        System.out.println("ROWS " + rows);
        System.out.println("TILE SIZE " + tileSize);
        System.out.println("TILES AMOUNT " + tilesAmount);
        System.out.println("SMO0THING COLOR STEP " + rows / 510);
    }
}
