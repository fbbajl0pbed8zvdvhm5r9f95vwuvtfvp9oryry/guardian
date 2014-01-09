package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SignBlock extends BlockWithBlockEntity {
    private Class blockEntityType;
    private boolean standing;

    protected SignBlock(Class var1, boolean var2) {
        super(Material.WOOD);
        this.standing = var2;
        this.blockEntityType = var1;
        float var3 = 0.25F;
        float var4 = 1.0F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return Blocks.PLANKS.getSprite(var1);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        if (!this.standing) {
            int var3 = var1.getBlockMetadata(var2);
            float var4 = 0.28125F;
            float var5 = 0.78125F;
            float var6 = 0.0F;
            float var7 = 1.0F;
            float var8 = 0.125F;
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            if (var3 == 2) {
                this.setShape(var6, var4, 1.0F - var8, var7, var5, 1.0F);
            }

            if (var3 == 3) {
                this.setShape(var6, var4, 0.0F, var7, var5, var8);
            }

            if (var3 == 4) {
                this.setShape(1.0F - var8, var4, var6, 1.0F, var5, var7);
            }

            if (var3 == 5) {
                this.setShape(0.0F, var4, var6, var8, var5, var7);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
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
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return true;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        try {
            return (BlockEntity)this.blockEntityType.newInstance();
        } catch (Exception var4) {
            throw new RuntimeException(var4);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.SIGN;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        boolean var4 = false;
        if (this.standing) {
            if (!var1.getBlock(var2.down()).getMaterial().isSolid()) {
                var4 = true;
            }
        } else {
            int var5 = var1.getBlockMetadata(var2);
            var4 = true;
            if (var5 == 2 && var1.getBlock(var2.south()).getMaterial().isSolid()) {
                var4 = false;
            }

            if (var5 == 3 && var1.getBlock(var2.north()).getMaterial().isSolid()) {
                var4 = false;
            }

            if (var5 == 4 && var1.getBlock(var2.east()).getMaterial().isSolid()) {
                var4 = false;
            }

            if (var5 == 5 && var1.getBlock(var2.west()).getMaterial().isSolid()) {
                var4 = false;
            }
        }

        if (var4) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
        }

        super.neighborChanged(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.SIGN;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

