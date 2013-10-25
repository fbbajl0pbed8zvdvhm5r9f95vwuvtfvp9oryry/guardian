package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public abstract class LogBlock extends PillarBlock {
    @Environment(EnvType.CLIENT)
    protected Texture[] field_7462;
    @Environment(EnvType.CLIENT)
    protected Texture[] field_7463;

    public LogBlock() {
        super(Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setBlockSoundGroup(WOOD_SOUND_GROUP);
    }

    public static int method_495(int var0) {
        return var0 & 3;
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Item.fromBlock(this);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        byte var7 = 4;
        int var8 = var7 + 1;
        if (var1.isRegionLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
            for (int var9 = -var7; var9 <= var7; var9++) {
                for (int var10 = -var7; var10 <= var7; var10++) {
                    for (int var11 = -var7; var11 <= var7; var11++) {
                        if (var1.getBlock(var2 + var9, var3 + var10, var4 + var11).getMaterial() == Material.FOLIAGE) {
                            int var12 = var1.getBlockData(var2 + var9, var3 + var10, var4 + var11);
                            if ((var12 & 8) == 0) {
                                var1.method_4718(var2 + var9, var3 + var10, var4 + var11, var12 | 8, 4);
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
        return this.field_7462[var1 % this.field_7462.length];
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Texture method_5543(int var1) {
        return this.field_7463[var1 % this.field_7463.length];
    }
}

