package pl.firestar.sniezynki;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Edytor dropu z prezentu w grze: zmiana wagi, ogloszen, usuwanie, dodawanie itemu z reki. */
public final class RewardsGui extends Gui {
    private static final int MAX = 45;
    private static final int SLOT_BACK = 45;
    private static final int SLOT_ADD = 49;
    private static final int SLOT_RESET = 53;
    private final int level;

    public RewardsGui(FirestarSniezynki plugin, int level) {
        super(plugin);
        this.level = level;
        create(54, Text.rep(plugin.getConfig().getString("gui.drop-title", "&#FF9A7Aᴅʀᴏᴘ ᴘʀᴇᴢᴇɴᴛᴜ %level%"), "%level%", level));
    }

    private PresentTier tier() {
        return plugin.tier(level);
    }

    private static String fmtW(double w) {
        return w == Math.rint(w) ? String.valueOf((long) w) : String.format(Locale.US, "%.2f", w);
    }

    @Override
    protected void render(Player p) {
        frame();
        PresentTier t = tier();
        if (t == null) return;
        double total = 0;
        for (PresentTier.Reward r : t.rewards) total += r.weight;
        for (int i = 0; i < t.rewards.size() && i < MAX; i++) {
            PresentTier.Reward r = t.rewards.get(i);
            double pct = total > 0 ? r.weight * 100.0 / total : 0;
            Material icon;
            String detail;
            switch (r.type) {
                case "SNOWFLAKES" -> {
                    icon = Material.SNOWBALL;
                    detail = "&7Śnieżynki: &b" + r.min + "-" + r.max;
                }
                case "ITEM" -> {
                    icon = r.material;
                    detail = "&7Item: &f" + r.material.name() + " x" + r.amount + (r.model > 0 ? " &8(model " + r.model + ")" : "");
                }
                default -> {
                    icon = Material.COMMAND_BLOCK;
                    detail = "&7Komenda: &f/" + r.command;
                }
            }
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(detail);
            lore.add("&7Szansa: &f" + String.format(Locale.US, "%.2f", pct) + "% &8(waga " + fmtW(r.weight) + ")");
            lore.add("&7Ogłoszenie na czacie: " + (r.broadcast ? "&aTAK" : "&cNIE"));
            lore.add("");
            lore.add("&fLPM &8» &7waga +1   &fPPM &8» &7waga -1");
            lore.add("&fShift+LPM &8» &7+0.1   &fShift+PPM &8» &7-0.1");
            lore.add("&fF &8» &7przełącz ogłoszenie");
            lore.add("&fQ &8» &cusuń nagrodę");
            String name = (i + 1) + ". " + (r.name.isEmpty() ? r.type : r.name);
            if (icon == null || !icon.isItem()) icon = Material.PAPER;
            inventory.setItem(i, plugin.items().icon(icon, 0, name, lore));
        }
        inventory.setItem(SLOT_BACK, plugin.items().icon(Material.ARROW, 0, "&#FF8A8Aᴡʀᴏᴄ", null));
        inventory.setItem(SLOT_ADD, plugin.items().icon(Material.HOPPER, 0, "&#9CFF9Cᴅᴏᴅᴀᴊ ɪᴛᴇᴍ ᴢ ʀᴇᴋɪ", List.of(
                "", "&7Weź item do ręki i kliknij.",
                "&7Zapisuje materiał, ilość, model i nazwę.",
                "&7Startowa waga: &f10", "",
                "&7Komendy dodasz przez &f/sa drop " + level + " add komenda")));
        inventory.setItem(SLOT_RESET, plugin.items().icon(Material.TNT, 0, "&#FF8A8Aʀᴇꜱᴇᴛ ᴅᴏ ᴄᴏɴꜰɪɢᴜ", List.of(
                "", "&7Kasuje zmiany zrobione w grze", "&7dla tego poziomu.", "", "&cShift+LPM &8» &7potwierdź")));
    }

    @Override
    public void click(Player p, int slot, ClickType type) {
        PresentTier t = tier();
        if (t == null) return;
        if (slot == SLOT_BACK) {
            new AdminGui(plugin).open(p);
            return;
        }
        if (slot == SLOT_RESET) {
            if (type == ClickType.SHIFT_LEFT) {
                plugin.resetRewards(level);
                p.playSound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1f);
                render(p);
            }
            return;
        }
        List<PresentTier.Reward> list = new ArrayList<>(t.rewards);
        if (slot == SLOT_ADD) {
            ItemStack hand = p.getInventory().getItemInMainHand();
            if (hand.getType().isAir()) {
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                return;
            }
            if (list.size() >= MAX) return;
            PresentTier.Reward r = PresentTier.Reward.item(hand.getType(), hand.getAmount(), 10, 0);
            String itemName = "";
            int model = 0;
            ItemMeta meta = hand.getItemMeta();
            if (meta != null) {
                if (meta.hasCustomModelData()) model = meta.getCustomModelData();
                if (meta.hasDisplayName() && meta.displayName() != null) {
                    itemName = LegacyComponentSerializer.builder().character('&').hexColors().build().serialize(meta.displayName());
                }
            }
            r = PresentTier.Reward.item(hand.getType(), hand.getAmount(), 10, model).withItemName(itemName);
            String shown = itemName.isEmpty() ? "&f" + hand.getAmount() + "x " + hand.getType().name().toLowerCase().replace('_', ' ') : itemName;
            list.add(r.withName(shown));
            plugin.saveRewards(level, list);
            p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.4f);
            render(p);
            return;
        }
        if (slot < 0 || slot >= list.size() || slot >= MAX) return;
        PresentTier.Reward r = list.get(slot);
        switch (type) {
            case LEFT -> list.set(slot, r.withWeight(r.weight + 1));
            case RIGHT -> list.set(slot, r.withWeight(Math.max(0.1, r.weight - 1)));
            case SHIFT_LEFT -> list.set(slot, r.withWeight(r.weight + 0.1));
            case SHIFT_RIGHT -> list.set(slot, r.withWeight(Math.max(0.1, r.weight - 0.1)));
            case SWAP_OFFHAND -> list.set(slot, r.withBroadcast(!r.broadcast));
            case DROP, CONTROL_DROP -> {
                if (list.size() <= 1) {
                    p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    return;
                }
                list.remove(slot);
            }
            default -> {
                return;
            }
        }
        plugin.saveRewards(level, list);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.3f);
        render(p);
    }
}
