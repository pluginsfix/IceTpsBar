package pluginsfix.icetpsbar.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TpsBarSettingsTest {
    @Test
    void rejectsZeroUpdateInterval() {
        assertThatThrownBy(() -> new TpsBarSettings(
                0L,
                false,
                "TPS: {tps}",
                "PROGRESS",
                "GREEN",
                "YELLOW",
                "RED",
                "&#55FF55",
                "&#FFFF00",
                "&#FB8808",
                18.0,
                15.0
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBlankTitleTemplate() {
        assertThatThrownBy(() -> new TpsBarSettings(
                20L,
                false,
                "   ",
                "PROGRESS",
                "GREEN",
                "YELLOW",
                "RED",
                "&#55FF55",
                "&#FFFF00",
                "&#FB8808",
                18.0,
                15.0
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsInvertedThresholds() {
        assertThatThrownBy(() -> new TpsBarSettings(
                20L,
                false,
                "TPS: {tps}",
                "PROGRESS",
                "GREEN",
                "YELLOW",
                "RED",
                "&#55FF55",
                "&#FFFF00",
                "&#FB8808",
                14.0,
                16.0
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsOutOfRangeGoodThreshold() {
        assertThatThrownBy(() -> new TpsBarSettings(
                20L,
                false,
                "TPS: {tps}",
                "PROGRESS",
                "GREEN",
                "YELLOW",
                "RED",
                "&#55FF55",
                "&#FFFF00",
                "&#FB8808",
                21.0,
                15.0
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
