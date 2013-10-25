package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class MyceliumBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5573;
    @Environment(EnvType.CLIENT)
    private Texture field_5574;

    protected MyceliumBlock() {
        super(Material.GRASS);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.field_5573;
        } else {
            return var1 == 0 ? Blocks.DIRT.getSideTexture(var1) : this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_4794(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.field_5573;
        }

        if (var5 == 0) {
            return Blocks.DIRT.getSideTexture(var5);
        }

        Material var6 = var1.getBlock(var2, var3 + 1, var4).getMaterial();
        return var6 != Material.SNOW_LAYER && var6 != Material.SNOW ? this.side : this.field_5574;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.field_5573 = var1.registerTexture(this.getTextureName() + "_top");
        this.field_5574 = var1.registerTexture("grass_side_snowed");
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            if (var1.method_3720(var2, var3 + 1, var4) < 4 && var1.getBlock(var2, var3 + 1, var4).getOpacity() > 2) {
                var1.method_4719(var2, var3, var4, Blocks.DIRT);
            } else if (var1.method_3720(var2, var3 + 1, var4) >= 9) {
                for (int var6 = 0; var6 < 4; var6++) {
                    int var7 = var2 + var5.nextInt(3) - 1;
                    int var8 = var3 + var5.nextInt(5) - 3;
                    int var9 = var4 + var5.nextInt(3) - 1;
                    Block var10 = var1.getBlock(var7, var8 + 1, var9);
                    if (var1.getBlock(var7, var8, var9) == Blocks.DIRT
                        && var1.getBlockData(var7, var8, var9) == 0
                        && var1.method_3720(var7, var8 + 1, var9) >= 4
                        && var10.getOpacity() <= 2) {
                        var1.method_4719(var7, var8, var9, this);
                    }
                }
            }
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Blocks.DIRT.method_398(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        super.spawnParticles(var1, var2, var3, var4, var5);
        if (var5.nextInt(10) == 0) {
            var1.spawnParticle("townaura", var2 + var5.nextFloat(), var3 + 1.1F, var4 + var5.nextFloat(), 0.0, 0.0, 0.0);
        }
    }
}

