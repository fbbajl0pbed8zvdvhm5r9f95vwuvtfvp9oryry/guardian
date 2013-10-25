package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public class CraftingStat extends Stat {
    private final Item item;

    public CraftingStat(String var1, Text var2, Item var3) {
        super(var1, var2);
        this.item = var3;
    }

    @Environment(EnvType.CLIENT)
    public Item getItem() {
        return this.item;
    }
}

