package io.github.headlesshq.headlessmc.auth;

import lombok.Data;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Data
public class Account implements Comparable<Account> {
    private static final String OFFLINE_UUID = "22689332a7fd41919600b0fe1135ee34";
    private static final String OFFLINE_UUID_PREFIX = "OfflinePlayer:";
    public static final long SCHEMA_VERSION = 0L;
    public static final String TYPE_MSA = "msa";
    public static final String TYPE_LEGACY = "legacy";

    private final String provider;
    private final String name;
    private final String uuid;
    private final String token; // TODO: make Secret?!
    private final String type;
    private final String xuid;

    @Override
    public int compareTo(Account o) {
        return String.CASE_INSENSITIVE_ORDER.compare(getName(), o.getName());
    }

    public static Account defaultOfflineAccount() {
        return new Account(
            AuthProvider.OFFLINE,
            "Offline",
            OFFLINE_UUID,
            "",
            TYPE_MSA,
            ""
        );
    }

    /**
     * Creates an offline account for the given player name. The UUID is derived from the name
     * with the same algorithm used by PCL/HMCL and the vanilla offline mode, so the same name
     * always maps to the same UUID.
     */
    public static Account offlineAccount(String name) {
        String uuid = UUID.nameUUIDFromBytes(
            (OFFLINE_UUID_PREFIX + name).getBytes(StandardCharsets.UTF_8)
        ).toString();
        return new Account(AuthProvider.OFFLINE, name, uuid, "", TYPE_MSA, "");
    }

}
