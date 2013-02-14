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

public class LogBlock extends Block {
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle"};
    public static final String[] SPRITE_NAMES = new String[]{"tree_side", "tree_spruce", "tree_birch", "tree_jungle"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sideSprites;
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    protected LogBlock(int var1) {
        super(var1, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getRenderType() {
        return 31;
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

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var9 & 3;
        byte var11 = 0;
        switch (var5) {
            case 0:
            case 1:
                var11 = 0;
                break;
            case 2:
            case 3:
                var11 = 8;
                break;
            case 4:
            case 5:
                var11 = 4;
        }

        return var10 | var11;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        int var3 = var2 & 12;
        int var4 = var2 & 3;
        if (var3 != 0 || var1 != 1 && var1 != 0) {
            if (var3 != 4 || var1 != 5 && var1 != 4) {
                return var3 != 8 || var1 != 2 && var1 != 3 ? this.sideSprites[var4] : this.topSprite;
            } else {
                return this.topSprite;
            }
        } else {
            return this.topSprite;
        }
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 & 3;
    }

    public static int getLogAxis(int var0) {
        return var0 & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List<ItemStack> var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(this.id, 1, getLogAxis(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.topSprite = var1.registerSprite("tree_top");
        this.sideSprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.sideSprites.length; var2++) {
            this.sideSprites[var2] = var1.registerSprite(SPRITE_NAMES[var2]);
        }
    }
}

