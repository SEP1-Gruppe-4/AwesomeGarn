package awesomegarn.persistence;

import awesomegarn.domain.Yarn;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Den "kasse", der gemmes i .bin-filen: indeholder alle data, programmet skal huske.
 * Lige nu er det kun beholdningen af garn (en List<Yarn>). Yarn skal derfor være Serializable.
 */
public class DataContainer implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Yarn> yarns;
    private int nextId = 1;

    public DataContainer()
    {
        this.yarns = new ArrayList<>();
    }

    public List<Yarn> getYarns()
    {
        return new ArrayList<>(yarns);
    }

    public void addYarn(Yarn yarn)
    {
        yarn.setId(nextId);
        nextId++;
        yarns.add(yarn);
    }

    public void updateYarn(Yarn yarn)
    {
        for (int i = 0; i < yarns.size(); i++)
        {
            Yarn existing = yarns.get(i);

            if (existing.getId() == yarn.getId())
            {
                if (existing.getColor() != yarn.getColor()
                    || existing.getMaterial() != yarn.getMaterial())
                {
                    throw new IllegalArgumentException(
                        "Farve og materiale kan ikke ændres."
                    );
                }

                yarns.set(i, yarn);
                return;
            }
        }

        throw new NoSuchElementException("Garnet blev ikke fundet.");
    }

    public void deleteYarn(int id)
    {
        if (!yarns.removeIf(y -> y.getId() == id))
        {
            throw new NoSuchElementException("Garnet blev ikke fundet.");
        }
    }

    public Yarn getYarn(int id)
    {
        for (Yarn yarn : yarns)
        {
            if (yarn.getId() == id)
            {
                return yarn;
            }
        }

        throw new NoSuchElementException("Garnet blev ikke fundet.");
    }
}
