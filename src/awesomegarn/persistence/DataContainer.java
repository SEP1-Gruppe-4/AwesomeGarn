package awesomegarn.persistence;

import awesomegarn.domain.Yarn;
import java.io.Serializable;

/**
 * Den "kasse", der gemmes i .bin-filen: indeholder alle data, programmet skal huske.
 * Lige nu er det kun beholdningen af garn (en List<Yarn>). Yarn skal derfor være Serializable.
 */
public class DataContainer implements Serializable {
    private static final long serialVersionUID = 1L;
    private final java.util.List<Yarn> yarns;

    public DataContainer() {
        this(new java.util.ArrayList<>());
    }

    public DataContainer(java.util.List<Yarn> yarns) {
        this.yarns = yarns;
    }

    public java.util.List<Yarn> getYarns() {
        return yarns;
    }
}
