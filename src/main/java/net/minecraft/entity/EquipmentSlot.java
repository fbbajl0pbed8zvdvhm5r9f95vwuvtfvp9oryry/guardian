package net.minecraft.entity;

public enum EquipmentSlot {
    field_6173(EquipmentSlot.Type.field_6177, 0, 0, "mainhand"),
    field_6171(EquipmentSlot.Type.field_6177, 1, 5, "offhand"),
    field_6166(EquipmentSlot.Type.field_6178, 0, 1, "feet"),
    field_6172(EquipmentSlot.Type.field_6178, 1, 2, "legs"),
    field_6174(EquipmentSlot.Type.field_6178, 2, 3, "chest"),
    field_6169(EquipmentSlot.Type.field_6178, 3, 4, "head");

    private final EquipmentSlot.Type type;
    private final int entityId;
    private final int armorStandId;
    private final String name;

    EquipmentSlot(EquipmentSlot.Type type, int i, int j, String string) {
        this.type = type;
        this.entityId = i;
        this.armorStandId = j;
        this.name = string;
    }

    public EquipmentSlot.Type getType() {
        return this.type;
    }

    public int getEntitySlotId() {
        return this.entityId;
    }

    public int getArmorStandSlotId() {
        return this.armorStandId;
    }

    public String getName() {
        return this.name;
    }

    public static EquipmentSlot byName(String string) {
        for (EquipmentSlot equipmentSlot : values()) {
            if (equipmentSlot.getName().equals(string)) {
                return equipmentSlot;
            }
        }

        throw new IllegalArgumentException("Invalid slot '" + string + "'");
    }

    public static EquipmentSlot fromTypeIndex(EquipmentSlot.Type type, int i) {
        for (EquipmentSlot equipmentSlot : values()) {
            if (equipmentSlot.getType() == type && equipmentSlot.getEntitySlotId() == i) {
                return equipmentSlot;
            }
        }

        throw new IllegalArgumentException("Invalid slot '" + type + "': " + i);
    }

    public enum Type {
        field_6177,
        field_6178;
    }
}

