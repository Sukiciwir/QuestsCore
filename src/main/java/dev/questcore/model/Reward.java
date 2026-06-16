package dev.questcore.model;

public class Reward {
    private final String category; // money, bp_xp, crate_key, cosmetic, title, rarity_material, world_token
    private final double amount;
    private final String extraData; // e.g. key name, cosmetic ID, title ID

    public Reward(String category, double amount, String extraData) {
        this.category = category;
        this.amount = amount;
        this.extraData = extraData;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getExtraData() {
        return extraData;
    }

    public static Reward fromString(String str) {
        String[] parts = str.split(":");
        String category = parts[0];
        if (parts.length == 2) {
            return new Reward(category, Double.parseDouble(parts[1]), null);
        } else if (parts.length >= 3) {
            return new Reward(category, Double.parseDouble(parts[2]), parts[1]);
        }
        return new Reward(category, 0, null);
    }
}
