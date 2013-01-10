package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceGateBlock extends HorizontalFacingBlock {
    public FenceGateBlock(int var1) {
        super(var1, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return Block.PLANKS.getSprite(var1);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return !var1.getMaterial(var2, var3 - 1, var4).isSolid() ? false : super.canBePlaced(var1, var2, var3, var4);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if (isOpen(var5)) {
            return null;
        } else {
            return var5 != 2 && var5 != 0
                ? Box.getPool().create(var2 + 0.375F, var3, var4, var2 + 0.625F, var3 + 1.5F, var4 + 1)
                : Box.getPool().create(var2, var3, var4 + 0.375F, var2 + 1, var3 + 1.5F, var4 + 0.625F);
        }
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = getFacing(var1.getBlockMetadata(var2, var3, var4));
        if (var5 != 2 && var5 != 0) {
            this.setShape(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return isOpen(var1.getBlockMetadata(var2, var3, var4));
    }

    @Override
    public int getRenderType() {
        return 21;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        int var7 = (MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
        var1.setBlockMetadata(var2, var3, var4, var7, 2);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        if (isOpen(var10)) {
            var1.setBlockMetadata(var2, var3, var4, var10 & -5, 2);
        } else {
            int var11 = (MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
            int var12 = getFacing(var10);
            if (var12 == (var11 + 2) % 4) {
                var10 = var11;
            }

            var1.setBlockMetadata(var2, var3, var4, var10 | 4, 2);
        }

        var1.doEvent(var5, 1003, var2, var3, var4, 0);
        return true;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            boolean var7 = var1.hasNeighborSignal(var2, var3, var4);
            if (var7 || var5 > 0 && Block.BY_ID[var5].isSignalSource() || var5 == 0) {
                if (var7 && !isOpen(var6)) {
                    var1.setBlockMetadata(var2, var3, var4, var6 | 4, 2);
                    var1.doEvent(null, 1003, var2, var3, var4, 0);
                } else if (!var7 && isOpen(var6)) {
                    var1.setBlockMetadata(var2, var3, var4, var6 & -5, 2);
                    var1.doEvent(null, 1003, var2, var3, var4, 0);
                }
            }
        }
    }

    public static boolean isOpen(int var0) {
        return (var0 & 4) != 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

