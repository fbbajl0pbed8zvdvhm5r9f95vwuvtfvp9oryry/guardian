package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.text.Text;

public class ItemStat extends Stat {
    private final Item item;

    public ItemStat(String var1, String var2, Text var3, Item var4) {
        super(var1 + var2, var3);
        this.item = var4;
        int var5 = Item.getId(var4);
        if (var5 != 0) {
            ScoreboardCriterion.BY_NAME.put(var1 + var5, this.getCriterion());
        }
    }

    @Environment(EnvType.CLIENT)
    public Item getItem() {
        return this.item;
    }
}

