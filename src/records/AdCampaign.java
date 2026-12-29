package records;

import enums.AdChannel;

public record AdCampaign (
        String slogan,
        AdChannel channel,
        int hypePower,
        boolean uselessProduct

) {
}
