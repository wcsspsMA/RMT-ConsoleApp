/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package client;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Korisnik
 */
public class Client implements Runnable{
    
    static Socket communicationSocket = null;
    static BufferedReader serverInput = null;
    static PrintWriter serverOutput = null;
    static BufferedReader consoleInput = null;
    
    public static void main(String[] args){
        
        try {
            communicationSocket = new Socket("localhost",9090);
            System.out.println("Uspesno povezivanje!");
            serverInput = new BufferedReader(new InputStreamReader(communicationSocket.getInputStream()));
            serverOutput = new PrintWriter(communicationSocket.getOutputStream(),true);
            consoleInput = new BufferedReader(new InputStreamReader(System.in));
            new Thread(new Client()).start();
            String input;
            
            while(true) {
                input = serverInput.readLine();

                if (input == null){ 
                    System.out.println("Veza sa serverom je prekinuta.");
                    break;
                }

                if (input.startsWith("FILE_START:")) {
                    String fileName = input.substring("FILE_START:".length());
                    List<String> lines = new ArrayList<>();

                    while (true) {
                        String fileLine = serverInput.readLine();
                        if (fileLine.equals("END_OF_FILE")) break;
                        lines.add(fileLine);
                    }

                    saveFile(fileName, lines);
                    continue;
                }

                System.out.println(input);

                if(input.startsWith("Dovidjenja")) {
                    System.exit(0);
                }
            }

            
        } catch (IOException ex) {
            System.out.println("Greska u komunikaciji sa serverom.");
        }
        
    }

    @Override
    public void run() {
        String message;
        while(true){
            try {
                message = consoleInput.readLine();
                if (message == null) break;
                serverOutput.println(message);
            } catch (IOException ex) {
                System.out.println("Greska pri slanju poruke serveru.");
            }
        }
    }

    private static void saveFile(String fileName, List<String> lines) {
        try (FileWriter fw = new FileWriter(fileName)) {
            for (String line : lines) {
                fw.write(line + "\n");
            }
            System.out.println("Fajl je sacuvan: " + fileName);
        } 
        catch (IOException e) {
            System.out.println("Greska pri cuvanju fajla.");
            e.printStackTrace();
        }
}
    
}
