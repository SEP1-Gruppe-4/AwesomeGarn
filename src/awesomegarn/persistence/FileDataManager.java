package awesomegarn.persistence;

import awesomegarn.domain.Yarn;

import java.io.*;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

public class FileDataManager implements DataManager {
    private final String filePath = "data/yarn.bin";
    private DataContainer data;

    public FileDataManager() {
        data = loadData();
    }

    @Override
    public List<Yarn> getAllYarns() {
        return List.copyOf(data.getYarns());
    }

    @Override
    public void addYarn(Yarn yarn) {
        List<Yarn> updated = new ArrayList<>(data.getYarns());
        updated.add(yarn);
        saveData(new DataContainer(updated));
    }

    @Override
    public void updateYarn(Yarn original, Yarn updated) {
        List<Yarn> current = data.getYarns();
        int index = current.indexOf(original);
        if (index < 0) return;
        List<Yarn> updatedList = new ArrayList<>(current);
        updatedList.set(index, updated);
        saveData(new DataContainer(updatedList));
    }

    @Override
    public void deleteYarn(Yarn yarn) {
        List<Yarn> updated = new ArrayList<>(data.getYarns());
        if (!updated.remove(yarn)) return;
        saveData(new DataContainer(updated));
    }

    private void saveData(DataContainer data) {
        try {
            Path path = Paths.get(filePath);
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            try (ObjectOutputStream outputStream =
                     new ObjectOutputStream(
                             new FileOutputStream(filePath)
                     )
            ) {
                outputStream.writeObject(data);
                this.data = data;
            }
        }
        catch (IOException e) {
            throw new DataStorageException("Garnbeholdningen kunne ikke gemmes.", e);
        }
    }

    private DataContainer loadData() {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) return new DataContainer();
        try (ObjectInputStream inputStream = new ObjectInputStream(
                new FileInputStream(filePath))
        ) {
            return (DataContainer) inputStream.readObject();
        }
        catch (IOException | ClassNotFoundException e) {
            throw new DataStorageException("Garnbeholdningen kunne ikke indlæses.", e);
        }
    }
}
