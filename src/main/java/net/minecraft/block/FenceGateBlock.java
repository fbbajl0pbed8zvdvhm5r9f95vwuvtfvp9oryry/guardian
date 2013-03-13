package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FenceGateBlock extends FacingBlock {
    public FenceGateBlock(int var1) {
        super(var1, Material.WOOD);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Block.PLANKS.getSideTexture(var1);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return !var1.getMaterial(var2, var3 - 1, var4).isSolid() ? false : super.canPlaceBlockAt(var1, var2, var3, var4);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if (method_312(var5)) {
            return null;
        } else {
            return var5 != 2 && var5 != 0
                ? Box.getLocalPool().getOrCreate(var2 + 0.375F, var3, var4, var2 + 0.625F, var3 + 1.5F, var4 + 1)
                : Box.getLocalPool().getOrCreate(var2, var3, var4 + 0.375F, var2 + 1, var3 + 1.5F, var4 + 0.625F);
        }
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = getRotation(var1.getBlockData(var2, var3, var4));
        if (var5 != 2 && var5 != 0) {
            this.setBoundingBox(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
        }
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return method_312(var1.getBlockData(var2, var3, var4));
    }

    @Override
    public int getBlockType() {
        return 21;
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        int var7 = (MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
        var1.method_4718(var2, var3, var4, var7, 2);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockData(var2, var3, var4);
        if (method_312(var10)) {
            var1.method_4718(var2, var3, var4, var10 & -5, 2);
        } else {
            int var11 = (MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
            int var12 = getRotation(var10);
            if (var12 == (var11 + 2) % 4) {
                var10 = var11;
            }

            var1.method_4718(var2, var3, var4, var10 | 4, 2);
        }

        var1.dispatchEvent(var5, 1003, var2, var3, var4, 0);
        return true;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            boolean var7 = var1.isAnyFacePowered(var2, var3, var4);
            if (var7 || var5 > 0 && Block.BLOCKS[var5].emitsRedstonePower()) {
                if (var7 && !method_312(var6)) {
                    var1.method_4718(var2, var3, var4, var6 | 4, 2);
                    var1.dispatchEvent(null, 1003, var2, var3, var4, 0);
                } else if (!var7 && method_312(var6)) {
                    var1.method_4718(var2, var3, var4, var6 & -5, 2);
                    var1.dispatchEvent(null, 1003, var2, var3, var4, 0);
                }
            }
        }
    }

    public static boolean method_312(int var0) {
        return (var0 & 4) != 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}

