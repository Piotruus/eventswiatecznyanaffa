package pl.firestar.sniezynki;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public abstract class Gui implements InventoryHolder {
    protected final FirestarSniezynki plugin;
    protected Inventory inventory;

    protected Gui(FirestarSniezynki plugin) {
        this.plugin = plugin;
    }

    protected void create(int size, String title) {
        inventory = Bukkit.createInventory(this, size, Text.c(title));
    }

    protected abstract void render(Player p);

    public abstract void click(Player p, int slot, ClickType type);

    public void open(Player p) {
        render(p);
        p.openInventory(inventory);
    }

    /**
     * Tlo + ramka: ciemne wnetrze, krawedzie naprzemiennie biale / jasnoniebieskie,
     * rogi w kolorze cyjan (wyglada jak zamarznieta ramka).
     */
    protected void frame() {
        int size = inventory.getSize();
        int last = size / 9 - 1;
        ItemStack bg = plugin.items().pane(Material.BLACK_STAINED_GLASS_PANE);
        for (int i = 0; i < size; i++) inventory.setItem(i, bg);
        for (int i = 0; i < size; i++) {
            int row = i / 9, col = i % 9;
            boolean edge = row == 0 || row == last || col == 0 || col == 8;
            if (!edge) continue;
            boolean corner = (row == 0 || row == last) && (col == 0 || col == 8);
            Material m;
            if (corner) m = Material.CYAN_STAINED_GLASS_PANE;
            else m = (i % 2 == 0) ? Material.LIGHT_BLUE_STAINED_GLASS_PANE : Material.WHITE_STAINED_GLASS_PANE;
            inventory.setItem(i, plugin.items().pane(m));
        }
    }

    /** Szyba-akcent (np. podswietlenie prezentu). */
    protected void accent(int slot, Material pane) {
        if (slot >= 0 && slot < inventory.getSize()) inventory.setItem(slot, plugin.items().pane(pane));
    }

    protected void accent(int slot, Material pane, String name, List<String> lore) {
        if (slot >= 0 && slot < inventory.getSize()) inventory.setItem(slot, plugin.items().icon(pane, 0, name, lore));
    }

    protected String cfg(String path) {
        return plugin.getConfig().getString(path, "");
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
