package awesomegarn.persistence;

import awesomegarn.domain.Yarn;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class FileDataManager implements DataManager {
    private final String filePath = "data.bin"; // TODO? - update file location (fx "data/yarn.bin")

    public FileDataManager() {
        if (!Files.exists(Paths.get(filePath)))
        {
            saveData(new DataContainer());
        }
    }

    private void saveData(DataContainer data) {
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(filePath)))
        {
            outputStream.writeObject(data);
        }
        catch (IOException e) {
            throw new DataStorageException("Failed to save data: " + e.getMessage(), e);
        }
    }

    private DataContainer loadData() {
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(filePath)))
        {
            return (DataContainer) inputStream.readObject();
        }
        catch (IOException | ClassNotFoundException e) {
            throw new DataStorageException("Failed to load data: " + e.getMessage(), e);
        }
    }

    @Override
    public void addYarn(Yarn yarn) {
        DataContainer data = loadData();
        int maxId = 0;
        for (Yarn y : data.getYarns())
        {
            if (y.getId() > maxId) {
                maxId = y.getId();
            }
        }
        yarn.setId(maxId + 1);
        data.addYarn(yarn);
        saveData(data);
    }

    @Override
    public void updateYarn(Yarn yarn) {
        deleteYarn(yarn.getId());
        DataContainer data = loadData();
        data.addYarn(yarn);
        saveData(data);
    }

    @Override
    public void deleteYarn(int id) {
        DataContainer data = loadData();
        data.getYarns().removeIf(y -> y.getId() == id);
        saveData(data);
    }

    @Override public Yarn getYarn(int id)
    {
        DataContainer data = loadData();
        for (Yarn yarn : data.getYarns())
        {
            if (yarn.getId() == id)
            {
                return yarn;
            }
        }
        return null;
    }

    @Override
    public List<Yarn> getAllYarns() {
        DataContainer data = loadData();
        return data.getYarns();
    }

}
