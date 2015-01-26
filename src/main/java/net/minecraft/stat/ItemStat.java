package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.text.Text;

public class ItemStat extends Stat {
    private final Item item;

    public ItemStat(String string, String string2, Text text, Item item) {
        super(string + string2, text);
        this.item = item;
        int i = Item.getId(item);
        if (i != 0) {
            ScoreboardCriterion.BY_NAME.put(string + i, this.getCriterion());
        }
    }

    @Environment(EnvType.CLIENT)
    public Item getItem() {
        return this.item;
    }
}

