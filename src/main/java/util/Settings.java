package util;

import java.io.InputStream;
import java.util.Properties;


public class Settings
{
   private final Properties properties = new Properties();

//   public Settings(String filename){
//       try(FileInputStream fis = new FileInputStream(filename)){
//           properties.load(fis);
//       }catch(IOException e){
//           //daca nu gasim fisierul, oprim aplicatia cu mesaj clas
//           throw new RuntimeException("Nu pot citi fisierul de setari:" + filename,e);
//       }
//   }

    public Settings(String filename) throws Exception {
        // caută fișierul în src/main/resources
        InputStream in = getClass().getClassLoader().getResourceAsStream(filename);
        if (in == null) {
            throw new RuntimeException("Nu am găsit fișierul de settings: " + filename);
        }
        properties.load(in);
    }

   public String getRepositoryType(){
       //daca nu e setat, default = memory
       return properties.getProperty("Repository","memory").trim();
   }

   public String getProductsFile(){
       return properties.getProperty("Products","produse.txt" ).trim();
   }

    public String getOrdersFile() {
        return properties.getProperty("Orders", "comenzi.txt").trim();
    }

    public String getOrdersBinaryFile() {
        return properties.getProperty("Orders", "comenzi.bin").trim();
    }

    public String getDbUrl() {
       return properties.getProperty("DbUrl","jdbc:sqlite:shop.db").trim();
    }

    public String getStartMode() {
        // daca nu e setat, default = gui
        return properties.getProperty("StartMode", "gui").trim();
    }
}
