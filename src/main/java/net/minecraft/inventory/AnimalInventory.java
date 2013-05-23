package net.minecraft.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class AnimalInventory extends SimpleInventory {
    public AnimalInventory(String var1, int var2) {
        super(var1, false, var2);
    }

    @Environment(EnvType.CLIENT)
    public AnimalInventory(String var1, boolean var2, int var3) {
        super(var1, var2, var3);
    }
}

