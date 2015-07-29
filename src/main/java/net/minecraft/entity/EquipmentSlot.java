package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum EquipmentSlot {
    MAIN_HAND(EquipmentSlot.Type.HAND, 0, 0, "mainhand"),
    OFF_HAND(EquipmentSlot.Type.HAND, 1, 5, "offhand"),
    FEET(EquipmentSlot.Type.ARMOR, 0, 1, "feet"),
    LEGS(EquipmentSlot.Type.ARMOR, 1, 2, "legs"),
    CHEST(EquipmentSlot.Type.ARMOR, 2, 3, "torso"),
    HEAD(EquipmentSlot.Type.ARMOR, 3, 4, "head");

    private final EquipmentSlot.Type type;
    private final int id;
    private final int filter;
    private final String key;

    EquipmentSlot(EquipmentSlot.Type type, int i, int j, String string) {
        this.type = type;
        this.id = i;
        this.filter = j;
        this.key = string;
    }

    public EquipmentSlot.Type getType() {
        return this.type;
    }

    public int getId() {
        return this.id;
    }

    public int getFilter() {
        return this.filter;
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    public enum Type {
        HAND,
        ARMOR;
    }
}

