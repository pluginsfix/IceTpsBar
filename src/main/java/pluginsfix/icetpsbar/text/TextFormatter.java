package pluginsfix.icetpsbar.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class TextFormatter {
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexCharacter('#')
            .build();

    private TextFormatter() {
    }

    public static Component parse(String rawText) {
        if (rawText == null || rawText.isEmpty()) {
            return Component.empty();
        }
        return SERIALIZER.deserialize(rawText)
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}
