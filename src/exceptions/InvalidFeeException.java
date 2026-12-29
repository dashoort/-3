package exceptions;

public class InvalidFeeException extends Exception {
    private static final long serialVersionUID = 1L;

    private final int invalidFee;

    public InvalidFeeException(int invalidFee, String message) {
        super(message);
        this.invalidFee = invalidFee;
    }

    @Override
    public String getMessage() {
        return super.getMessage() + " (переданное значение: " + invalidFee + ")";
    }

}
