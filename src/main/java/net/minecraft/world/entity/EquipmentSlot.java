package net.minecraft.world.entity;

import net.minecraft.util.StringRepresentable;

public enum EquipmentSlot implements StringRepresentable {
    MAINHAND(EquipmentSlot.Type.HAND, 0, 0, "mainhand"),
    OFFHAND(EquipmentSlot.Type.HAND, 1, 5, "offhand"),
    FEET(EquipmentSlot.Type.ARMOR, 0, 1, "feet"),
    LEGS(EquipmentSlot.Type.ARMOR, 1, 2, "legs"),
    CHEST(EquipmentSlot.Type.ARMOR, 2, 3, "chest"),
    HEAD(EquipmentSlot.Type.ARMOR, 3, 4, "head"),
    BODY(EquipmentSlot.Type.BODY, 0, 6, "body");

    public static final StringRepresentable.EnumCodec<EquipmentSlot> CODEC = StringRepresentable.fromEnum(EquipmentSlot::values);
    private final EquipmentSlot.Type type;
    private final int index;
    private final int filterFlag;
    private final String name;

    EquipmentSlot(final EquipmentSlot.Type type, final int index, final int filterFlag, final String name) {
        this.type = type;
        this.index = index;
        this.filterFlag = filterFlag;
        this.name = name;
    }

    public EquipmentSlot.Type getType() {
        return this.type;
    }

    public int getIndex() {
        return this.index;
    }

    public int getIndex(int baseIndex) {
        return baseIndex + this.index;
    }

    /**
     * Gets the actual slot index.
     */
    public int getFilterFlag() {
        return this.filterFlag;
    }

    public String getName() {
        return this.name;
    }

    public boolean isArmor() {
        return this.type == EquipmentSlot.Type.ARMOR;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static EquipmentSlot byName(String targetName) {
        EquipmentSlot equipmentSlot = CODEC.byName(targetName);
        if (equipmentSlot != null) {
            return equipmentSlot;
        } else {
            throw new IllegalArgumentException("Invalid slot '" + targetName + "'");
        }
    }

    /**
     * Returns the slot type based on the slot group and the index inside that group.
     */
    public static EquipmentSlot byTypeAndIndex(EquipmentSlot.Type slotType, int slotIndex) {
        for (EquipmentSlot equipmentSlot : values()) {
            if (equipmentSlot.getType() == slotType && equipmentSlot.getIndex() == slotIndex) {
                return equipmentSlot;
            }
        }

        throw new IllegalArgumentException("Invalid slot '" + slotType + "': " + slotIndex);
    }

    public enum Type {
        HAND,
        ARMOR,
        BODY;
    }
}

