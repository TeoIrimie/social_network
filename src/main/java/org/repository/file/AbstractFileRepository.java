package org.repository.file;

import org.domain.Entity;
import org.domain.validators.RepositoryException;
import org.domain.validators.Validator;
import org.repository.InMemoryRepository;

import java.io.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Repository care pastreaza entitatile in memorie si intr-un fisier text.
 */

/**
 *
 * @param <ID>
 * @param <E>
 */
public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {

    private final String fileName;

    public AbstractFileRepository(Validator<E> validator, String fileName) {
        super(validator);

        this.fileName = fileName;
        loadData();
    }



    /**
     * Extracts an entity from a formatted string line.
     * @param line the string line read from the file
     * @return the parsed entity of type E
     */
//text-obi
    protected abstract E extractEntity(String line);

    /**
     * Creates a formated string representation of an entity.
     * @param entity the entity to be formatted
     * @return the formated string line
     */
    //obi-text
    protected abstract String createEntityAsString(E entity);

    private void loadData() {
        Path path = Paths.get(fileName);//java nio- calea fizica catre fisier pe disc
        try {
            // Citim toate liniile fisierului intr-o lista folosind Java NIO
            List<String> lines = Files.readAllLines(path);
            //lista de stringur ; deschide ia tot si inchide


            // instream pt a raporta linia corupta; foreach...-executa codul de mai jos pt fiecare index
            IntStream.range(0, lines.size()).forEach(i -> {
                String line = lines.get(i);//extrage linia de la indexul
                if (!line.isBlank()) {
                    try {
                        E entity = extractEntity(line);
                        super.save(entity); // Salvam doar in memoria RAM la incarcare
                    } catch (Exception e) {
                        System.out.println("Linia " + (i + 1) + " din " + fileName + " este ignorata. Motiv: " + e.getMessage());
                    }//////
                }
            });
        } catch (NoSuchFileException e) {
            System.out.println("Fisierul " + fileName + " nu exista; repository gol.");
        } catch (IOException e) {
            throw new RepositoryException("Eroare fatala la citirea fisierului " + fileName, e);
        }
    }

    private void writeToFile() {
        Path path = Paths.get(fileName);
        try {
            // Transformam entitatile din RAM
            List<String> lines = stream()//apel metoda default din repository
                    .map(this::createEntityAsString)//entity -> string + referinta la metoda
                    .toList();//toate stringurile intro lista

            // scriem tot dintrun sut
            Files.write(path, lines);
        } catch (IOException e) {
            throw new RepositoryException("Eroare fatala la scriere in fisier " + fileName, e);
        }
    }





//    private void loadData() {
//        //trywthresch- pt 100% inchidere a fisier
//        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
//            String line;
//            int lineNumber=0;//unde e problema
//
//            while ((line = reader.readLine()) != null) {
//                lineNumber++;
//
//
//
//                try {
//                    E entity = extractEntity(line);//vezi entitatea repo
//                    super.save(entity);//save ram a clasei parinte inmemrepo
//                }  catch (domain.validators.ValidationException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
//                System.err.println("Linia " + lineNumber + " din " + fileName + " este ignorata. Motiv: " + e.getMessage());
//
//                }
//            }
//        } catch (FileNotFoundException e) {
//            System.out.println("Fisierul " + fileName + " nu exista; repository gol.");
//        } catch (IOException e) {throw new RepositoryException("Eroare fatala la citirea fisierului " + fileName, e);}
//    }
//
//    private void writeToFile() {                            //daca nu am fil creeaza
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {//btw sterge tot ce era vechi
//            for (E entity : findAll()) {//preia toate entitatiile din ram
//                writer.write(createEntityAsString(entity));// stocheaza textu care provine din object
//
//
//                writer.newLine();
//            }
//        } catch (IOException e) {
//            throw new RepositoryException("Eroare fatala la scriere in fisier " + fileName, e);
//        }
//    }


    @Override
    public E save(E entity) {

         E result = super.save(entity);//save si validare in ram
        if (result == null) writeToFile();//ram succes->  file
        return result;
    }

    @Override
    public E delete(ID id) {
        E result = super.delete(id);

        if (result != null) writeToFile();
        return result;
    }

    @Override
    public E update(E entity) {

        E result = super.update(entity);
        if (result == null) writeToFile();
        return result;
    }
}