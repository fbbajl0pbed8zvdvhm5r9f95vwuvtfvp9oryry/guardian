package net.minecraft.item;

import com.google.common.base.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.util.math.Direction;

public class VariantBlockItem extends BlockItem {
    protected final Block spriteProvider;
    protected final Function nameProvider;

    public VariantBlockItem(Block var1, Block var2, Function var3) {
        super(var1);
        this.spriteProvider = var2;
        this.nameProvider = var3;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    public VariantBlockItem(Block var1, Block var2, String[] var3) {
        this(var1, var2, new VariantBlockItem__58481355(var3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.spriteProvider.getSprite(Direction.NORTH, var1);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + (String)this.nameProvider.apply(var1);
    }
}

