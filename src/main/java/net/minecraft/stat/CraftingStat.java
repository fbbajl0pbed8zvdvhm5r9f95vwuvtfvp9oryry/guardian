package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public class CraftingStat extends Stat {
    private final Item item;

    public CraftingStat(String string, String string2, Text text, Item item) {
        super(string + string2, text);
        this.item = item;
    }

    @Environment(EnvType.CLIENT)
    public Item getItem() {
        return this.item;
    }
}

