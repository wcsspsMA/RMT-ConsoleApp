/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author Korisnik
 */
public class Server {
    
    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }

    private void start() {
        try {
            ServerSocket serverSocket = new ServerSocket(9090);
            System.out.println("Cekam klijente...");
            
            while(true){
                Socket clientSocket = serverSocket.accept();
                System.out.println("Klijent se povezao");
                ClientHandler handler = new ClientHandler(clientSocket);
                handler.start();
            }
            
        } catch (IOException ex) {
            System.err.println("Greska pri pokretanju servera ili prihvatanju klijenta.");
            ex.printStackTrace();
        }
        
    }
    
    
    
}
