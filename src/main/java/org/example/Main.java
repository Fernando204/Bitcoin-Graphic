package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Main {
    private static ObjectMapper mapper = new ObjectMapper();

    private static int lastValue = -1;

    public static void aumentarGrafico(){
        if(Point.large > 800){
            larguraGrafico += 25;
            System.out.println("aumentando grafico: "+ Point.large);
            grafico.setPreferredSize(new Dimension(Point.large+12,600));
        }
    }
    public static void loadValues(){
        File file = new File("lastValues.json");
        if (file.exists()){
            Map<Integer, Double> values = new HashMap<>();
            try {
                values = mapper.readValue(file, new TypeReference<Map<Integer, Double>>() {});

                values.forEach((k,v) ->{
                    Color cor;
                    if(lastValue < v) {
                        cor = Color.green;
                    }else if(lastValue > v) {
                        cor = Color.red;
                    }else {
                        cor = Color.BLACK;
                    }
                    lastValue = v.intValue();
                    grafico.add(new Point((int) (v - 575_000) / 84,cor));
                   aumentarGrafico();
                    grafico.revalidate(); // atualiza o layout
                    grafico.repaint();
                });

            }catch (IOException ex){
                ex.printStackTrace();
            }
        }

    }
    private static int larguraGrafico = 800;
    private static JPanel grafico = new JPanel();
    public static void main(String[] args) {


        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(null);
        Conn conn = new Conn(frame);


        grafico.setPreferredSize(new Dimension(larguraGrafico,600));
        grafico.setLayout(null);

        JScrollPane scrollGraphic = new JScrollPane(grafico);
        scrollGraphic.setBounds(200,200,800,600);
        scrollGraphic.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollGraphic.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollGraphic.setBorder(BorderFactory.createLineBorder(Color.BLACK,2));
        frame.add(scrollGraphic);

        loadValues();

        JLabel valorAtual = new JLabel();
        valorAtual.setBounds(200,150,200,50);
        frame.add(valorAtual);

        Runnable run = new Runnable() {
            @Override
            public void run() {
                try {
                    while (true){
                        Thread.sleep(10_000);

                        conn.getValue().thenAccept(value ->{
                            System.out.println(value);
                            SwingUtilities.invokeLater(() -> {
                                Color cor;
                                if(lastValue < value) {
                                    cor = Color.green;
                                }else if(lastValue > value) {
                                    cor = Color.red;
                                }else {
                                    cor = Color.BLACK;
                                }
                                lastValue = value;
                                grafico.add(new Point((int) (value - 575_000) / 84,cor));

                                aumentarGrafico();
                                grafico.revalidate(); // atualiza o layout
                                grafico.repaint();    // redesenha o painel

                                valorAtual.setText("Valor Atual: "+value+" R$");
                            });
                            System.out.println(600 - (value - 575_000) / 84);
                        });
                    }
                }catch (InterruptedException ex){
                    ex.printStackTrace();
                }
            }
        };
        Thread bitcoinThread = new Thread(run);
        bitcoinThread.start();

        frame.setVisible(true);
    }
}