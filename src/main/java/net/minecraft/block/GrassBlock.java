package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class GrassBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5555;
    @Environment(EnvType.CLIENT)
    private Texture field_5556;
    @Environment(EnvType.CLIENT)
    private Texture field_5557;

    protected GrassBlock(int var1) {
        super(var1, Material.GRASS);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.field_5555;
        } else {
            return var1 == 0 ? Block.DIRT.getSideTexture(var1) : this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_4794(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.field_5555;
        }

        if (var5 == 0) {
            return Block.DIRT.getSideTexture(var5);
        }

        Material var6 = var1.getMaterial(var2, var3 + 1, var4);
        return var6 != Material.SNOW_LAYER && var6 != Material.SNOW ? this.side : this.field_5556;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.field_5555 = var1.registerTexture(this.getTextureName() + "_top");
        this.field_5556 = var1.registerTexture(this.getTextureName() + "_side_snowed");
        this.field_5557 = var1.registerTexture(this.getTextureName() + "_side_overlay");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return GrassColors.getColor(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_459(int var1) {
        return this.getColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        int var5 = 0;
        int var6 = 0;
        int var7 = 0;

        for (int var8 = -1; var8 <= 1; var8++) {
            for (int var9 = -1; var9 <= 1; var9++) {
                int var10 = var1.getBiome(var2 + var9, var4 + var8).getGrassColor();
                var5 += (var10 & 0xFF0000) >> 16;
                var6 += (var10 & 0xFF00) >> 8;
                var7 += var10 & 0xFF;
            }
        }

        return (var5 / 9 & 0xFF) << 16 | (var6 / 9 & 0xFF) << 8 | var7 / 9 & 0xFF;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            if (var1.method_3720(var2, var3 + 1, var4) < 4 && Block.field_494[var1.getBlock(var2, var3 + 1, var4)] > 2) {
                var1.method_4719(var2, var3, var4, Block.DIRT.id);
            } else if (var1.method_3720(var2, var3 + 1, var4) >= 9) {
                for (int var6 = 0; var6 < 4; var6++) {
                    int var7 = var2 + var5.nextInt(3) - 1;
                    int var8 = var3 + var5.nextInt(5) - 3;
                    int var9 = var4 + var5.nextInt(3) - 1;
                    int var10 = var1.getBlock(var7, var8 + 1, var9);
                    if (var1.getBlock(var7, var8, var9) == Block.DIRT.id && var1.method_3720(var7, var8 + 1, var9) >= 4 && Block.field_494[var10] <= 2) {
                        var1.method_4719(var7, var8, var9, Block.GRASS_BLOCK.id);
                    }
                }
            }
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.DIRT.method_398(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    public static Texture method_4773() {
        return Block.GRASS_BLOCK.field_5557;
    }
}

