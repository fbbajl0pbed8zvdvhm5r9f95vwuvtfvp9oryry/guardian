package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class FarmlandBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5549;
    @Environment(EnvType.CLIENT)
    private Texture field_5550;

    protected FarmlandBlock(int var1) {
        super(var1, Material.DIRT);
        this.setTickRandomly(true);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.method_462(255);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return Box.getLocalPool().getOrCreate(var2 + 0, var3 + 0, var4 + 0, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return var2 > 0 ? this.field_5549 : this.field_5550;
        } else {
            return Block.DIRT.getSideTexture(var1);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!this.method_311(var1, var2, var3, var4) && !var1.isBeingRainedOn(var2, var3 + 1, var4)) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if (var6 > 0) {
                var1.method_4718(var2, var3, var4, var6 - 1, 2);
            } else if (!this.method_310(var1, var2, var3, var4)) {
                var1.method_4719(var2, var3, var4, Block.DIRT.id);
            }
        } else {
            var1.method_4718(var2, var3, var4, 7, 2);
        }
    }

    @Override
    public void method_417(World var1, int var2, int var3, int var4, Entity var5, float var6) {
        if (!var1.isClient && var1.random.nextFloat() < var6 - 0.5F) {
            if (!(var5 instanceof PlayerEntity) && !var1.getGameRules().getBoolean("mobGriefing")) {
                return;
            }

            var1.method_4719(var2, var3, var4, Block.DIRT.id);
        }
    }

    private boolean method_310(World var1, int var2, int var3, int var4) {
        byte var5 = 0;

        for (int var6 = var2 - var5; var6 <= var2 + var5; var6++) {
            for (int var7 = var4 - var5; var7 <= var4 + var5; var7++) {
                int var8 = var1.getBlock(var6, var3 + 1, var7);
                if (var8 == Block.WHEAT.id
                    || var8 == Block.MELON_STEM.id
                    || var8 == Block.PUMPKIN_STEM.id
                    || var8 == Block.POTATOES.id
                    || var8 == Block.CARROTS.id) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean method_311(World var1, int var2, int var3, int var4) {
        for (int var5 = var2 - 4; var5 <= var2 + 4; var5++) {
            for (int var6 = var3; var6 <= var3 + 1; var6++) {
                for (int var7 = var4 - 4; var7 <= var4 + 4; var7++) {
                    if (var1.getMaterial(var5, var6, var7) == Material.WATER) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        super.onNeighborUpdate(var1, var2, var3, var4, var5);
        Material var6 = var1.getMaterial(var2, var3 + 1, var4);
        if (var6.isSolid()) {
            var1.method_4719(var2, var3, var4, Block.DIRT.id);
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.DIRT.method_398(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Block.DIRT.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5549 = var1.registerTexture(this.getTextureName() + "_wet");
        this.field_5550 = var1.registerTexture(this.getTextureName() + "_dry");
    }
}

