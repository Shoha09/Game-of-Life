package org.example;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        JFrame myFrame = new JFrame();
        myFrame.add(new Game());
        myFrame.setExtendedState(Frame.MAXIMIZED_BOTH);
        myFrame.setUndecorated(true);
        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setVisible(true);
        myFrame.setTitle("GAME OF LIFE");
        myFrame.setResizable(true);
//        myFrame.pack();
    }
}