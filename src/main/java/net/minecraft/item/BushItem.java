package net.minecraft.item;

import com.google.common.base.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2184;
import net.minecraft.block.Block;
import net.minecraft.client.color.world.GrassColors;

public class BushItem extends VariantBlockItem {
    public BushItem(Block var1, Block var2, Function var3) {
        super(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        class_2184 var3 = class_2184.method_8756(var1.getData());
        return var3 != class_2184.GRASS && var3 != class_2184.FERN ? super.getDisplayColor(var1, var2) : GrassColors.getColor(0.5, 1.0);
    }
}

