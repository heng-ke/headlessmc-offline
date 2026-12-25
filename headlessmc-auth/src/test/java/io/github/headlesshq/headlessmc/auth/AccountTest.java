package io.github.headlesshq.headlessmc.auth;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class AccountTest {
    @Test
    public void offlineAccountUsesNameAndOfflineProvider() {
        Account account = Account.offlineAccount("Steve");
        assertEquals(AuthProvider.OFFLINE, account.getProvider());
        assertEquals("Steve", account.getName());
        assertEquals(Account.TYPE_MSA, account.getType());
        assertEquals("", account.getToken());
        assertEquals("", account.getXuid());
    }

    @Test
    public void offlineAccountUuidIsStableForSameName() {
        assertEquals(
            Account.offlineAccount("Steve").getUuid(),
            Account.offlineAccount("Steve").getUuid()
        );
        assertNotEquals(
            Account.offlineAccount("Steve").getUuid(),
            Account.offlineAccount("Alex").getUuid()
        );
    }

    @Test
    public void offlineAccountUuidMatchesVanillaOfflineAlgorithm() {
        String expected = UUID.nameUUIDFromBytes(
            "OfflinePlayer:Steve".getBytes(StandardCharsets.UTF_8)
        ).toString();
        assertEquals(expected, Account.offlineAccount("Steve").getUuid());
    }

    @Test
    public void defaultOfflineAccountIsUnchanged() {
        Account account = Account.defaultOfflineAccount();
        assertEquals("Offline", account.getName());
        assertEquals("22689332a7fd41919600b0fe1135ee34", account.getUuid());
    }
}
