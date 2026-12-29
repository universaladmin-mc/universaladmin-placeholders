package dev.universaladmin.placeholders;

import dev.universaladmin.core.UniversalAdmin;
import dev.universaladmin.core.UniversalAdminProvider;
import dev.universaladmin.localization.MessageBundles;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * UniversalAdmin Placeholders: registers {@link PlaceholdersModule} with
 * UniversalAdmin, which registers the PlaceholderAPI expansion. Needs
 * UniversalAdmin 1.3 or newer (API 1.3: who is vanished in the network).
 */
public final class PlaceholdersPlugin extends JavaPlugin {

    private static final String REQUIRED_API = "1.3";

    @Override
    public void onEnable() {
        Optional<UniversalAdmin> universalAdmin = UniversalAdminProvider.find();
        if (universalAdmin.isEmpty()) {
            getLogger().severe("UniversalAdmin is not running - UniversalAdminPlaceholders needs it and disables itself.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (!ApiVersion.atLeast(REQUIRED_API)) {
            getLogger().severe("UniversalAdminPlaceholders needs UniversalAdmin 1.3 or newer - please update it (/admin update), "
                    + "then restart the server.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        MessageBundles.register(this, universalAdmin.get().messages(), "en_US", "de_DE");
        universalAdmin.get().extensions().register(this,
                new PlaceholdersModule(new UniversalAdminExpansion(this, universalAdmin.get())));

        // UniversalAdmin 1.6+ checks this extension's own releases too; older ones lack the method.
        try {
            universalAdmin.get().extensions().updatesFrom(this, "universaladmin-mc/universaladmin-placeholders", "universaladmin-placeholderapi-");
        } catch (NoSuchMethodError olderUniversalAdmin) {
            // Updates come by hand, as before.
        }
    }
}
