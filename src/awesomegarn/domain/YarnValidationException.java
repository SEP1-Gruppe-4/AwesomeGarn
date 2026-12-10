package awesomegarn.domain;

/**
 * Fejl, der opstår, når et garns data ikke overholder valideringsreglerne.
 * Fejlen indeholder det felt, som skal rettes.
 */
public class YarnValidationException extends RuntimeException
{
  /** Felter på et garn, som kan være årsag til en valideringsfejl. */
  public enum Field {
    /** Farven mangler eller er ugyldig. */
    COLOR,
    /** Det primære materiale mangler eller er ugyldigt. */
    MATERIAL,
    /** Vægten er ugyldig. */
    WEIGHT,
    /** Antallet af nøgler er ugyldigt. */
    SKEINS,
    /** Den anbefalede pindetykkelse er ugyldig. */
    NEEDLE,
    /** Fibersammensætningen er ugyldig. */
    FIBER_COMPOSITION
  }

  private final Field field;

  /**
   * Opretter en valideringsfejl knyttet til et bestemt felt.
   *
   * @param field feltet, som fejlen vedrører
   * @param message forklaring på valideringsfejlen
   */
  public YarnValidationException(Field field, String message) {
    super(message);
    this.field = field;
  }

  /**
   * Henter feltet, der udløste valideringsfejlen.
   *
   * @return feltet, som udløste valideringsfejlen
   */
  public Field getField()
  {
    return field;
  }
}
