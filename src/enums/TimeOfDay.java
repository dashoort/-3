package enums;

public enum TimeOfDay {
    MORNING("утро"),
    AFTERNOON("день"),
    EVENING("вечер");

    private final String displayName;

    TimeOfDay(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
