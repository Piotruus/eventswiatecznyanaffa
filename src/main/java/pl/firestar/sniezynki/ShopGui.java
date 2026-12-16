package pl.firestar.sniezynki;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Sklep Pomocnika Grincha - prezenty za sniezynki. */
public final class ShopGui extends Gui {
    private final Map<Integer, PresentTier> slotMap = new HashMap<>();

    public ShopGui(FirestarSniezynki plugin) {
        super(plugin);
        create(45, cfg("gui.shop-title"));
    }

    private static int[] slotsFor(int n) {
        return switch (n) {
            case 0 -> new int[0];
            case 1 -> new int[]{22};
            case 2 -> new int[]{21, 23};
            case 3 -> new int[]{20, 22, 24};
            case 4 -> new int[]{19, 21, 23, 25};
            default -> new int[]{19, 20, 21, 22, 23, 24, 25};
        };
    }

    @Override
    protected void render(Player p) {
        slotMap.clear();
        frame();
        long bal = plugin.data().get(p.getUniqueId());

        // naglowek: saldo na srodku gornej ramki
        inventory.setItem(4, plugin.items().snowflake(cfg("gui.balance-name"),
                Text.rep(plugin.getConfig().getStringList("gui.balance-lore"), "%balance%", Text.num(bal))));
        // ozdobne szyby po bokach naglowka
        accent(3, Material.CYAN_STAINED_GLASS_PANE);
        accent(5, Material.CYAN_STAINED_GLASS_PANE);

        List<PresentTier> list = List.copyOf(plugin.tiers());
        int[] slots = slotsFor(list.size());
        for (int i = 0; i < slots.length && i < list.size(); i++) {
            PresentTier t = list.get(i);
            int slot = slots[i];
            slotMap.put(slot, t);
            inventory.setItem(slot, plugin.items().presentIcon(t, bal));
            // "podswietlenie" w kolorze prezentu: szyba nad + metka z cena pod spodem
            accent(slot - 9, t.pane);
            accent(slot + 9, t.pane,
                    Text.rep(cfg("gui.price-tag-name"), "%price%", Text.num(t.price)),
                    plugin.getConfig().getStringList("gui.price-tag-lore"));
        }

        inventory.setItem(36, plugin.items().icon(Material.BOOK, 0, cfg("gui.top-name"),
                plugin.getConfig().getStringList("gui.top-lore")));
        inventory.setItem(40, plugin.items().icon(Material.DIAMOND_PICKAXE, 0, cfg("gui.info-name"),
                Text.rep(plugin.getConfig().getStringList("gui.info-lore"),
                        "%chance%", plugin.settings().chance(), "%turbo%", plugin.turbo().describe(p))));
        inventory.setItem(44, plugin.items().icon(Material.EMERALD, 0, cfg("gui.elf-link-name"),
                Text.rep(plugin.getConfig().getStringList("gui.elf-link-lore"),
                        "%cost%", plugin.getConfig().getInt("elf.cost", 32))));
    }

    @Override
    public void click(Player p, int slot, ClickType type) {
        PresentTier t = slotMap.get(slot);
        if (t != null) {
            int amount = switch (type) {
                case RIGHT -> 5;
                case SHIFT_LEFT, SHIFT_RIGHT -> 10;
                default -> 1;
            };
            buy(p, t, amount);
            return;
        }
        if (slot == 36) {
            p.closeInventory();
            plugin.sendTop(p);
        } else if (slot == 44) {
            new ElfGui(plugin).open(p);
        }
    }

    private void buy(Player p, PresentTier t, int amount) {
        long cost = t.price * amount;
        long bal = plugin.data().get(p.getUniqueId());
        if (!plugin.data().take(p.getUniqueId(), cost)) {
            plugin.msg(p, "not-enough", "%price%", Text.num(cost), "%balance%", Text.num(bal));
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }
        plugin.items().give(p, plugin.items().present(t, amount, false));
        plugin.msg(p, "bought", "%amount%", amount, "%present%", t.name, "%price%", Text.num(cost));
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.5f);
        render(p);
    }
}
