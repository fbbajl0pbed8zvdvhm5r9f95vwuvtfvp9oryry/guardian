package net.minecraft.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

public class AnimalInventory extends SimpleInventory {
    public AnimalInventory(String string, int i) {
        super(string, false, i);
    }

    @Environment(EnvType.CLIENT)
    public AnimalInventory(Text text, int i) {
        super(text, i);
    }
}

