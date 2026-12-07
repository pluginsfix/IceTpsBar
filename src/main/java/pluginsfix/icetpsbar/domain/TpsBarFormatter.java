package pluginsfix.icetpsbar.domain;

import java.util.Locale;

public final class TpsBarFormatter {
    private static final double MAX_TPS = 20.0;

    public TpsStatus evaluateStatus(double tps, TpsBarSettings settings) {
        double sanitized = Double.isNaN(tps) || Double.isInfinite(tps) ? 0.0 : Math.clamp(tps, 0.0, MAX_TPS);
        if (sanitized >= settings.goodThreshold()) {
            return TpsStatus.GOOD;
        }
        if (sanitized >= settings.mediumThreshold()) {
            return TpsStatus.MEDIUM;
        }
        return TpsStatus.LOW;
    }

    public float calculateProgress(double tps) {
        if (Double.isNaN(tps) || Double.isInfinite(tps) || tps <= 0.0) {
            return 0.0f;
        }
        return (float) Math.clamp(tps / MAX_TPS, 0.0, 1.0);
    }

    public String selectTextColor(TpsStatus status, TpsBarSettings settings) {
        return switch (status) {
            case GOOD -> settings.goodTextColor();
            case MEDIUM -> settings.mediumTextColor();
            case LOW -> settings.lowTextColor();
        };
    }

    public String selectBarColorName(TpsStatus status, TpsBarSettings settings) {
        return switch (status) {
            case GOOD -> settings.goodBarColorName();
            case MEDIUM -> settings.mediumBarColorName();
            case LOW -> settings.lowBarColorName();
        };
    }

    public String formatTitle(ServerMetricsSnapshot snapshot, TpsBarSettings settings) {
        TpsStatus status = evaluateStatus(snapshot.tps1m(), settings);
        String tpsColor = selectTextColor(status, settings);
        double ramPercent = snapshot.maxMemoryMb() > 0L
                ? Math.clamp((snapshot.usedMemoryMb() * 100.0) / snapshot.maxMemoryMb(), 0.0, 100.0)
                : 0.0;

        String tps1mFormatted = formatTwoDecimals(snapshot.tps1m());
        return settings.titleTemplate()
                .replace("{tps_color}", tpsColor)
                .replace("{tps}", tps1mFormatted)
                .replace("{tps_1m}", tps1mFormatted)
                .replace("{tps_5m}", formatTwoDecimals(snapshot.tps5m()))
                .replace("{tps_15m}", formatTwoDecimals(snapshot.tps15m()))
                .replace("{mspt}", formatOneDecimal(snapshot.mspt()))
                .replace("{ram_used}", Long.toString(snapshot.usedMemoryMb()))
                .replace("{ram_max}", Long.toString(snapshot.maxMemoryMb()))
                .replace("{ram_percent}", String.format(Locale.US, "%.0f", ramPercent))
                .replace("{online}", Integer.toString(snapshot.onlinePlayers()))
                .replace("{max_players}", Integer.toString(snapshot.maxPlayers()));
    }

    private static String formatTwoDecimals(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static String formatOneDecimal(double value) {
        return String.format(Locale.US, "%.1f", value);
    }
}
