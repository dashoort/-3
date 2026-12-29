package records;

import java.util.List;

public record StoryLog(List<String> scenes, String endingTitle, String endingText) {
    public StoryLog {
        scenes = List.copyOf(scenes);
    }
}
