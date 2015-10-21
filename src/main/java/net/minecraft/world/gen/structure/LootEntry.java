package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedPicker;

public class LootEntry extends WeightedPicker.Entry {
    private ItemStack item;
    private int minItemChance;
    private int maxItemChance;

    public LootEntry(Item item, int i, int j, int k, int l) {
        super(l);
        this.item = new ItemStack(item, 1, i);
        this.minItemChance = j;
        this.maxItemChance = k;
    }

    public static void addLoot(Random random, List<LootEntry> list, DispenserBlockEntity dispenserBlockEntity, int i) {
        for (int j = 0; j < i; j++) {
            LootEntry lootEntry = WeightedPicker.pick(random, list);
            int k = lootEntry.minItemChance + random.nextInt(lootEntry.maxItemChance - lootEntry.minItemChance + 1);
            if (lootEntry.item.getMaxSize() >= k) {
                ItemStack itemStack = lootEntry.item.copy();
                itemStack.size = k;
                dispenserBlockEntity.setItem(random.nextInt(dispenserBlockEntity.getSize()), itemStack);
            } else {
                for (int l = 0; l < k; l++) {
                    ItemStack itemStack2 = lootEntry.item.copy();
                    itemStack2.size = 1;
                    dispenserBlockEntity.setItem(random.nextInt(dispenserBlockEntity.getSize()), itemStack2);
                }
            }
        }
    }
}

