package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class LogBlock extends AxisBlock {
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sideSprites;
    @Environment(EnvType.CLIENT)
    private Sprite[] topSprites;

    protected LogBlock(int var1) {
        super(var1, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.LOG.id;
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        byte var7 = 4;
        int var8 = var7 + 1;
        if (var1.isAreaLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
            for (int var9 = -var7; var9 <= var7; var9++) {
                for (int var10 = -var7; var10 <= var7; var10++) {
                    for (int var11 = -var7; var11 <= var7; var11++) {
                        int var12 = var1.getBlock(var2 + var9, var3 + var10, var4 + var11);
                        if (var12 == Block.LEAVES.id) {
                            int var13 = var1.getBlockMetadata(var2 + var9, var3 + var10, var4 + var11);
                            if ((var13 & 8) == 0) {
                                var1.setBlockMetadata(var2 + var9, var3 + var10, var4 + var11, var13 | 8, 4);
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
        return this.sideSprites[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Sprite getTopSprite(int var1) {
        return this.topSprites[var1];
    }

    public static int getLogAxis(int var0) {
        return var0 & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sideSprites = new Sprite[VARIANTS.length];
        this.topSprites = new Sprite[VARIANTS.length];

        for (int var2 = 0; var2 < this.sideSprites.length; var2++) {
            this.sideSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + VARIANTS[var2]);
            this.topSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + VARIANTS[var2] + "_top");
        }
    }
}

