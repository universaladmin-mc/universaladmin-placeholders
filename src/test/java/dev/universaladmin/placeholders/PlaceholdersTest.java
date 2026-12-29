package dev.universaladmin.placeholders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.universaladmin.localization.MessageBundles;
import dev.universaladmin.network.NetworkPlayer;
import dev.universaladmin.network.NetworkServer;
import dev.universaladmin.network.NetworkService;
import dev.universaladmin.status.MaintenanceStatus;
import dev.universaladmin.status.MuteKind;
import dev.universaladmin.status.PlayerStatus;
import dev.universaladmin.status.ReportOverview;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class PlaceholdersTest {

    private static final UUID STEVE = UUID.randomUUID();
    private static final UUID ALEX = UUID.randomUUID();
    private static final UUID MOD = UUID.randomUUID();
    private static final UUID OTHER_MOD = UUID.randomUUID();

    @Test
    void playerPlaceholders() {
        Placeholders placeholders = new Placeholders(new Fake(network(false, List.of(), List.of()), true));

        assertEquals("yes", placeholders.resolve(STEVE, "vanished"));
        assertEquals("no", placeholders.resolve(ALEX, "vanished"));
        assertEquals("yes", placeholders.resolve(STEVE, "muted"));
        assertEquals("spam", placeholders.resolve(STEVE, "mute_reason"));
        assertTrue(placeholders.resolve(STEVE, "mute_remaining").matches("1h|59m 59s"), placeholders.resolve(STEVE, "mute_remaining"));
        assertEquals("permanent", placeholders.resolve(ALEX, "mute_remaining"));
        assertEquals("", placeholders.resolve(MOD, "mute_remaining"));
        assertEquals("2", placeholders.resolve(STEVE, "warnings"));
        assertEquals("7", placeholders.resolve(STEVE, "punishments"));
        assertEquals("yes", placeholders.resolve(MOD, "STAFFMODE")); // case does not matter
        assertEquals("", placeholders.resolve(null, "vanished")); // no player, e.g. a hologram
    }

    @Test
    void serverPlaceholdersLeaveVanishedPlayersOut() {
        Placeholders placeholders = new Placeholders(new Fake(network(false, List.of(), List.of()), true));

        assertEquals("2", placeholders.resolve(null, "online")); // Steve is vanished
        assertEquals("1", placeholders.resolve(null, "staff_online"));
        assertEquals("1", placeholders.resolve(null, "vanished_count"));
        assertEquals("4", placeholders.resolve(null, "open_reports"));
        assertEquals("no", placeholders.resolve(null, "maintenance"));
        assertEquals("", placeholders.resolve(null, "server"));
        assertEquals("2", placeholders.resolve(null, "network_online")); // without network mode: like "online"
        assertEquals("1", placeholders.resolve(null, "network_servers"));
        assertNull(placeholders.resolve(null, "no_such_placeholder"));
    }

    @Test
    void networkPlaceholders() {
        List<NetworkServer> servers = List.of(
                new NetworkServer("lobby", true, true, 12, 100, 20, "1.21.11", Instant.now()),
                new NetworkServer("survival", true, true, 30, 100, 19.5, "1.21.11", Instant.now()),
                new NetworkServer("event", false, false, 0, 50, 0, "?", Instant.now()));
        List<NetworkPlayer> players = List.of(
                new NetworkPlayer(STEVE, "Steve", "lobby", Instant.now()),
                new NetworkPlayer(ALEX, "Alex", "survival", Instant.now()));
        Placeholders placeholders = new Placeholders(new Fake(network(true, servers, players), true));

        assertEquals("lobby", placeholders.resolve(null, "server"));
        assertEquals("1", placeholders.resolve(null, "network_online")); // Alex is vanished on survival
        assertEquals("2", placeholders.resolve(null, "network_servers"));
        assertEquals("30", placeholders.resolve(null, "network_online_survival"));
        assertEquals("0", placeholders.resolve(null, "network_online_event"));
        assertEquals("", placeholders.resolve(null, "network_online_nowhere"));
    }

    @Test
    void emptyWhenAModuleIsOff() {
        Placeholders placeholders = new Placeholders(new Fake(network(false, List.of(), List.of()), false));

        assertEquals("", placeholders.resolve(STEVE, "vanished"));
        assertEquals("", placeholders.resolve(null, "open_reports"));
        assertEquals("3", placeholders.resolve(null, "online")); // without vanish info nobody is hidden
    }

    /** Mutes and punishments are loaded when a player joins - "no" would be a guess. */
    @Test
    void nothingIsClaimedAboutPlayersWhoAreOffline() {
        Placeholders placeholders = new Placeholders(new Fake(network(false, List.of(), List.of()), true));
        UUID offline = UUID.randomUUID();

        for (String name : List.of("muted", "chat_muted", "voice_muted", "mute_reason", "mute_remaining", "warnings", "punishments")) {
            assertEquals("", placeholders.resolve(offline, name), name);
        }
        assertEquals("no", placeholders.resolve(offline, "vanished"));
    }

    @Test
    void muteKindsAndNicks() {
        Placeholders placeholders = new Placeholders(new Fake(network(false, List.of(), List.of()), true));

        assertEquals("no", placeholders.resolve(MOD, "chat_muted"));
        assertEquals("yes", placeholders.resolve(STEVE, "chat_muted"));
        assertEquals("no", placeholders.resolve(STEVE, "voice_muted"));
        assertEquals("yes", placeholders.resolve(ALEX, "voice_muted"));
        assertEquals("yes", placeholders.resolve(ALEX, "nicked"));
        assertEquals("Notch", placeholders.resolve(ALEX, "nick"));
        assertEquals("no", placeholders.resolve(STEVE, "nicked"));
        assertEquals("", placeholders.resolve(STEVE, "nick"));
    }

    /** Alex is a moderator called Notch: his rank next to that name would give him away. */
    @Test
    void ranksOfStaffButNotUnderANick() {
        Placeholders placeholders = new Placeholders(new Fake(network(false, List.of(), List.of()), true));

        assertEquals("Moderator", placeholders.resolve(MOD, "rank"));
        assertEquals("moderator", placeholders.resolve(MOD, "rank_id"));
        assertEquals("", placeholders.resolve(ALEX, "rank"));
        assertEquals("", placeholders.resolve(ALEX, "rank_id"));
        assertEquals("", placeholders.resolve(STEVE, "rank"));
        assertEquals("", placeholders.resolve(null, "rank"));
    }

    @Test
    void everyListedPlaceholderIsAnswered() {
        for (boolean modules : List.of(true, false)) {
            Placeholders placeholders = new Placeholders(new Fake(network(false, List.of(), List.of()), modules));
            for (String name : Placeholders.ALL) {
                String params = name.replace("<server>", "lobby");
                assertNotNull(placeholders.resolve(STEVE, params), name);
                assertNotNull(placeholders.resolve(null, params), name);
            }
        }
    }

    /** A scoreboard asks once per viewer, several times a second. */
    @Test
    void theStaffIsCountedOnceASecondOrWhenSomebodyJoins() {
        Fake fake = new Fake(network(false, List.of(), List.of()), true);
        Placeholders placeholders = new Placeholders(fake);

        for (int i = 0; i < 100; i++) {
            assertEquals("1", placeholders.resolve(null, "staff_online"));
        }
        int once = fake.staffChecks.get();
        assertEquals(2, once, "the two players who are not vanished");

        fake.online.add(OTHER_MOD);
        assertEquals("2", placeholders.resolve(null, "staff_online"), "a join shows at once");

        fake.staff.remove(OTHER_MOD);
        assertEquals("2", placeholders.resolve(null, "staff_online"));
        fake.now.addAndGet(1_000_000_000L);
        assertEquals("1", placeholders.resolve(null, "staff_online"));
        assertEquals("3", placeholders.resolve(null, "online"));
    }

    @Test
    void comparesApiVersions() {
        assertEquals(0, ApiVersion.compare("1.3", "1.3"));
        assertTrue(ApiVersion.compare("1.10", "1.3") > 0);
        assertTrue(ApiVersion.compare("1.2", "1.3") < 0);
        assertTrue(ApiVersion.compare("2.0-beta", "1.9") > 0);
    }

    @Test
    void bothLanguagesHaveTheSameTexts() throws Exception {
        assertEquals(bundled("en_US").keySet(), bundled("de_DE").keySet());
    }

    private static Map<String, String> bundled(String locale) throws Exception {
        try (var in = PlaceholdersTest.class.getResourceAsStream("/lang/" + locale + ".yml")) {
            return MessageBundles.read(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static NetworkService network(boolean enabled, List<NetworkServer> servers, List<NetworkPlayer> players) {
        return (NetworkService) Proxy.newProxyInstance(PlaceholdersTest.class.getClassLoader(), new Class<?>[] {NetworkService.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "enabled" -> enabled;
                    case "serverName" -> enabled ? "lobby" : "";
                    case "servers" -> servers;
                    case "players" -> players;
                    case "vanished" -> ALEX.equals(args[0]);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private static final class Fake implements Placeholders.Environment {

        private final NetworkService network;
        private final boolean modules;
        private final List<UUID> online = new ArrayList<>(List.of(STEVE, ALEX, MOD));
        private final Set<UUID> staff = new HashSet<>(List.of(STEVE, MOD, OTHER_MOD));
        private final AtomicInteger staffChecks = new AtomicInteger();
        private final AtomicLong now = new AtomicLong();

        Fake(NetworkService network, boolean modules) {
            this.network = network;
            this.modules = modules;
        }

        @Override
        public NetworkService network() {
            return network;
        }

        @Override
        public Optional<PlayerStatus> playerStatus() {
            return modules ? Optional.of(new FakeStatus()) : Optional.empty();
        }

        @Override
        public Optional<ReportOverview> reports() {
            return modules ? Optional.of(() -> 4) : Optional.empty();
        }

        @Override
        public Optional<MaintenanceStatus> maintenance() {
            return modules ? Optional.of(() -> false) : Optional.empty();
        }

        @Override
        public List<UUID> online() {
            return online;
        }

        @Override
        public boolean isOnline(UUID player) {
            return online.contains(player);
        }

        @Override
        public boolean staff(UUID player) {
            staffChecks.incrementAndGet();
            return staff.contains(player);
        }

        @Override
        public Optional<String> nick(UUID player) {
            return player.equals(ALEX) ? Optional.of("Notch") : Optional.empty();
        }

        @Override
        public Optional<Placeholders.Rank> rank(UUID player) {
            return player.equals(MOD) || player.equals(ALEX) ? Optional.of(new Placeholders.Rank("moderator", "Moderator")) : Optional.empty();
        }

        @Override
        public Optional<PlayerStatus.Mute> mute(PlayerStatus status, UUID player, boolean voice) {
            return voice ? status.voiceMute(player) : status.chatMute(player);
        }

        @Override
        public long nanoTime() {
            return now.get();
        }

        @Override
        public String yes() {
            return "yes";
        }

        @Override
        public String no() {
            return "no";
        }

        @Override
        public String permanent(UUID player) {
            return "permanent";
        }
    }

    private static final class FakeStatus implements PlayerStatus {

        private final Map<UUID, Mute> mutes = Map.of(
                STEVE, new Mute("spam", Instant.now().plus(1, ChronoUnit.HOURS), MuteKind.CHAT),
                ALEX, new Mute(null, null));

        @Override
        public boolean vanished(UUID playerId) {
            return playerId.equals(STEVE);
        }

        @Override
        public boolean staffMode(UUID playerId) {
            return playerId.equals(MOD);
        }

        @Override
        public boolean frozen(UUID playerId) {
            return false;
        }

        @Override
        public boolean godmode(UUID playerId) {
            return false;
        }

        @Override
        public Optional<Mute> mute(UUID playerId) {
            return Optional.ofNullable(mutes.get(playerId));
        }

        @Override
        public int activeWarnings(UUID playerId) {
            return playerId.equals(STEVE) ? 2 : 0;
        }

        @Override
        public int punishments(UUID playerId) {
            return playerId.equals(STEVE) ? 7 : 0;
        }

        @Override
        public int vanishedOnline() {
            return Set.of(STEVE).size();
        }
    }
}
