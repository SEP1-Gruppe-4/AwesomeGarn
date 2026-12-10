package awesomegarn.domain;

public class YarnValidationException extends RuntimeException
{
  public enum Field {
    COLOR,
    MATERIAL,
    WEIGHT,
    SKEINS,
    NEEDLE,
    FIBER_COMPOSITION
  }

  private final Field field;

  public YarnValidationException(Field field, String message) {
    super(message);
    this.field = field;
  }

  public Field getField()
  {
    return field;
  }
}
