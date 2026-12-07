package pluginsfix.icetpsbar.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextFormatterTest {
    @Test
    void parsesHexAndLegacyColorsWithoutItalic() {
        Component parsed = TextFormatter.parse("&#FFFF00◆ &fTPS: &#55FF5520.00");

        assertThat(parsed.decoration(TextDecoration.ITALIC)).isEqualTo(TextDecoration.State.FALSE);
    }

    @Test
    void returnsEmptyComponentForNullOrEmptyInput() {
        assertThat(TextFormatter.parse(null)).isEqualTo(Component.empty());
        assertThat(TextFormatter.parse("")).isEqualTo(Component.empty());
    }
}
