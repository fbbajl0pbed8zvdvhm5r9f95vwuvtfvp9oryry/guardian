package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public class class_11906 {
    private static final boolean field_62592 = Util.getOperatingSystem() == Util.OperatingSystem.OSX;
    public static final boolean field_62586 = field_62592;
    public static final int field_62587 = field_62586 ? 343 : 341;
    public static final int field_62588 = field_62586 ? 347 : 345;
    public static final int field_62589 = field_62586 ? 8 : 2;
    public static final boolean field_62590 = field_62592;
    public static final boolean field_62591 = !field_62592;
}

