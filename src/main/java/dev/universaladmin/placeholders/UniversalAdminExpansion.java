package dev.universaladmin.placeholders;

import dev.universaladmin.core.UniversalAdmin;
import dev.universaladmin.localization.MessageKey;
import dev.universaladmin.network.NetworkService;
import dev.universaladmin.status.MaintenanceStatus;
import dev.universaladmin.status.Nicks;
import dev.universaladmin.status.PlayerStatus;
import dev.universaladmin.status.ReportOverview;
import dev.universaladmin.status.StaffRanks;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import me.clip.placeholderapi.PlaceholderAPIPlugin;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * {@code %universaladmin_...%} - what there is and what it means is in the
 * documentation (docs/extensions/placeholderapi.md in UniversalAdmin's
 * repository). PlaceholderAPI asks from any thread.
 */
final class UniversalAdminExpansion extends PlaceholderExpansion implements Placeholders.Environment {

    private static final String STAFF_PERMISSION = "universaladmin.menu.open";

    private final Plugin plugin;
    private final UniversalAdmin universalAdmin;
    private final Placeholders placeholders;
    /** What the running UniversalAdmin can do - it may be older than the one this was compiled against. */
    private final boolean muteKinds = ApiVersion.atLeast("1.4");
    private final boolean nicks = ApiVersion.atLeast("1.6");
    private final boolean languagePerPlayer = ApiVersion.atLeast("1.9");
    private final boolean ranks = ApiVersion.atLeast("2.4");

    UniversalAdminExpansion(Plugin plugin, UniversalAdmin universalAdmin) {
        this.plugin = plugin;
        this.universalAdmin = universalAdmin;
        this.placeholders = new Placeholders(this);
    }

    @Override
    public String getIdentifier() {
        return "universaladmin";
    }

    @Override
    public String getAuthor() {
        return "UniversalAdmin";
    }

    @Override
    public String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    /** Registered by our own plugin, so it must survive {@code /papi reload}. */
    @Override
    public boolean persist() {
        return true;
    }

    /** For {@code /papi info universaladmin}. */
    @Override
    public List<String> getPlaceholders() {
        return Placeholders.ALL.stream().map(name -> "%universaladmin_" + name + "%").toList();
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        return placeholders.resolve(player == null ? null : player.getUniqueId(), params);
    }

    @Override
    public Optional<PlayerStatus> playerStatus() {
        return universalAdmin.services().get(PlayerStatus.class);
    }

    @Override
    public Optional<ReportOverview> reports() {
        return universalAdmin.services().get(ReportOverview.class);
    }

    @Override
    public Optional<MaintenanceStatus> maintenance() {
        return universalAdmin.services().get(MaintenanceStatus.class);
    }

    @Override
    public NetworkService network() {
        return universalAdmin.network();
    }

    @Override
    public Collection<UUID> online() {
        return plugin.getServer().getOnlinePlayers().stream().map(Player::getUniqueId).toList();
    }

    @Override
    public boolean isOnline(UUID player) {
        return plugin.getServer().getPlayer(player) != null;
    }

    @Override
    public boolean staff(UUID player) {
        Player online = plugin.getServer().getPlayer(player);
        return online != null && online.hasPermission(STAFF_PERMISSION);
    }

    @Override
    public Optional<String> nick(UUID player) {
        return nicks ? universalAdmin.services().get(Nicks.class).flatMap(service -> service.nick(player)).map(Nicks.Nick::name)
                : Optional.empty();
    }

    /** Without its colour, as every placeholder here: what it looks like is up to whoever shows it. */
    @Override
    public Optional<Placeholders.Rank> rank(UUID player) {
        return ranks ? universalAdmin.services().get(StaffRanks.class).flatMap(service -> service.rank(player))
                .map(rank -> new Placeholders.Rank(rank.id(), MiniMessage.miniMessage().stripTags(universalAdmin.messages().get(rank.label()))))
                : Optional.empty();
    }

    /** Before UniversalAdmin 1.5 there was one kind of mute, for the chat. */
    @Override
    public Optional<PlayerStatus.Mute> mute(PlayerStatus status, UUID player, boolean voice) {
        if (!muteKinds) {
            return voice ? Optional.empty() : status.mute(player);
        }
        return voice ? status.voiceMute(player) : status.chatMute(player);
    }

    @Override
    public String yes() {
        return PlaceholderAPIPlugin.booleanTrue();
    }

    @Override
    public String no() {
        return PlaceholderAPIPlugin.booleanFalse();
    }

    @Override
    public String permanent(UUID player) {
        Player online = languagePerPlayer ? plugin.getServer().getPlayer(player) : null;
        MessageKey key = MessageKey.of("placeholders.permanent");
        return online == null ? universalAdmin.messages().get(key) : universalAdmin.messages().get(online, key);
    }

    @Override
    public long nanoTime() {
        return System.nanoTime();
    }
}
