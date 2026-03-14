package repository;

import domain.Entity;
import exceptions.RepositoryException;

import java.io.*;


public class TextFileRepository <T extends Entity> extends InMemoryRepository<T>
{
    private final String filename;
    private final Factory<T> factory;

    public TextFileRepository(String filename, Factory<T> factory)
    {
        this.filename = filename;
        this.factory = factory;
        loadFromFile();

    }

    //citeste toate liniile din fisier si le incarca in memorie.
    protected void loadFromFile(){
        //curatam mai intai ce era in memorie
        super.clear();

        File file=new File(filename);
        if(!file.exists()){

            System.out.println("NU EXISTA fisierul, pornesc cu repo gol.");
            return;
        }

        try(BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            while((line= br.readLine()) != null){
                line=line.trim();
                if (line.isEmpty()) continue;  // sărim peste linii goale

                T entity = factory.fromLine(line);
                if(entity!=null){
                    super.addElement(entity); //folosim super ca să NU salvăm în fișier la fiecare add
                }
            }
        } catch(IOException e) {
            throw new RepositoryException("Eroare la citirea din fisierul" + filename, e);
            }
        }

    private void saveToFile(){
        try(PrintWriter pw = new PrintWriter(new FileWriter(filename))){
            for(T entity : getAll()){
                pw.println(factory.toLine(entity));
//                pw.println("4");
            }
        }catch (IOException e){
            throw new RepositoryException("Eroare la citirea din fisierul" + filename, e);
        }

    }

    //=== suprascriem operatiile care modifica datele ===

    @Override
    public void addElement(T e) {
        super.addElement(e);   // verificări de ID etc.
        saveToFile();          // după ce am modificat în memorie, scriem și în fișier
    }

    @Override
    public void updateElement(T e) {
        super.updateElement(e);
        saveToFile();
    }

    @Override
    public void deleteElement(int id) {
        super.deleteElement(id);
        saveToFile();
    }

    @Override
    public void clear() {
        super.clear();
        saveToFile();   // golim și fișierul
    }

}

