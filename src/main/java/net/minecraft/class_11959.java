package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.ChestType;

@Environment(EnvType.CLIENT)
public class class_11959 extends class_11954 {
    public ChestType field_62693 = ChestType.SINGLE;
    public float field_62694;
    public float field_62695;
    public class_11959.class_11960 field_62696 = class_11959.class_11960.REGULAR;

    @Environment(EnvType.CLIENT)
    public enum class_11960 {
        ENDER_CHEST,
        CHRISTMAS,
        TRAPPED,
        COPPER_UNAFFECTED,
        COPPER_EXPOSED,
        COPPER_WEATHERED,
        COPPER_OXIDIZED,
        REGULAR;
    }
}

