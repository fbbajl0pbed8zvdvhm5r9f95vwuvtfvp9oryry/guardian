package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.class_4594;
import net.minecraft.block.Block;

public class VariantBlockItem extends BlockItem {
    protected final Block variantBlock;
    protected final Function nameFunction;

    public VariantBlockItem(Block var1, Block var2, Function var3) {
        super(var1);
        this.variantBlock = var2;
        this.nameFunction = var3;
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    public VariantBlockItem(Block var1, Block var2, String[] var3) {
        this(var1, var2, new class_4594(var3));
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + (String)this.nameFunction.apply(var1);
    }
}

