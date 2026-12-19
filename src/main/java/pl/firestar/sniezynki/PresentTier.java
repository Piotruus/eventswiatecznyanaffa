package pl.firestar.sniezynki;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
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
    private final double totalWeight;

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
        for (Reward r : rewards) w += Math.max(0.01, r.weight);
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

    public PresentTier withRewards(List<Reward> newRewards) {
        return new PresentTier(level, name, price, material, model, modelOpen, pane, lore, newRewards);
    }

    public Reward roll() {
        if (rewards.isEmpty()) return Reward.fallback();
        double r = ThreadLocalRandom.current().nextDouble() * totalWeight;
        for (Reward reward : rewards) {
            r -= Math.max(0.01, reward.weight);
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
        public final double weight;
        public final boolean broadcast;
        public final int model;
        public final String itemName;

        private Reward(String type, String name, String command, Material material, int amount, int min, int max,
                       double weight, boolean broadcast, int model, String itemName) {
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

        public Reward withWeight(double w) {
            return new Reward(type, name, command, material, amount, min, max, Math.max(0.01, w), broadcast, model, itemName);
        }

        public Reward withBroadcast(boolean b) {
            return new Reward(type, name, command, material, amount, min, max, weight, b, model, itemName);
        }

        public Reward withItemName(String n) {
            return new Reward(type, name, command, material, amount, min, max, weight, broadcast, model, n);
        }

        public Reward withName(String n) {
            return new Reward(type, n, command, material, amount, min, max, weight, broadcast, model, itemName);
        }

        public static Reward snowflakes(int min, int max, double weight) {
            return new Reward("SNOWFLAKES", "", "", Material.STONE, 1, min, Math.max(min, max), Math.max(0.01, weight), false, 0, "");
        }

        public static Reward item(Material m, int amount, double weight, int model) {
            return new Reward("ITEM", "", "", m, Math.max(1, amount), 1, 1, Math.max(0.01, weight), false, model, "");
        }

        public static Reward command(String cmd, double weight) {
            return new Reward("COMMAND", "&eNagroda", cmd, Material.STONE, 1, 1, 1, Math.max(0.01, weight), false, 0, "");
        }

        public Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("type", type);
            if (!name.isEmpty()) m.put("name", name);
            switch (type) {
                case "SNOWFLAKES" -> {
                    m.put("min", min);
                    m.put("max", max);
                }
                case "ITEM" -> {
                    m.put("material", material.name());
                    m.put("amount", amount);
                    if (model > 0) m.put("model", model);
                    if (!itemName.isEmpty()) m.put("item-name", itemName);
                }
                case "COMMAND" -> m.put("command", command);
                default -> {
                }
            }
            m.put("weight", weight == Math.rint(weight) ? (Object) (int) weight : (Object) weight);
            if (broadcast) m.put("broadcast", true);
            return m;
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
                    dbl(m, "weight", 10), bool(m, "broadcast"), num(m, "model", 0), str(m, "item-name", ""));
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

        private static double dbl(Map<?, ?> m, String k, double d) {
            Object o = m.get(k);
            if (o instanceof Number n) return n.doubleValue();
            if (o != null) {
                try {
                    return Double.parseDouble(String.valueOf(o).replace(',', '.'));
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
