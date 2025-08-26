package org.example;

import javax.swing.*;
import java.awt.*;

public class Point extends JPanel {
    public static int large = 1;
    public Point(int altura, Color cor){
        System.out.println(large);
        this.setBounds(large,600 - altura,4,16);
        this.setBackground(Color.BLACK);
        this.setBackground(cor);

        large += 5;
    }

}
