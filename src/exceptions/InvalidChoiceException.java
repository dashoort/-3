package exceptions;

public class InvalidChoiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InvalidChoiceException (String message) {
        super(message);
    }

    @Override
    public String getMessage() {
        return "Некорректный выбор: " + super.getMessage();
    }
}
