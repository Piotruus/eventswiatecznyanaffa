package pl.firestar.sniezynki;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

/** Elf - ulepszanie prezentow (X prezentow poziomu N -> 1 prezent poziomu N+1). */
public final class ElfGui extends Gui {
    private final Map<Integer, Integer> slotToTarget = new HashMap<>();

    public ElfGui(FirestarSniezynki plugin) {
        super(plugin);
        create(27, cfg("gui.elf-title"));
    }

    private static int[] slotsFor(int n) {
        return switch (n) {
            case 0 -> new int[0];
            case 1 -> new int[]{13};
            case 2 -> new int[]{12, 14};
            case 3 -> new int[]{11, 13, 15};
            default -> new int[]{10, 11, 12, 13, 14, 15, 16};
        };
    }

    @Override
    protected void render(Player p) {
        inventory.clear();
        slotToTarget.clear();
        border();
        int cost = plugin.getConfig().getInt("elf.cost", 32);
        int max = plugin.maxLevel();
        int[] slots = slotsFor(Math.max(0, max - 1));
        int idx = 0;
        for (int target = 2; target <= max && idx < slots.length; target++) {
            PresentTier tier = plugin.tier(target);
            if (tier == null) continue;
            int from = target - 1;
            slotToTarget.put(slots[idx], target);
            ItemStack icon = plugin.items().icon(tier.material, tier.model,
                    Text.rep(cfg("gui.elf-name"), "%level%", target),
                    Text.rep(plugin.getConfig().getStringList("gui.elf-lore"),
                            "%from%", from, "%cost%", cost, "%have%", plugin.items().count(p, from)));
            inventory.setItem(slots[idx], icon);
            idx++;
        }
    }

    @Override
    public void click(Player p, int slot, ClickType type) {
        Integer target = slotToTarget.get(slot);
        if (target == null) return;
        PresentTier tier = plugin.tier(target);
        if (tier == null) return;
        int from = target - 1;
        int cost = plugin.getConfig().getInt("elf.cost", 32);
        int have = plugin.items().count(p, from);
        if (have < cost) {
            plugin.msg(p, "elf-fail", "%cost%", cost, "%from%", from, "%have%", have);
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }
        plugin.items().remove(p, from, cost);
        plugin.items().give(p, plugin.items().present(tier, 1, false));
        plugin.msg(p, "elf-ok", "%present%", tier.name);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
        p.playSound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1.4f);
        render(p);
    }
}
