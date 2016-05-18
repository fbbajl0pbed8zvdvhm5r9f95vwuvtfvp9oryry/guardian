package net.minecraft.entity.living.mob.monster;

import net.minecraft.text.TranslatableText;

public enum ZombieType {
    NORMAL("Zombie", false),
    VILLAGER_FARMER("Zombie", true),
    VILLAGER_LIBRARIAN("Zombie", true),
    VILLAGER_PRIEST("Zombie", true),
    VILLAGER_SMITH("Zombie", true),
    VILLAGER_BUTCHER("Zombie", true),
    HUSK("Husk", false);

    private boolean villager;
    private final TranslatableText name;

    ZombieType(String string, boolean bl) {
        this.villager = bl;
        this.name = new TranslatableText("entity." + string + ".name");
    }

    public int getId() {
        return this.ordinal();
    }

    public boolean isVillager() {
        return this.villager;
    }

    public int getProfession() {
        return this.villager ? this.getId() - 1 : 0;
    }

    public static ZombieType byId(int i) {
        return values()[i];
    }

    public static ZombieType byProfession(int i) {
        return i >= 0 && i < 5 ? byId(i + 1) : VILLAGER_FARMER;
    }

    public TranslatableText getName() {
        return this.name;
    }

    public boolean isSunSensitive() {
        return this != HUSK;
    }
}

