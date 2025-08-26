package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class Conn {
    private JFrame frame;
    private ObjectMapper mapper = new ObjectMapper();

    public Conn(JFrame frame){
        this.frame = frame;
    }

    private String url = "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=brl";

    private void saveValue(double value){

        File file = new File("lastValues.json");
        Map<Integer,Double> lastValue = new HashMap<>();
        int index = 1;
        if (file.exists()){
            try {
                 lastValue = mapper.readValue(file, new TypeReference<Map<Integer, Double>>(){});
                 index = Collections.max(lastValue.keySet())+1;
            }catch (IOException ex){
                ex.printStackTrace();
            }
        }
        lastValue.put(index,value);
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file,lastValue);
        }catch (IOException ex){
            ex.printStackTrace();
        }

        System.out.println("salvo");
    }

    public CompletableFuture<Integer> getValue(){
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        return client.sendAsync(request,HttpResponse.BodyHandlers.ofString())
                .thenApply(response ->{
                    try {
                        Map<String, Map<String,Integer>> values = mapper.readValue(response.body(),Map.class);
                        System.out.println(values);
                        int value = values.get("bitcoin").get("brl");

                        saveValue((double) value);
                        return value;
                    }catch (IOException ex){
                        ex.printStackTrace();
                        throw new RuntimeException();
                    }
                });
    }
}
