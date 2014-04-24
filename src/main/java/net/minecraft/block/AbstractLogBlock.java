package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class AbstractLogBlock extends AxisBlock {
    @Environment(EnvType.CLIENT)
    protected Sprite[] sideSprites;
    @Environment(EnvType.CLIENT)
    protected Sprite[] topSprites;
    private List modelVariants;
    protected static final EnumProperty LOG_AXIS = EnumProperty.of("axis", AbstractLogBlock__LogAxis.class);

    public AbstractLogBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setSounds(WOOD_SOUNDS);
        this.modelVariants = Lists.newArrayList(super.getModelVariants());
        this.modelVariants.add("all_bark");
    }

    public static int getLogAxis(int var0) {
        return var0 & 3;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(this);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        byte var5 = 4;
        int var6 = var5 + 1;
        if (var1.isAreaLoaded(var2.add(-var6, -var6, -var6), var2.add(var6, var6, var6))) {
            for (int var7 = -var5; var7 <= var5; var7++) {
                for (int var8 = -var5; var8 <= var5; var8++) {
                    for (int var9 = -var5; var9 <= var5; var9++) {
                        BlockPos var10 = var2.add(var7, var8, var9);
                        if (var1.getBlock(var10).getMaterial() == Material.LEAVES) {
                            int var11 = var1.getBlockMetadata(var10);
                            if ((var11 & 8) == 0) {
                                var1.setBlockMetadata(var10, var11 | 8, 4);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return this.modelVariants;
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Sprite getSideSprite(int var1) {
        return this.sideSprites[var1 % this.sideSprites.length];
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Sprite getTopSprite(int var1) {
        return this.topSprites[var1 % this.topSprites.length];
    }
}

