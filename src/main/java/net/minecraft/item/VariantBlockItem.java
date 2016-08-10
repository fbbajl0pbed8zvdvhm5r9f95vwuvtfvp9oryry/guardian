package net.minecraft.item;

import net.minecraft.block.Block;

public class VariantBlockItem extends BlockItem {
    protected final Block spriteProvider;
    protected final VariantBlockItem.KeyProvider nameProvider;

    public VariantBlockItem(Block block, Block block2, VariantBlockItem.KeyProvider keyProvider) {
        super(block);
        this.spriteProvider = block2;
        this.nameProvider = keyProvider;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    public VariantBlockItem(Block block, Block block2, final String[] strings) {
        this(block, block2, new VariantBlockItem.KeyProvider() {
            @Override
            public String getKey(ItemStack itemStack) {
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
        return super.getTranslationKey() + "." + this.nameProvider.getKey(itemStack);
    }

    public interface KeyProvider {
        String getKey(ItemStack itemStack);
    }
}

