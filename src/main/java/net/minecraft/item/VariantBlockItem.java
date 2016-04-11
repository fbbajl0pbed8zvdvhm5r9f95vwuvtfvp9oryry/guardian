package net.minecraft.item;

import com.google.common.base.Function;
import javax.annotation.Nullable;
import net.minecraft.block.Block;

public class VariantBlockItem extends BlockItem {
    protected final Block spriteProvider;
    protected final Function<ItemStack, String> nameProvider;

    public VariantBlockItem(Block block, Block block2, Function<ItemStack, String> function) {
        super(block);
        this.spriteProvider = block2;
        this.nameProvider = function;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    public VariantBlockItem(Block block, Block block2, final String[] strings) {
        this(block, block2, new Function<ItemStack, String>() {
            @Nullable
            public String apply(@Nullable ItemStack itemStack) {
                int i = itemStack.getMetadata();
                if (i < 0 || i >= strings.length) {
                    i = 0;
                }

                return strings[i];
            }
        });
    }

    @Override
    public int getBlockMetadata(int i) {
        return i;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return super.getTranslationKey() + "." + this.nameProvider.apply(itemStack);
    }
}

