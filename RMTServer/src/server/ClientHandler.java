/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import domain.User;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 *
 * @author Korisnik
 */
public class ClientHandler extends Thread{
    
    private Socket socket = null;
    private BufferedReader in = null;
    private PrintWriter out = null;
    private User user = null;
    
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
    
    @Override
    public void run(){
        
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(),true);
            
            while (true) {
                showStartMenu();

                String response = in.readLine();
                if (response == null) break;

                switch (response) {
                    case "1":
                        login();
                        break;
                    case "2":
                        out.println("Izabrali ste REGISTRACIJU");
                        registerUser();
                        break;
                    case "3":
                        out.println("Izabrali ste GUEST MODE");
                        guestMode();
                        break;
                    case "0":
                        out.println("Dovidjenja!");
                        socket.close();
                        return;
                    default:
                        out.println("Nepostojeca opcija.");
                }
            }
            
            
        } catch (IOException ex) {
            System.out.println("Klijent je zavrsio komunikaciju!");
        }   
    }
    
    private void showStartMenu() {
        out.println("DOBRODOSLI");
        out.println("1. Prijava");
        out.println("2. Registracija");
        out.println("3. Guest mode");
        out.println("0. Izlaz");
        out.println("Izaberite opciju:");
    }

    private void login() {
      while (true) {

          try {
              out.println("Unesite korisnicko ime (0 za odustajanje):");
              String username = in.readLine();
              
              if (username == null || username.equals("0")) {
                  out.println("Odustali ste od prijave.");
                  return;
              }
              
              out.println("Unesite lozinku:");
              String password = in.readLine();
              
              if (password == null) {
                  out.println("Doslo je do greske. Pokusajte ponovo.");
                  return;
              }
              
              User u = checkLogin(username, password);
              if (u!=null) {
                  user = u;
                  out.println("Uspesna prijava!");
                  showLoggedMenu();
                  return;   
              } else {
                  out.println("Pogresno korisnicko ime ili lozinka. Pokusajte ponovo.");  
              } 
          } 
          catch (IOException ex) {
              System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
          }
      }
    }
    
    private User checkLogin(String username, String password) {
        try (BufferedReader fileReader = new BufferedReader(new FileReader("C:\\Users\\Korisnik\\Desktop\\rmtdom\\users.txt"))) {
            String line;
            while ((line = fileReader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length != 6) continue;
                if (parts[0].trim().equals(username.trim()) && parts[1].trim().equals(password.trim())) {
                    return new User(parts[0].trim(),parts[1].trim(),parts[2].trim(),parts[3].trim(),parts[4].trim(),parts[5].trim());
                }
            }
        }
        catch(IOException ex){
            ex.printStackTrace();
        }
        
        return null;
        
    }
    
    private void showLoggedMenu() {
        while (true) {
            try {
                out.println("1. Prijava za smenu");
                out.println("2. Pregled prijava");
                out.println("3. Izmena prijave");
                out.println("0. Logout");
                out.println("Izaberite opciju:");
                
                String choice = in.readLine();
                
                switch (choice) {
                    case "1":
                        out.println("Prijava za smenu...");
                        applyAsVolunteer();
                        break;
                    case "2":
                        out.println("Pregled prijava...");
                        viewApplications();
                        break;
                    case "3":
                        out.println("Izmena prijave...");
                        editApplication();
                        break;
                    case "0":
                        out.println("Logout. Dovidjenja!");
                        return;
                    default:
                        out.println("Nepostojeca opcija.");
                }   } catch (IOException ex) {
                System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }
    
    private void applyAsVolunteer(){
        out.println("Korisnik: " + user.getFirstName() + " " + user.getLastName());
        out.println("JMBG: " + user.getJmbg());
        out.println("Email: " + user.getEmail());
        
        while(true){
            try {
                out.println("Unesite datum volontiranja u formatu (YYYY-MM-DD):");
                String datum = in.readLine();
                
                if (!validDate(datum)) {
                    out.println("Nevalidan datum. Datum mora biti od sutra do 2026-02-05.");
                    continue;
                }
                
                if (hasApplicationOnDate(user.getJmbg(), datum,user.getEmail())) {
                out.println("Vec imate prijavu za ovaj datum.");
                continue;
                }
                
                out.println("Unesite smenu (jutarnja/popodnevna/vecernja) ili 0 za odustajanje:");
                String smena = in.readLine();
                
                if (smena.equals("0")) {
                    out.println("Odustali ste od kreiranja prijave.");
                    return;
                }
                
                if (!smena.equalsIgnoreCase("jutarnja") &&
                    !smena.equalsIgnoreCase("popodnevna") &&
                    !smena.equalsIgnoreCase("vecernja")) {

                    out.println("Nevalidna smena.");
                    continue;
                }
                
                if(!isShiftAllowed(user.getJmbg(), smena,user.getEmail())){
                    out.println("Mozete da imate najvise 3 vecernje smene i 5 popodnevnih smena!");
                    continue;
                }
                
                out.println("Unesite poziciju (osoblje za informacije/redar/mediji/posluga u VIP zoni) ili 0 za odustajanje!:");
                String pozicija = in.readLine();
                
                if (pozicija.equals("0")) {
                    out.println("Odustali ste od kreiranja prijave.");
                    return;
                }
                
                if (!pozicija.equalsIgnoreCase("osoblje za informacije") &&
                       !pozicija.equalsIgnoreCase("redar") &&
                        !pozicija.equalsIgnoreCase("mediji") &&
                        !pozicija.equalsIgnoreCase("posluga u vip zoni")) {

                     out.println("Nevalidna pozicija.");
                    continue;
                }
                
                if (!isPositionAllowed(user.getJmbg(), pozicija,user.getEmail())) {
                    out.println("Ne mozete izabrati vise od 2 razlicite pozicije.");
                    out.println("Dozvoljene pozicije su samo prve dve koje ste uneli.");
                    continue;
                }
                
                String prijava = user.getFirstName() + ";" + user.getLastName() + ";" + user.getJmbg()+ ";" + user.getEmail() + ";" + datum + ";" + smena + ";" + pozicija;
                try (FileWriter fw = new FileWriter("C:\\Users\\Korisnik\\Desktop\\rmtdom\\applications.txt", true)) {
                    fw.write(prijava + "\n");
                }
                
                String fileName = "prijava_" + user.getUsername() + "_" + datum + ".txt";
                File fajlPrijave = new File("C:\\Users\\Korisnik\\Desktop\\rmtdom\\" + fileName);
                try (FileWriter fw2 = new FileWriter(fajlPrijave)) {
                    fw2.write("Ime: " + user.getFirstName() + "\n");
                    fw2.write("Prezime: " + user.getLastName() + "\n");
                    fw2.write("JMBG: " + user.getJmbg() + "\n");
                    fw2.write("Email: " + user.getEmail() + "\n");
                    fw2.write("Datum volontiranja: " + datum + "\n");
                    fw2.write("Smena: " + smena + "\n");
                    fw2.write("Pozicija: " + pozicija + "\n");
                    fw2.write("Datum prijave: " + LocalDate.now() + "\n");
                }
                
                sendFileToClient(fajlPrijave);
                
                out.println("Uspesno kreirana prijava!");
                out.println("Fajl prijave je poslat klijentu: " + fileName);
                
                return;
                
            } catch (IOException ex) {
                System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }

    private boolean validDate(String datumStr) {
        try {
            LocalDate date = LocalDate.parse(datumStr);

            LocalDate today = LocalDate.now();
            LocalDate tomorrow = today.plusDays(1);

            LocalDate finalAO = LocalDate.of(2026, 2, 5);

            if (date.isBefore(tomorrow)) return false;
            if (date.isAfter(finalAO)) return false;

            return true;

        } catch (Exception ex) {
            return false;
        }
    }

    private boolean hasApplicationOnDate(String jmbg, String datum,String mail) {
        List<String[]> list = getUserApplications(jmbg,mail);
        for (String[] app : list) {
            if (app[4].equals(datum)) return true;
        }
        return false;
    }

    private List<String[]> getUserApplications(String jmbg,String mail) {
        List<String[]> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("C:\\Users\\Korisnik\\Desktop\\rmtdom\\applications.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 7 && parts[2].equals(jmbg) && parts[3].equals(mail)) {
                list.add(parts);
            }
        }
        } catch (IOException e) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
            out.println("Greska pri citanju prijava. Pokusajte ponovo kasnije.");
        }
         return list;
    }

    private boolean isPositionAllowed(String jmbg, String pozicija,String mail) {
        List<String[]> list = getUserApplications(jmbg,mail);
        Set<String> positions = new HashSet<>();

        for (String[] app : list) {
            positions.add(app[6]);
        }
        if (positions.contains(pozicija)) return true;
        return positions.size() < 2;
    }

    private void viewApplications() {
        List<String[]> list = getUserApplications(user.getJmbg(),user.getEmail());

        if (list.isEmpty()) {
            out.println("Nemate nijednu prijavu.");
            return;
        }

        out.println("Vase prijave:");
        out.println("------------------------------------");

        for (String[] app : list) {
            String status = getApplicationStatus(app[4]);
            
            out.println("Ime: " + app[0]);
            out.println("Prezime: " + app[1]);
            out.println("JMBG: " + app[2]);
            out.println("Email: " + app[3]);
            out.println("Datum volontiranja: " + app[4]);
            out.println("Smena: " + app[5]);
            out.println("Pozicija: " + app[6]);
            out.println("Status prijave: " + status);
            out.println("------------------------------------");
        }
    }

    private String getApplicationStatus(String datumStr) {
        try {
            LocalDate appDate = LocalDate.parse(datumStr);
            LocalDateTime appDateTime = appDate.atStartOfDay();

            LocalDateTime now = LocalDateTime.now();

            if (appDateTime.isBefore(now)) {
                return "ZAVRSENA";
            }

            if (ChronoUnit.HOURS.between(now, appDateTime) < 24) {
                return "ZAKLJUCANA";
            }

            return "U OBRADI";

        } catch (Exception e) {
            return "NEPOZNAT STATUS";
        }
    }

    private void editApplication() {
        List<String[]> list = getUserApplications(user.getJmbg(),user.getEmail());

        if (list.isEmpty()) {
            out.println("Nemate nijednu prijavu za izmenu.");
            return;
        }
        
        
        out.println("Izaberite prijavu za izmenu:");

        for (int i = 0; i < list.size(); i++) {
            String[] app = list.get(i);
            String status = getApplicationStatus(app[4]); 

            out.println(
                (i + 1) + ". " +
                "Datum: " + app[4] +
                " | Smena: " + app[5] +
                " | Pozicija: " + app[6] +
                " | Status: " + status
            );
        }

        try {
        
            out.println("Unesite broj prijave (0 za odustajanje):");
            String input = in.readLine();

            if (input == null || input.equals("0")) {
                out.println("Odustali ste od izmene prijave.");
                return;
            }
            int index = Integer.parseInt(input) - 1;

            if (index < 0 || index >= list.size()) {
                out.println("Nevalidan izbor.");
                return;
            }

            String[] selected = list.get(index);
            String status = getApplicationStatus(selected[4]);

       
            if (!status.equals("U OBRADI")) {
                out.println("Prijava je " + status + " i ne moze se menjati.");
                return;
            }

        
            out.println("Unesite novi datum (YYYY-MM-DD):");
            String newDate = in.readLine();

            if (!validDate(newDate)) {
                out.println("Nevalidan datum.");
                return;
            }

            out.println("Unesite novu smenu (jutarnja/popodnevna/vecernja):");
            String newShift = in.readLine();
            
            if (!newShift.equalsIgnoreCase("jutarnja") &&
                !newShift.equalsIgnoreCase("popodnevna") &&
                !newShift.equalsIgnoreCase("vecernja")) {
                out.println("Nevalidna smena.");
                return;
            }
            
            if(!isShiftLimitAllowed(user.getJmbg(), newShift, index)) {
                out.println("Prekoracen je limit za smenu: " + newShift);
                return;
            }

            out.println("Unesite novu poziciju:");
            String newPosition = in.readLine();
            
            if (!newPosition.equalsIgnoreCase("osoblje za informacije") &&
                !newPosition.equalsIgnoreCase("redar") &&
                !newPosition.equalsIgnoreCase("mediji") &&
                !newPosition.equalsIgnoreCase("posluga u vip zoni")) {
                out.println("Nevalidna pozicija.");
                return;
            }

            if(!isPositionAllowedForEdit(user.getJmbg(), newPosition, index)){
                out.println("Ne mozete izabrati vise od 2 razlicite pozicije.");
                return;
            }

        
            selected[4] = newDate;
            selected[5] = newShift;
            selected[6] = newPosition;

        
            saveAllApplications(list);

            out.println("Prijava je uspesno izmenjena!");

        } 
        catch (IOException e) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
            out.println("Doslo je do greske pri komunikaciji.");
        }
    }

    private boolean isShiftLimitAllowed(String jmbg, String newShift, int index) {
        if (newShift.equalsIgnoreCase("jutarnja")) {
            return true;
        }

        List<String[]> apps = getUserApplications(jmbg,user.getEmail());

        int eveningCount = 0;
        int afternoonCount = 0;

        for (int i = 0; i < apps.size(); i++) {

            if (i == index) continue;

            String shift = apps.get(i)[5];

            if (shift.equalsIgnoreCase("vecernja")) {
                eveningCount++;
            }

            if (shift.equalsIgnoreCase("popodnevna")) {
                afternoonCount++;
            }
        }

        if (newShift.equalsIgnoreCase("vecernja")) {
            return eveningCount < 3;
        }

         if (newShift.equalsIgnoreCase("popodnevna")) {
            return afternoonCount < 5;
        }

        return true;
    }

    private void saveAllApplications(List<String[]> list) {
        try (FileWriter fw = new FileWriter("C:\\Users\\Korisnik\\Desktop\\rmtdom\\applications.txt")) {
            for (String[] app : list) {
                String line = String.join(";", app);
                fw.write(line + "\n");
            }
        } 
        catch (IOException e) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        }
    }

    private void registerUser() {
        while (true) {
            try {
                out.println("=== REGISTRACIJA ===");
                out.println("Unesite korisnicko ime (0 za odustajanje):");
                String username = in.readLine();

                if (username == null || username.equals("0")) {
                    out.println("Registracija prekinuta.");
                    return;
                }

                if (usernameExists(username)) {
                    out.println("Korisnicko ime je zauzeto. Pokusajte drugo.");
                    continue;
                }

                out.println("Unesite lozinku:");
                String password = in.readLine();

                out.println("Unesite ime:");
                String firstName = in.readLine();

                out.println("Unesite prezime:");
                String lastName = in.readLine();

                String jmbg;
                while (true) {
                    out.println("Unesite JMBG (13 cifara):");
                    jmbg = in.readLine();

                    if (isValidJMBG(jmbg)) {
                    break;
                    } else {
                        out.println("Nevalidan JMBG. Pokusajte ponovo.");
                    }
                }

                String email;
                while (true) {
                    out.println("Unesite email:");
                    email = in.readLine();

                    if (isValidEmail(email)) {
                        break;
                    } else {
                        out.println("Nevalidan email format. Pokusajte ponovo.");
                    }
                }

                String userLine = username + ";" + password + ";" +
                    firstName + ";" + lastName + ";" +
                    jmbg + ";" + email;

                try (FileWriter fw = new FileWriter(
                    "C:\\Users\\Korisnik\\Desktop\\rmtdom\\users.txt", true)) {
                    fw.write(userLine + "\n");
                }   

                out.println("Registracija uspesna!");
                out.println("Molimo prijavite se sa novim nalogom.");
                return; 

            } catch (IOException e) {
                System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
                out.println("Doslo je do greske.");
                return;
            }
        }
    }

    private boolean usernameExists(String username) {
        try (BufferedReader br = new BufferedReader(
            new FileReader("C:\\Users\\Korisnik\\Desktop\\rmtdom\\users.txt"))) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 1 && parts[0].equals(username)) {
                    return true;
                }
            }
        } 
        catch (IOException e) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        }
        return false;
    }

    private boolean isValidJMBG(String jmbg) {
        if (jmbg == null) return false;

        if (jmbg.length() != 13) return false;

        for (int i = 0; i < jmbg.length(); i++) {
            if (!Character.isDigit(jmbg.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean isValidEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (email == null || !email.matches(regex)) {
            return false;
        }

        if (email.contains("..") || email.contains("@.")) {
            return false;
        }

        return true;
    }

    private void guestMode() {
        while (true) {
            out.println("=== GUEST MODE ===");
            out.println("1. Kreiraj prijavu");
            out.println("2. Pregled prijava");
            out.println("0. Izlaz");
            out.println("Izaberite opciju:");

            try {
                String choice = in.readLine();
                if (choice == null) return;

                switch (choice) {
                    case "1":
                        guestCreateApplication();
                        break;
                    case "2":
                        guestViewApplications();
                        break;
                    case "0":
                        out.println("Izlaz iz guest moda.");
                        return;
                    default:
                        out.println("Nepostojeca opcija.");
                }
            } 
            catch (IOException e) {
                System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
                return;
            }
        }
    }

    private void guestCreateApplication() {
         try {
            out.println("=== GUEST MODE: KREIRANJE PRIJAVE ===");

            out.println("Unesite ime:");
            String firstName = in.readLine();

            out.println("Unesite prezime:");
            String lastName = in.readLine();

            String jmbg;
            while (true) {
                out.println("Unesite JMBG (13 cifara):");
                jmbg = in.readLine();
                if (isValidJMBG(jmbg)) break;
                out.println("Nevalidan JMBG. Pokusajte ponovo.");
             }

            String email;
            while (true) {
                out.println("Unesite email:");
                email = in.readLine();
                if (isValidEmail(email)) break;
                out.println("Nevalidan email. Pokusajte ponovo.");
            }

            while (true) {
                out.println("Unesite datum volontiranja u formatu (YYYY-MM-DD):");
                String datum = in.readLine();

                if (!validDate(datum)) {
                    out.println("Nevalidan datum. Datum mora biti od sutra do 2026-02-05.");
                    continue;
                }

                if (hasApplicationOnDate(jmbg, datum, email)) {
                    out.println("Vec imate prijavu za ovaj datum.");
                    continue;
                }

                out.println("Unesite smenu (jutarnja/popodnevna/vecernja):");
                String smena = in.readLine();
                
                if (!smena.equalsIgnoreCase("jutarnja") &&
                    !smena.equalsIgnoreCase("popodnevna") &&
                    !smena.equalsIgnoreCase("vecernja")) {

                    out.println("Nevalidna smena.");
                    continue;
                }
                
                if(!isShiftAllowed(jmbg, smena,email)){
                    out.println("Mozete da imate najvise 3 vecernje smene i 5 popodnevnih smena!");
                    continue;
                }

                out.println("Unesite poziciju (osoblje za informacije/redar/mediji/posluga u VIP zoni) ili 0 za odustajanje:");
                String pozicija = in.readLine();
                
                if (pozicija.equals("0")) {
                    out.println("Odustali ste od kreiranja prijave.");
                    return;
                }
                
                if (!pozicija.equalsIgnoreCase("osoblje za informacije") &&
                       !pozicija.equalsIgnoreCase("redar") &&
                        !pozicija.equalsIgnoreCase("mediji") &&
                        !pozicija.equalsIgnoreCase("posluga u vip zoni")) {

                     out.println("Nevalidna pozicija.");
                    continue;
                }

                if (!isPositionAllowed(jmbg, pozicija,email)) {
                    out.println("Ne mozete izabrati vise od 2 razlicite pozicije.");
                    out.println("Dozvoljene pozicije su samo prve dve koje ste uneli.");
                    continue;
                }

                String prijava = firstName + ";" + lastName + ";" + jmbg + ";" + email + ";"  + datum + ";" + smena + ";" + pozicija;
                try (FileWriter fw = new FileWriter("C:\\Users\\Korisnik\\Desktop\\rmtdom\\applications.txt", true)) {
                    fw.write(prijava + "\n");
                }

                String fileName = "prijava_guest_" + jmbg + "_" + datum + ".txt";
                File fajlPrijave = new File("C:\\Users\\Korisnik\\Desktop\\rmtdom\\" + fileName);
                try (FileWriter fw2 = new FileWriter("C:\\Users\\Korisnik\\Desktop\\rmtdom\\" + fileName)) {
                    fw2.write("Ime: " + firstName + "\n");
                    fw2.write("Prezime: " + lastName + "\n");
                    fw2.write("JMBG: " + jmbg + "\n");
                    fw2.write("Email: " + email + "\n");
                    fw2.write("Datum volontiranja: " + datum + "\n");
                    fw2.write("Smena: " + smena + "\n");
                    fw2.write("Pozicija: " + pozicija + "\n");
                    fw2.write("Datum prijave: " + LocalDate.now() + "\n");
                }
                
                sendFileToClient(fajlPrijave);
                out.println("Uspesno kreirana prijava!");
                out.println("Fajl prijave je poslat klijentu: " + fileName);

                return;
            }

    } catch (IOException ex) {
        System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
    
    private void sendFileToClient(File file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            out.println("FILE_START:" + file.getName());

            String line;
            while ((line = br.readLine()) != null) {
                out.println(line);
            }

            out.println("END_OF_FILE");
        } 
        catch (IOException e) {
             System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        }
}
    
    private void guestViewApplications() {
        try {
            out.println("=== GUEST MODE: PREGLED PRIJAVA ===");

            String jmbg;
            while (true) {
                out.println("Unesite JMBG (13 cifara) ili 0 za odustajanje:");
                jmbg = in.readLine();
                if (jmbg.equals("0")) return;
                
                if (isValidJMBG(jmbg)) {
                    break;
                } 
                else {
                    out.println("Nevalidan JMBG. Pokusajte ponovo.");
                }
            }
            
            String email;
            while (true) {
                out.println("Unesite email ili 0 za odustajanje:");
                email = in.readLine();
                if (email.equals("0")) return;

                if (isValidEmail(email)) {
                    break;
                } else {
                    out.println("Nevalidan email. Pokusajte ponovo.");
                }
            }

            List<String[]> list = getUserApplications(jmbg,email);

            if (list.isEmpty()) {
                out.println("Nemate nijednu prijavu.");
                return;
            }

            out.println("Vase prijave:");
            out.println("------------------------------------");

            for (String[] app : list) {
                String status = getApplicationStatus(app[4]);
                out.println("Ime: " + app[0]);
                out.println("Prezime: " + app[1]);
                out.println("JMBG: " + app[2]);
                out.println("Email: " + app[3]);
                out.println("Datum volontiranja: " + app[4]);
                out.println("Smena: " + app[5]);
                out.println("Pozicija: " + app[6]);
                out.println("Status prijave: " + status);
                out.println("------------------------------------");
            }

        }
        catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    private boolean isShiftAllowed(String jmbg, String newShift,String mail) {
        if (newShift.equalsIgnoreCase("jutarnja")) {
            return true;
        }

        List<String[]> apps = getUserApplications(jmbg, mail);

        int eveningCount = 0;
        int afternoonCount = 0;

        for (String[] app : apps) {
            String shift = app[5];

            if (shift.equalsIgnoreCase("vecernja")) {
                eveningCount++;
            }

            if (shift.equalsIgnoreCase("popodnevna")) {
                afternoonCount++;
            }
        }

        if (newShift.equalsIgnoreCase("vecernja")) {
            return eveningCount < 3;
        }

        if (newShift.equalsIgnoreCase("popodnevna")) {
            return afternoonCount < 5;
        }

        return true;
    }
    
    private boolean isPositionAllowedForEdit(String jmbg, String pozicija, int index) {
        List<String[]> list = getUserApplications(jmbg, user.getEmail());
        Set<String> positions = new HashSet<>();

        for (int i = 0; i < list.size(); i++) {

            if (i == index) continue; 

            positions.add(list.get(i)[6]);
        }

        if (positions.contains(pozicija)) return true;
        return positions.size() < 2;
    }
    
}
