package awesomegarn.presentation.core;

/** Markerer controllere, der kan modtage et objekt efter indlæsning fra FXML. */
public interface AcceptsObjectArgument {

    /** Modtager argumentet, som controlleren skal bruge til at konfigurere sin visning. */
    public void setArgument(Object argument);
}
