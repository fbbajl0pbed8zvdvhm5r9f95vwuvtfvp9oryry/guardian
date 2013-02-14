package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SignBlock extends BlockWithBlockEntity {
    private Class<? extends BlockEntity> blockEntityType;
    private boolean standing;

    protected SignBlock(int var1, Class<? extends BlockEntity> var2, boolean var3) {
        super(var1, Material.WOOD);
        this.standing = var3;
        this.blockEntityType = var2;
        float var4 = 0.25F;
        float var5 = 1.0F;
        this.setShape(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, var5, 0.5F + var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return Block.PLANKS.getSprite(var1);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        if (!this.standing) {
            int var5 = var1.getBlockMetadata(var2, var3, var4);
            float var6 = 0.28125F;
            float var7 = 0.78125F;
            float var8 = 0.0F;
            float var9 = 1.0F;
            float var10 = 0.125F;
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            if (var5 == 2) {
                this.setShape(var8, var6, 1.0F - var10, var9, var7, 1.0F);
            }

            if (var5 == 3) {
                this.setShape(var8, var6, 0.0F, var9, var7, var10);
            }

            if (var5 == 4) {
                this.setShape(1.0F - var10, var6, var8, 1.0F, var7, var9);
            }

            if (var5 == 5) {
                this.setShape(0.0F, var6, var8, var10, var7, var9);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getOutlineShape(var1, var2, var3, var4);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        try {
            return this.blockEntityType.newInstance();
        } catch (Exception var3) {
            throw new RuntimeException(var3);
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.SIGN.id;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = false;
        if (this.standing) {
            if (!var1.getMaterial(var2, var3 - 1, var4).isSolid()) {
                var6 = true;
            }
        } else {
            int var7 = var1.getBlockMetadata(var2, var3, var4);
            var6 = true;
            if (var7 == 2 && var1.getMaterial(var2, var3, var4 + 1).isSolid()) {
                var6 = false;
            }

            if (var7 == 3 && var1.getMaterial(var2, var3, var4 - 1).isSolid()) {
                var6 = false;
            }

            if (var7 == 4 && var1.getMaterial(var2 + 1, var3, var4).isSolid()) {
                var6 = false;
            }

            if (var7 == 5 && var1.getMaterial(var2 - 1, var3, var4).isSolid()) {
                var6 = false;
            }
        }

        if (var6) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
        }

        super.neighborChanged(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.SIGN.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

