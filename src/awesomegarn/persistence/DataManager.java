package awesomegarn.persistence;

import awesomegarn.domain.Yarn;

import java.util.List;

/**
 * Eneste indgang til beholdningen. Controllerne kender kun dette interface (ikke FileDataManager).
 * Alle ændringer gemmes straks (IFK-5). Kan dataene ikke læses eller gemmes, kastes DataStorageException,
 * og beholdningen skal da stå uændret.
 */
public interface DataManager {
    // Følger CRUD:

    /**
     * Tilføjer garn til beholdningen.
     *
     * @param yarn garnet, der skal tilføjes
     * @throws DataStorageException hvis beholdningen ikke kan indlæses eller gemmes
     */
    void addYarn(Yarn yarn);

    /**
     * Opdaterer oplysningerne for garnet med samme id.
     *
     * @param yarn garnet med de opdaterede oplysninger
     * @throws DataStorageException hvis beholdningen ikke kan indlæses eller gemmes
     * @throws java.util.NoSuchElementException hvis garnet ikke findes
     * @throws IllegalArgumentException hvis garnets farve eller materiale forsøges ændret
     */
    void updateYarn(Yarn yarn);

    /**
     * Sletter garnet med det angivne id.
     *
     * @param id id'et på garnet, der skal slettes
     * @throws DataStorageException hvis beholdningen ikke kan indlæses eller gemmes
     * @throws java.util.NoSuchElementException hvis garnet ikke findes
     */
    void deleteYarn(int id);

    /**
     * Finder garnet med det angivne id.
     *
     * @param id id'et på garnet, der skal findes
     * @return garnet med det angivne id
     * @throws DataStorageException hvis beholdningen ikke kan indlæses
     * @throws java.util.NoSuchElementException hvis garnet ikke findes
     */
    Yarn getYarn(int id);

    /**
     * Henter alle garn i beholdningen.
     *
     * @return en liste med alle garn
     * @throws DataStorageException hvis beholdningen ikke kan indlæses
     */
    List<Yarn> getAllYarns();

    // TODO: check updateYarn(a,b) against other code. Follows class diagram but not learning path
}
