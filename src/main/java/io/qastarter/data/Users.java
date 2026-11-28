package io.qastarter.data;

import io.qastarter.config.Config;

/**
 * Test accounts. Usernames are config, the password is resolved through Config so CI can inject
 * it from a secret (TEST_PASSWORD env var) instead of a committed file.
 */
public final class Users {

    private Users() {
    }

    public static String standard() {
        return Config.get("user.standard");
    }

    public static String lockedOut() {
        return Config.get("user.locked");
    }

    public static String password() {
        return Config.get("test.password");
    }
}
