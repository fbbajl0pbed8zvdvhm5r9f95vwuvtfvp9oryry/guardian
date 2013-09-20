package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MovingBlock extends BlockWithBlockEntity {
    public MovingBlock() {
        super(Material.PISTON);
        this.setStrength(-1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return null;
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        if (var7 instanceof MovingBlockEntity) {
            ((MovingBlockEntity)var7).finish();
        } else {
            super.onRemoved(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5) {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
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
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (!var1.isMultiplayer && var1.getBlockEntity(var2, var3, var4) == null) {
            var1.removeBlock(var2, var3, var4);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isMultiplayer) {
            MovingBlockEntity var8 = this.getMovingBlockEntity(var1, var2, var3, var4);
            if (var8 != null) {
                var8.getMovedBlock().dropItems(var1, var2, var3, var4, var8.getBlockMetadata(), 0);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isMultiplayer) {
            var1.getBlockEntity(var2, var3, var4);
        }
    }

    public static BlockEntity createMovingBlockEntity(Block var0, int var1, int var2, boolean var3, boolean var4) {
        return new MovingBlockEntity(var0, var1, var2, var3, var4);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        MovingBlockEntity var5 = this.getMovingBlockEntity(var1, var2, var3, var4);
        if (var5 == null) {
            return null;
        }

        float var6 = var5.getProgress(0.0F);
        if (var5.isExtending()) {
            var6 = 1.0F - var6;
        }

        return this.getCollisionShape(var1, var2, var3, var4, var5.getMovedBlock(), var6, var5.getFacing());
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        MovingBlockEntity var5 = this.getMovingBlockEntity(var1, var2, var3, var4);
        if (var5 != null) {
            Block var6 = var5.getMovedBlock();
            if (var6 == this || var6.getMaterial() == Material.AIR) {
                return;
            }

            var6.updateShape(var1, var2, var3, var4);
            float var7 = var5.getProgress(0.0F);
            if (var5.isExtending()) {
                var7 = 1.0F - var7;
            }

            int var8 = var5.getFacing();
            this.minX = var6.getMinX() - Directions.X_OFFSET[var8] * var7;
            this.minY = var6.getMinY() - Directions.Y_OFFSET[var8] * var7;
            this.minZ = var6.getMinZ() - Directions.Z_OFFSET[var8] * var7;
            this.maxX = var6.getMaxX() - Directions.X_OFFSET[var8] * var7;
            this.maxY = var6.getMaxY() - Directions.Y_OFFSET[var8] * var7;
            this.maxZ = var6.getMaxZ() - Directions.Z_OFFSET[var8] * var7;
        }
    }

    public Box getCollisionShape(World var1, int var2, int var3, int var4, Block var5, float var6, int var7) {
        if (var5 != this && var5.getMaterial() != Material.AIR) {
            Box var8 = var5.getCollisionShape(var1, var2, var3, var4);
            if (var8 == null) {
                return null;
            }

            if (Directions.X_OFFSET[var7] < 0) {
                var8.minX = var8.minX - Directions.X_OFFSET[var7] * var6;
            } else {
                var8.maxX = var8.maxX - Directions.X_OFFSET[var7] * var6;
            }

            if (Directions.Y_OFFSET[var7] < 0) {
                var8.minY = var8.minY - Directions.Y_OFFSET[var7] * var6;
            } else {
                var8.maxY = var8.maxY - Directions.Y_OFFSET[var7] * var6;
            }

            if (Directions.Z_OFFSET[var7] < 0) {
                var8.minZ = var8.minZ - Directions.Z_OFFSET[var7] * var6;
            } else {
                var8.maxZ = var8.maxZ - Directions.Z_OFFSET[var7] * var6;
            }

            return var8;
        } else {
            return null;
        }
    }

    private MovingBlockEntity getMovingBlockEntity(WorldView var1, int var2, int var3, int var4) {
        BlockEntity var5 = var1.getBlockEntity(var2, var3, var4);
        return var5 instanceof MovingBlockEntity ? (MovingBlockEntity)var5 : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Item.byId(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("piston_top_normal");
    }
}

