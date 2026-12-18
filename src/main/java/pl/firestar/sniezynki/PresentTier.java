package pl.firestar.sniezynki;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Jeden poziom prezentu wczytany z configu. */
public final class PresentTier {
    public final int level;
    public final String name;
    public final long price;
    public final Material material;
    public final int model;
    public final int modelOpen;
    public final Material pane;
    public final List<String> lore;
    public final List<Reward> rewards;
    private final int totalWeight;

    private PresentTier(int level, String name, long price, Material material, int model, int modelOpen,
                        Material pane, List<String> lore, List<Reward> rewards) {
        this.level = level;
        this.name = name;
        this.price = price;
        this.material = material;
        this.model = model;
        this.modelOpen = modelOpen;
        this.pane = pane;
        this.lore = lore;
        this.rewards = rewards;
        int w = 0;
        for (Reward r : rewards) w += Math.max(1, r.weight);
        this.totalWeight = w;
    }

    public static PresentTier load(int level, ConfigurationSection s) {
        Material mat = Items.mat(s.getString("material"), Material.PAPER);
        List<Reward> rewards = new ArrayList<>();
        for (Map<?, ?> m : s.getMapList("rewards")) rewards.add(Reward.from(m));
        return new PresentTier(level, s.getString("name", "Prezent " + level), s.getLong("price", 10), mat,
                s.getInt("model", 4100 + level), s.getInt("model-open", 4110 + level),
                Items.mat(s.getString("pane"), Material.LIGHT_BLUE_STAINED_GLASS_PANE),
                s.getStringList("lore"), rewards);
    }

    public Reward roll() {
        if (rewards.isEmpty()) return Reward.fallback();
        int r = ThreadLocalRandom.current().nextInt(totalWeight);
        for (Reward reward : rewards) {
            r -= Math.max(1, reward.weight);
            if (r < 0) return reward;
        }
        return rewards.get(0);
    }

    public static final class Reward {
        public final String type;
        public final String name;
        public final String command;
        public final Material material;
        public final int amount;
        public final int min;
        public final int max;
        public final int weight;
        public final boolean broadcast;
        public final int model;
        public final String itemName;

        private Reward(String type, String name, String command, Material material, int amount, int min, int max,
                       int weight, boolean broadcast, int model, String itemName) {
            this.type = type;
            this.name = name;
            this.command = command;
            this.material = material;
            this.amount = amount;
            this.min = min;
            this.max = max;
            this.weight = weight;
            this.broadcast = broadcast;
            this.model = model;
            this.itemName = itemName;
        }

        static Reward fallback() {
            return new Reward("SNOWFLAKES", "", "", Material.STONE, 1, 1, 5, 1, false, 0, "");
        }

        static Reward from(Map<?, ?> m) {
            String type = str(m, "type", "SNOWFLAKES").toUpperCase();
            int min = num(m, "min", 1);
            int max = Math.max(min, num(m, "max", min));
            return new Reward(type, str(m, "name", ""), str(m, "command", ""),
                    Items.mat(str(m, "material", "STONE"), Material.STONE), num(m, "amount", 1), min, max,
                    num(m, "weight", 10), bool(m, "broadcast"), num(m, "model", 0), str(m, "item-name", ""));
        }

        private static String str(Map<?, ?> m, String k, String d) {
            Object o = m.get(k);
            return o == null ? d : String.valueOf(o);
        }

        private static int num(Map<?, ?> m, String k, int d) {
            Object o = m.get(k);
            if (o instanceof Number n) return n.intValue();
            if (o != null) {
                try {
                    return Integer.parseInt(String.valueOf(o));
                } catch (NumberFormatException ignored) {
                }
            }
            return d;
        }

        private static boolean bool(Map<?, ?> m, String k) {
            Object o = m.get(k);
            if (o instanceof Boolean b) return b;
            return o != null && Boolean.parseBoolean(String.valueOf(o));
        }
    }
}
