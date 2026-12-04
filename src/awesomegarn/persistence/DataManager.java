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

    void addYarn(Yarn yarn);
    //void updateYarn(Yarn original, Yarn updated);
    void updateYarn(Yarn yarn);
    void deleteYarn(int id);
    Yarn getYarn(int id);
    List<Yarn> getAllYarns();

    // TODO: check updateYarn(a,b) against other code. Follows class diagram but not learning path
}
