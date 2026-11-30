package awesomegarn.presentation.core;

import java.util.List;

/** Resultatet af en validering: en liste af fejl (felt + besked). */
public class ValidationResult {

    public enum Field { COLOR, MATERIAL, WEIGHT, SKEINS, NEEDLE, FIBER_COMPOSITION }

    public static class FieldError {
        private final Field field;
        private final String message;

        public FieldError(Field field, String message) {
            this.field = field;
            this.message = message;
        }

        public Field getField() { return field; }
        public String getMessage() { return message; }
    }

    private final List<FieldError> errors = new java.util.ArrayList<>();

    public void add(Field field, String message) {
        errors.add(new FieldError(field, message));
    }

    public boolean isValid() { return errors.isEmpty(); }

    public List<FieldError> getErrors() { return List.copyOf(errors); }
}
