package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

public class PlantBlockItem extends BlockItem {
    private final Block block;
    private String[] names;

    public PlantBlockItem(Block block, boolean bl) {
        super(block);
        this.block = block;
        if (bl) {
            this.setMaxDamage(0);
            this.setHasCustomData(true);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return this.block.getColor(this.block.getStateFromMetadata(itemStack.getMetadata()));
    }

    @Override
    public int getBlockMetadata(int i) {
        return i;
    }

    public PlantBlockItem setNames(String[] strings) {
        this.names = strings;
        return this;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        if (this.names == null) {
            return super.getTranslationKey(itemStack);
        }

        int i = itemStack.getMetadata();
        return i >= 0 && i < this.names.length ? super.getTranslationKey(itemStack) + "." + this.names[i] : super.getTranslationKey(itemStack);
    }
}

