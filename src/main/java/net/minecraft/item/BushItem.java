package net.minecraft.item;

import com.google.common.base.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.client.world.color.GrassColors;

public class BushItem extends VariantBlockItem {
    public BushItem(Block block, Block block2, Function<ItemStack, String> function) {
        super(block, block2, function);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        DoublePlantBlock.Variant variant = DoublePlantBlock.Variant.byId(itemStack.getMetadata());
        return variant != DoublePlantBlock.Variant.GRASS && variant != DoublePlantBlock.Variant.FERN
            ? super.getDisplayColor(itemStack, i)
            : GrassColors.getColor(0.5, 1.0);
    }
}

