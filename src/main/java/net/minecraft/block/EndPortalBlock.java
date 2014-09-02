package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class EndPortalBlock extends BlockWithEntity {
    protected EndPortalBlock(Material var1) {
        super(var1);
        this.setLightLevel(1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EndPortalBlockEntity();
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        float var3 = 0.0625F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.DOWN ? super.isSideInvisible(var1, var2, var3) : false;
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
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
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (var4.vehicle == null && var4.rider == null && !var1.isClient) {
            var4.teleportToDimension(1);
        }
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return MaterialColor.SPRUCE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        double var5 = var2.getX() + var4.nextFloat();
        double var7 = var2.getY() + 0.8F;
        double var9 = var2.getZ() + var4.nextFloat();
        double var11 = 0.0;
        double var13 = 0.0;
        double var15 = 0.0;
        var1.addParticle(ParticleType.SMOKE, var5, var7, var9, var11, var13, var15);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return null;
    }
}

