package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.text.Text;

public class CraftingStat extends Stat {
    private final Item item;

    public CraftingStat(String var1, String var2, Text var3, Item var4) {
        super(var1 + var2, var3);
        this.item = var4;
        int var5 = Item.getRawId(var4);
        if (var5 != 0) {
            ScoreboardCriterion.OBJECTIVES.put(var1 + var5, this.getCriterion());
        }
    }

    @Environment(EnvType.CLIENT)
    public Item getItem() {
        return this.item;
    }
}

