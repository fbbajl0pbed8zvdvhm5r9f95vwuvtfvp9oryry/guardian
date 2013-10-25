package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CactusBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5523;
    @Environment(EnvType.CLIENT)
    private Texture field_5524;

    protected CactusBlock() {
        super(Material.CACTUS);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.isAir(var2, var3 + 1, var4)) {
            int var6 = 1;

            while (var1.getBlock(var2, var3 - var6, var4) == this) {
                var6++;
            }

            if (var6 < 3) {
                int var7 = var1.getBlockData(var2, var3, var4);
                if (var7 == 15) {
                    var1.method_4719(var2, var3 + 1, var4, this);
                    var1.method_4718(var2, var3, var4, 0, 4);
                    this.onNeighborUpdate(var1, var2, var3 + 1, var4, this);
                } else {
                    var1.method_4718(var2, var3, var4, var7 + 1, 4);
                }
            }
        }
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        return Box.method_22400().method_22403(var2 + var5, var3, var4 + var5, var2 + 1 - var5, var3 + 1 - var5, var4 + 1 - var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        return Box.method_22400().method_22403(var2 + var5, var3, var4 + var5, var2 + 1 - var5, var3 + 1, var4 + 1 - var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.field_5523;
        } else {
            return var1 == 0 ? this.field_5524 : this.side;
        }
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 13;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return !super.canPlaceBlockAt(var1, var2, var3, var4) ? false : this.canStayPlaced(var1, var2, var3, var4);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            var1.method_4715(var2, var3, var4, true);
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2 + 1, var3, var4).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2, var3, var4 - 1).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2, var3, var4 + 1).getMaterial().isSolid()) {
            return false;
        }

        Block var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 == Blocks.CACTUS || var5 == Blocks.field_7431;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        var5.damage(DamageSource.CACTUS, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.field_5523 = var1.registerTexture(this.getTextureName() + "_top");
        this.field_5524 = var1.registerTexture(this.getTextureName() + "_bottom");
    }
}

