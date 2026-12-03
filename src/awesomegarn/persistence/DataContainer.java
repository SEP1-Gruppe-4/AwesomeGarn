package awesomegarn.persistence;

import awesomegarn.domain.Yarn;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Den "kasse", der gemmes i .bin-filen: indeholder alle data, programmet skal huske.
 * Lige nu er det kun beholdningen af garn (en List<Yarn>). Yarn skal derfor være Serializable.
 */
public class DataContainer implements Serializable {
    //private static final long serialVersionUID = 1L;
    private List<Yarn> yarns;

    public DataContainer()
    {
        this.yarns = new ArrayList<>();
    }

    public List<Yarn> getYarns()
    {
        return yarns;
    }

    public void addYarn(Yarn yarn)
    {
        yarns.add(yarn);
    }
}
