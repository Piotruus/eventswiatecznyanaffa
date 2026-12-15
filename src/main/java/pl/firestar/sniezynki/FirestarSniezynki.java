package pl.firestar.sniezynki;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public final class FirestarSniezynki extends JavaPlugin implements Listener {
    private Settings settings;
    private SnowData data;
    private Items items;
    private TurboManager turbo;
    private PresentManager presents;
    private MiningListener mining;
    private final Map<Integer, PresentTier> tiers = new TreeMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = new Settings(this);
        data = new SnowData(this);
        data.load();
        items = new Items(this);
        loadTiers();
        turbo = new TurboManager(this);
        presents = new PresentManager(this);
        mining = new MiningListener(this);

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(this, this);
        pm.registerEvents(mining, this);
        pm.registerEvents(presents, this);
        pm.registerEvents(new GuiListener(), this);

        Commands cmds = new Commands(this);
        for (String n : List.of("sniezki", "sniezkiadmin", "grinch", "elf")) {
            PluginCommand pc = getCommand(n);
            if (pc != null) {
                pc.setExecutor(cmds);
                pc.setTabCompleter(cmds);
            }
        }

        if (pm.getPlugin("PlaceholderAPI") != null) {
            new SniezynkiExpansion(this).register();
            getLogger().info("PlaceholderAPI wykryte - placeholdery %sniezynki_...% aktywne.");
        }

        getServer().getScheduler().runTaskTimer(this, () -> data.save(true), 20L * 60 * 5, 20L * 60 * 5);
        getLogger().info("FirestarSniezynki wlaczony. Prezentow: " + tiers.size());
    }

    @Override
    public void onDisable() {
        if (presents != null) presents.shutdown();
        if (turbo != null) turbo.shutdown();
        if (data != null) data.save(false);
    }

    public void reloadAll() {
        reloadConfig();
        settings.load();
        loadTiers();
        mining.reload();
    }

    private void loadTiers() {
        tiers.clear();
        ConfigurationSection ps = getConfig().getConfigurationSection("presents");
        if (ps == null) return;
        for (String key : ps.getKeys(false)) {
            try {
                int level = Integer.parseInt(key);
                ConfigurationSection s = ps.getConfigurationSection(key);
                if (s != null) tiers.put(level, PresentTier.load(level, s));
            } catch (NumberFormatException ex) {
                getLogger().warning("Zly klucz prezentu w configu: " + key);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        data.setName(e.getPlayer().getUniqueId(), e.getPlayer().getName());
        turbo.showTo(e.getPlayer());
    }

    // ---- gettery ----
    public Settings settings() { return settings; }
    public SnowData data() { return data; }
    public Items items() { return items; }
    public TurboManager turbo() { return turbo; }
    public PresentManager presents() { return presents; }
    public PresentTier tier(int level) { return tiers.get(level); }
    public Collection<PresentTier> tiers() { return tiers.values(); }
    public int maxLevel() { return tiers.isEmpty() ? 0 : ((TreeMap<Integer, PresentTier>) tiers).lastKey(); }

    // ---- wiadomosci ----
    public String raw(String key) {
        return getConfig().getString("messages." + key, "&c[brak: " + key + "]");
    }

    public void msg(CommandSender s, String key, Object... kv) {
        s.sendMessage(Text.c(Text.rep(raw("prefix") + raw(key), kv)));
    }

    public void sendTop(CommandSender s) {
        List<Map.Entry<UUID, Long>> top = data.top(10);
        s.sendMessage(Text.c(raw("top-header")));
        if (top.isEmpty()) {
            s.sendMessage(Text.c(raw("top-empty")));
            return;
        }
        int i = 1;
        for (Map.Entry<UUID, Long> en : top) {
            s.sendMessage(Text.c(Text.rep(raw("top-line"), "%pos%", i++,
                    "%player%", data.name(en.getKey()), "%balance%", Text.num(en.getValue()))));
        }
    }
}
