package awesomegarn.persistence;

import awesomegarn.domain.Yarn;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Persistenslag, der læser og gemmer beholdningen som serialiserede data i {@code data.bin}.
 * Hver ændring indlæser den aktuelle beholdning og gemmer den igen.
 */
public class FileDataManager implements DataManager {
    private final String filePath = "data.bin"; // TODO? - update file location (fx "data/yarn.bin")

    /**
     * Opretter datafilen med en tom beholdning, hvis filen ikke allerede findes.
     */
    public FileDataManager() {
        if (!Files.exists(Paths.get(filePath)))
        {
            saveData(new DataContainer());
        }
    }

    /**
     * Serialiserer og gemmer den angivne beholdning i datafilen.
     *
     * @param data beholdningen, der skal gemmes
     * @throws DataStorageException hvis beholdningen ikke kan gemmes
     */
    private void saveData(DataContainer data) {
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(filePath)))
        {
            outputStream.writeObject(data);
        }
        catch (IOException e) {
            throw new DataStorageException("Kunne ikke indlæse data: " + e.getMessage(), e);
        }
    }

    /**
     * Indlæser og deserialiserer beholdningen fra datafilen.
     *
     * @return den indlæste beholdning
     * @throws DataStorageException hvis filen ikke kan læses eller indeholder data i et ukendt format
     */
    private DataContainer loadData() {
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(filePath)))
        {
            return (DataContainer) inputStream.readObject();
        }
        catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new DataStorageException(
                "Kunne ikke indlæse data: " + e.getMessage(), e);
        }
    }

    /**
     * Tilføjer garnet til beholdningen og gemmer ændringen i datafilen.
     *
     * @param yarn garnet, der skal tilføjes
     * @throws DataStorageException hvis beholdningen ikke kan indlæses eller gemmes
     */
    @Override
    public void addYarn(Yarn yarn) {
        DataContainer data = loadData();
        data.addYarn(yarn);
        saveData(data);
    }

    /**
     * Opdaterer garnet med samme id og gemmer ændringen i datafilen.
     *
     * @param yarn garnet med de opdaterede oplysninger
     * @throws DataStorageException hvis beholdningen ikke kan indlæses eller gemmes
     * @throws java.util.NoSuchElementException hvis garnet ikke findes
     * @throws IllegalArgumentException hvis garnets farve eller materiale forsøges ændret
     */
    @Override
    public void updateYarn(Yarn yarn) {
        DataContainer data = loadData();
        data.updateYarn(yarn);
        saveData(data);
    }

    /**
     * Sletter garnet med det angivne id og gemmer ændringen i datafilen.
     *
     * @param id id'et på garnet, der skal slettes
     * @throws DataStorageException hvis beholdningen ikke kan indlæses eller gemmes
     * @throws java.util.NoSuchElementException hvis garnet ikke findes
     */
    @Override
    public void deleteYarn(int id) {
        DataContainer data = loadData();
        data.deleteYarn(id);
        saveData(data);
    }

    /**
     * Finder garnet med det angivne id.
     *
     * @param id id'et på garnet, der skal findes
     * @return garnet med det angivne id
     * @throws DataStorageException hvis beholdningen ikke kan indlæses
     * @throws java.util.NoSuchElementException hvis garnet ikke findes
     */
    @Override public Yarn getYarn(int id)
    {
        DataContainer data = loadData();
        return data.getYarn(id);
    }

    /**
     * Henter alle garn fra beholdningen.
     *
     * @return en liste med alle garn
     * @throws DataStorageException hvis beholdningen ikke kan indlæses
     */
    @Override
    public List<Yarn> getAllYarns() {
        DataContainer data = loadData();
        return data.getYarns();
    }

}
