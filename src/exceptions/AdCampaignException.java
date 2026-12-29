package exceptions;

public class AdCampaignException extends Exception {
    private static final long serialVersionUID = 1L;

    public AdCampaignException(String message) {
        super(message);
    }

    @Override
    public String getMessage() {
        return "Ошибка рекламной кампании: " + super.getMessage();
    }
}
