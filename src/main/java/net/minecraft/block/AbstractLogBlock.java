package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public abstract class AbstractLogBlock extends AxisBlock {
    @Environment(EnvType.CLIENT)
    protected Sprite[] sideSprites;
    @Environment(EnvType.CLIENT)
    protected Sprite[] topSprites;

    public AbstractLogBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setSounds(WOOD_SOUNDS);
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
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        byte var7 = 4;
        int var8 = var7 + 1;
        if (var1.isAreaLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
            for (int var9 = -var7; var9 <= var7; var9++) {
                for (int var10 = -var7; var10 <= var7; var10++) {
                    for (int var11 = -var7; var11 <= var7; var11++) {
                        if (var1.getBlock(var2 + var9, var3 + var10, var4 + var11).getMaterial() == Material.LEAVES) {
                            int var12 = var1.getBlockMetadata(var2 + var9, var3 + var10, var4 + var11);
                            if ((var12 & 8) == 0) {
                                var1.setBlockMetadata(var2 + var9, var3 + var10, var4 + var11, var12 | 8, 4);
                            }
                        }
                    }
                }
            }
        }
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

