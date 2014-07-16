package net.minecraft.item;

import com.google.common.base.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DoublePlantBlock__Variant;
import net.minecraft.client.world.color.GrassColors;

public class BushItem extends VariantBlockItem {
    public BushItem(Block var1, Block var2, Function var3) {
        super(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        DoublePlantBlock__Variant var3 = DoublePlantBlock__Variant.byId(var1.getMetadata());
        return var3 != DoublePlantBlock__Variant.GRASS && var3 != DoublePlantBlock__Variant.FERN
            ? super.getDisplayColor(var1, var2)
            : GrassColors.getColor(0.5, 1.0);
    }
}

