package net.minecraft.world.entity;

public enum EquipmentSlot {
    MAINHAND(EquipmentSlot.Type.HAND, 0, 0, "mainhand"),
    OFFHAND(EquipmentSlot.Type.HAND, 1, 5, "offhand"),
    FEET(EquipmentSlot.Type.ARMOR, 0, 1, "feet"),
    LEGS(EquipmentSlot.Type.ARMOR, 1, 2, "legs"),
    CHEST(EquipmentSlot.Type.ARMOR, 2, 3, "chest"),
    HEAD(EquipmentSlot.Type.ARMOR, 3, 4, "head");

    private final EquipmentSlot.Type type;
    private final int index;
    private final int filterFlag;
    private final String name;

    EquipmentSlot(EquipmentSlot.Type type, int index, int filterFlag, String name) {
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

    public static EquipmentSlot byName(String targetName) {
        for (EquipmentSlot equipmentSlot : values()) {
            if (equipmentSlot.getName().equals(targetName)) {
                return equipmentSlot;
            }
        }

        throw new IllegalArgumentException("Invalid slot '" + targetName + "'");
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
        ARMOR;
    }
}

