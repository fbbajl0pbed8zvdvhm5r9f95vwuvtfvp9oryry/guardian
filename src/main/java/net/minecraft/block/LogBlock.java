package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class LogBlock extends PillarBlock {
    public static final String[] field_510 = new String[]{"oak", "spruce", "birch", "jungle"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_6260;
    @Environment(EnvType.CLIENT)
    private Texture[] field_6261;

    protected LogBlock(int var1) {
        super(var1, Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.LOG.id;
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        byte var7 = 4;
        int var8 = var7 + 1;
        if (var1.isRegionLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
            for (int var9 = -var7; var9 <= var7; var9++) {
                for (int var10 = -var7; var10 <= var7; var10++) {
                    for (int var11 = -var7; var11 <= var7; var11++) {
                        int var12 = var1.getBlock(var2 + var9, var3 + var10, var4 + var11);
                        if (var12 == Block.LEAVES.id) {
                            int var13 = var1.getBlockData(var2 + var9, var3 + var10, var4 + var11);
                            if ((var13 & 8) == 0) {
                                var1.method_4718(var2 + var9, var3 + var10, var4 + var11, var13 | 8, 4);
                            }
                        }
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Texture method_5542(int var1) {
        return this.field_6260[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Texture method_5543(int var1) {
        return this.field_6261[var1];
    }

    public static int method_495(int var0) {
        return var0 & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_6260 = new Texture[field_510.length];
        this.field_6261 = new Texture[field_510.length];

        for (int var2 = 0; var2 < this.field_6260.length; var2++) {
            this.field_6260[var2] = var1.registerTexture(this.getTextureName() + "_" + field_510[var2]);
            this.field_6261[var2] = var1.registerTexture(this.getTextureName() + "_" + field_510[var2] + "_top");
        }
    }
}

