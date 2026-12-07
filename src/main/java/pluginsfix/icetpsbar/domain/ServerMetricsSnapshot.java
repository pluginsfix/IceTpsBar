package pluginsfix.icetpsbar.domain;

public record ServerMetricsSnapshot(
        double tps1m,
        double tps5m,
        double tps15m,
        double mspt,
        long usedMemoryMb,
        long maxMemoryMb,
        int onlinePlayers,
        int maxPlayers
) {
    public ServerMetricsSnapshot {
        tps1m = sanitizeTps(tps1m);
        tps5m = sanitizeTps(tps5m);
        tps15m = sanitizeTps(tps15m);
        mspt = sanitizeNonNegative(mspt);
        usedMemoryMb = Math.max(0L, usedMemoryMb);
        maxMemoryMb = Math.max(0L, maxMemoryMb);
        onlinePlayers = Math.max(0, onlinePlayers);
        maxPlayers = Math.max(0, maxPlayers);
    }

    private static double sanitizeTps(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.0;
        }
        return Math.clamp(value, 0.0, 20.0);
    }

    private static double sanitizeNonNegative(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, value);
    }
}
