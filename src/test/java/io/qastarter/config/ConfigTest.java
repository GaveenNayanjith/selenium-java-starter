package io.qastarter.config;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ConfigTest {

    @Test(groups = "unit")
    public void systemPropertyOverridesFileValue() {
        String key = "wait.explicit.seconds";
        String previous = System.getProperty(key);
        try {
            System.setProperty(key, "42");
            assertThat(Config.getInt(key)).isEqualTo(42);
        } finally {
            if (previous == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, previous);
            }
        }
    }

    @Test(groups = "unit")
    public void missingRequiredKeyFailsWithActionableMessage() {
        assertThatThrownBy(() -> Config.get("does.not.exist"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DOES_NOT_EXIST");
    }

    @Test(groups = "unit")
    public void unknownBrowserIsRejected() {
        assertThatThrownBy(() -> BrowserType.from("netscape"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("chrome, firefox, edge");
    }
}
