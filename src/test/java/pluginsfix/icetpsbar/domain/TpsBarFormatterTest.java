package pluginsfix.icetpsbar.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class TpsBarFormatterTest {
    private static final TpsBarSettings DEFAULT_SETTINGS = new TpsBarSettings(
            20L,
            false,
            "TPS: {tps_color}{tps} | {tps_5m} | {tps_15m} | MSPT: {mspt} | RAM: {ram_used}/{ram_max} ({ram_percent}%) | {online}/{max_players}",
            "PROGRESS",
            "GREEN",
            "YELLOW",
            "RED",
            "&#55FF55",
            "&#FFFF00",
            "&#FB8808",
            18.0,
            15.0
    );

    private final TpsBarFormatter formatter = new TpsBarFormatter();

    @Test
    void evaluateStatusReturnsGoodWhenAtOrAboveGoodThreshold() {
        assertThat(formatter.evaluateStatus(20.0, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.GOOD);
        assertThat(formatter.evaluateStatus(18.0, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.GOOD);
    }

    @Test
    void evaluateStatusReturnsMediumBetweenThresholds() {
        assertThat(formatter.evaluateStatus(17.99, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.MEDIUM);
        assertThat(formatter.evaluateStatus(15.0, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.MEDIUM);
    }

    @Test
    void evaluateStatusReturnsLowBelowMediumThreshold() {
        assertThat(formatter.evaluateStatus(14.99, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.LOW);
        assertThat(formatter.evaluateStatus(0.0, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.LOW);
    }

    @Test
    void evaluateStatusHandlesNaNAndNegativeTpsAsLow() {
        assertThat(formatter.evaluateStatus(Double.NaN, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.LOW);
        assertThat(formatter.evaluateStatus(Double.POSITIVE_INFINITY, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.LOW);
        assertThat(formatter.evaluateStatus(-5.0, DEFAULT_SETTINGS)).isEqualTo(TpsStatus.LOW);
    }

    @Test
    void calculateProgressClampsBetweenZeroAndOne() {
        assertThat(formatter.calculateProgress(20.0)).isCloseTo(1.0f, within(0.0001f));
        assertThat(formatter.calculateProgress(25.0)).isCloseTo(1.0f, within(0.0001f));
        assertThat(formatter.calculateProgress(10.0)).isCloseTo(0.5f, within(0.0001f));
        assertThat(formatter.calculateProgress(0.0)).isCloseTo(0.0f, within(0.0001f));
        assertThat(formatter.calculateProgress(-1.0)).isCloseTo(0.0f, within(0.0001f));
        assertThat(formatter.calculateProgress(Double.NaN)).isCloseTo(0.0f, within(0.0001f));
    }

    @Test
    void formatTitleReplacesAllPlaceholdersAndFormatsDecimals() {
        ServerMetricsSnapshot snapshot = new ServerMetricsSnapshot(
                19.956,
                19.8,
                19.5,
                12.34,
                2048L,
                4096L,
                15,
                100
        );

        String formatted = formatter.formatTitle(snapshot, DEFAULT_SETTINGS);

        assertThat(formatted).isEqualTo(
                "TPS: &#55FF5519.96 | 19.80 | 19.50 | MSPT: 12.3 | RAM: 2048/4096 (50%) | 15/100"
        );
    }

    @Test
    void formatTitleHandlesZeroMaxMemoryWithoutDivisionByZero() {
        ServerMetricsSnapshot snapshot = new ServerMetricsSnapshot(
                14.0,
                14.0,
                14.0,
                65.2,
                512L,
                0L,
                0,
                50
        );

        String formatted = formatter.formatTitle(snapshot, DEFAULT_SETTINGS);

        assertThat(formatted).isEqualTo(
                "TPS: &#FB880814.00 | 14.00 | 14.00 | MSPT: 65.2 | RAM: 512/0 (0%) | 0/50"
        );
    }
}
