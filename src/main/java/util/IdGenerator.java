package util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class IdGenerator {
    private final Path file; //fisierul unde se salveaza ultimul id
    private int current; //tine minte ultimul id generat

    public IdGenerator(String fileName) {
        file = Paths.get(fileName); //Dacă fișierul există → citește ultima valoare.
        current = readLastOrDefault(99); //Dacă fișierul nu există → pornește de la 99, ca următorul ID să fie 100.
    }

    private int readLastOrDefault(int def) {
        try {
            if (Files.exists(file))
                return Integer.parseInt(Files.readString(file).trim());
        } catch (Exception ignored) {}
        return def;
    }
    //Dacă fișierul e valid → întoarce numărul din el.
    //
    //Dacă nu → folosește valoarea 99.

    private void persist() {
        try { Files.writeString(file, String.valueOf(current)); } catch (Exception ignored) {}
    }
    //De fiecare dată când generăm un ID nou → îl salvăm în fișier.


    public synchronized int next() {
        current += 1;
        persist();
        return current;
    }
}
