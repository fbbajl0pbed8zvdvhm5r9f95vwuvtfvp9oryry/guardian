package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class AbstractSignBlock extends BlockWithEntity {
    protected AbstractSignBlock() {
        super(Material.WOOD);
        float var1 = 0.25F;
        float var2 = 1.0F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        this.setBoundingBox(var1, var2);
        return super.getSelectionBox(var1, var2);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return true;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new SignBlockEntity();
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.SIGN;
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        return var9 instanceof SignBlockEntity ? ((SignBlockEntity)var9).onActivate(var4) : false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.SIGN;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return !this.isAdjacentToCactus(var1, var2) && super.canBePlacedAtPos(var1, var2);
    }
}

