package net.minecraft.world.entity;

import net.minecraft.util.StringRepresentable;

public enum EquipmentSlot implements StringRepresentable {
    MAINHAND(EquipmentSlot.Type.HAND, 0, 0, "mainhand"),
    OFFHAND(EquipmentSlot.Type.HAND, 1, 5, "offhand"),
    FEET(EquipmentSlot.Type.ARMOR, 0, 1, "feet"),
    LEGS(EquipmentSlot.Type.ARMOR, 1, 2, "legs"),
    CHEST(EquipmentSlot.Type.ARMOR, 2, 3, "chest"),
    HEAD(EquipmentSlot.Type.ARMOR, 3, 4, "head");

    public static final StringRepresentable.EnumCodec<EquipmentSlot> CODEC = StringRepresentable.fromEnum(EquipmentSlot::values);
    private final Type type;
    private final int index;
    private final int filterFlag;
    private final String name;

    private EquipmentSlot(Type type, int i, int j, String string) {
        this.type = type;
        this.index = i;
        this.filterFlag = j;
        this.name = string;
    }

    public Type getType() {
        return this.type;
    }

    public int getIndex() {
        return this.index;
    }

    public int getIndex(int i) {
        return i + this.index;
    }

    public int getFilterFlag() {
        return this.filterFlag;
    }

    public String getName() {
        return this.name;
    }

    public boolean isArmor() {
        return this.type == EquipmentSlot.Type.ARMOR;
    }

    public String getSerializedName() {
        return this.name;
    }

    public static EquipmentSlot byName(String string) {
        EquipmentSlot equipmentSlot = (EquipmentSlot)CODEC.byName(string);
        if (equipmentSlot != null) {
            return equipmentSlot;
        } else {
            throw new IllegalArgumentException("Invalid slot '" + string + "'");
        }
    }

    public static EquipmentSlot byTypeAndIndex(Type type, int i) {
        EquipmentSlot[] var2 = values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            EquipmentSlot equipmentSlot = var2[var4];
            if (equipmentSlot.getType() == type && equipmentSlot.getIndex() == i) {
                return equipmentSlot;
            }
        }

        throw new IllegalArgumentException("Invalid slot '" + type + "': " + i);
    }

    public static enum Type {
        HAND,
        ARMOR;
    }
}

