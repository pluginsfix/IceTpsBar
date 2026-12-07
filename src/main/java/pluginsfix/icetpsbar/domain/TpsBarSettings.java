package pluginsfix.icetpsbar.domain;

import java.util.Objects;

public record TpsBarSettings(
        long updateIntervalTicks,
        boolean autoEnableOnJoin,
        String titleTemplate,
        String overlayName,
        String goodBarColorName,
        String mediumBarColorName,
        String lowBarColorName,
        String goodTextColor,
        String mediumTextColor,
        String lowTextColor,
        double goodThreshold,
        double mediumThreshold
) {
    public TpsBarSettings {
        if (updateIntervalTicks < 1L) {
            throw new IllegalArgumentException("update-interval-ticks must be >= 1");
        }
        Objects.requireNonNull(titleTemplate, "titleTemplate must not be null");
        if (titleTemplate.isBlank()) {
            throw new IllegalArgumentException("bossbar.title must not be blank");
        }
        Objects.requireNonNull(overlayName, "overlayName must not be null");
        Objects.requireNonNull(goodBarColorName, "goodBarColorName must not be null");
        Objects.requireNonNull(mediumBarColorName, "mediumBarColorName must not be null");
        Objects.requireNonNull(lowBarColorName, "lowBarColorName must not be null");
        Objects.requireNonNull(goodTextColor, "goodTextColor must not be null");
        Objects.requireNonNull(mediumTextColor, "mediumTextColor must not be null");
        Objects.requireNonNull(lowTextColor, "lowTextColor must not be null");
        if (Double.isNaN(goodThreshold) || Double.isNaN(mediumThreshold)) {
            throw new IllegalArgumentException("TPS thresholds must not be NaN");
        }
        if (mediumThreshold < 0.0 || goodThreshold > 20.0 || goodThreshold < mediumThreshold) {
            throw new IllegalArgumentException("Invalid TPS thresholds: 0 <= medium <= good <= 20");
        }
    }
}
