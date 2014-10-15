package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DragonEggBlock extends Block {
    public DragonEggBlock() {
        super(Material.EGG, MaterialColor.BLACK);
        this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.scheduledTick(var1, var2);
    }

    private void scheduledTick(World var1, BlockPos var2) {
        if (FallingBlock.canFallThrough(var1, var2.down()) && var2.getY() >= 0) {
            byte var3 = 32;
            if (!FallingBlock.instantFall && var1.isRegionLoaded(var2.add(-var3, -var3, -var3), var2.add(var3, var3, var3))) {
                var1.spawnEntity(new FallingBlockEntity(var1, var2.getX() + 0.5F, var2.getY(), var2.getZ() + 0.5F, this.getDefaultState()));
            } else {
                var1.setAir(var2);
                BlockPos var4 = var2;

                while (FallingBlock.canFallThrough(var1, var4) && var4.getY() > 0) {
                    var4 = var4.down();
                }

                if (var4.getY() > 0) {
                    var1.setBlockState(var4, this.getDefaultState(), 2);
                }
            }
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        this.teleport(var1, var2);
        return true;
    }

    @Override
    public void onBlockBreakStart(World var1, BlockPos var2, PlayerEntity var3) {
        this.teleport(var1, var2);
    }

    private void teleport(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() == this) {
            for (int var4 = 0; var4 < 1000; var4++) {
                BlockPos var5 = var2.add(
                    var1.random.nextInt(16) - var1.random.nextInt(16),
                    var1.random.nextInt(8) - var1.random.nextInt(8),
                    var1.random.nextInt(16) - var1.random.nextInt(16)
                );
                if (var1.getBlockState(var5).getBlock().material == Material.AIR) {
                    if (var1.isClient) {
                        for (int var6 = 0; var6 < 128; var6++) {
                            double var7 = var1.random.nextDouble();
                            float var9 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var10 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var11 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            double var12 = var5.getX() + (var2.getX() - var5.getX()) * var7 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            double var14 = var5.getY() + (var2.getY() - var5.getY()) * var7 + var1.random.nextDouble() * 1.0 - 0.5;
                            double var16 = var5.getZ() + (var2.getZ() - var5.getZ()) * var7 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            var1.addParticle(ParticleType.NETHER_PORTAL, var12, var14, var16, var9, var10, var11);
                        }
                    } else {
                        var1.setBlockState(var5, var3, 2);
                        var1.setAir(var2);
                    }

                    return;
                }
            }
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 5;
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
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return null;
    }
}

