package pl.firestar.sniezynki;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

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

    /** Ramka naprzemiennie z jasnoniebieskich i bialych szyb. */
    protected void border() {
        int size = inventory.getSize();
        int last = size / 9 - 1;
        for (int i = 0; i < size; i++) {
            int row = i / 9, col = i % 9;
            if (row == 0 || row == last || col == 0 || col == 8) {
                inventory.setItem(i, plugin.items().pane(
                        i % 2 == 0 ? Material.LIGHT_BLUE_STAINED_GLASS_PANE : Material.WHITE_STAINED_GLASS_PANE));
            }
        }
    }

    protected String cfg(String path) {
        return plugin.getConfig().getString(path, "");
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
