package net.minecraft.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

public class AnimalInventory extends SimpleInventory {
    public AnimalInventory(String var1, int var2) {
        super(var1, false, var2);
    }

    @Environment(EnvType.CLIENT)
    public AnimalInventory(Text var1, int var2) {
        super(var1, var2);
    }
}

