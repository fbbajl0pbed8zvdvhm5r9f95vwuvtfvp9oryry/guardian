package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.client.Texture;
import net.minecraft.client.color.world.GrassColors;

public class BushItem extends VariantBlockItem {
    public BushItem(Block var1, DoublePlantBlock var2, String[] var3) {
        super(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return DoublePlantBlock.method_6477(var1) == 0
            ? ((DoublePlantBlock)this.field_5447).field_7452[0]
            : ((DoublePlantBlock)this.field_5447).method_6473(true, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        int var3 = DoublePlantBlock.method_6477(var1.getData());
        return var3 != 2 && var3 != 3 ? super.getDisplayColor(var1, var2) : GrassColors.getColor(0.5, 1.0);
    }
}

