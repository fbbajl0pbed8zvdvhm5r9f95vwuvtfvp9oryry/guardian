package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DragonEggBlock extends Block {
    public DragonEggBlock() {
        super(Material.EGG);
        this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        var1.scheduleTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        var1.scheduleTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.tryFall(var1, var2);
    }

    private void tryFall(World var1, BlockPos var2) {
        if (FallingBlock.canFallThrough(var1, var2.down()) && var2.getY() >= 0) {
            byte var3 = 32;
            if (!FallingBlock.fallImmediately && var1.isAreaLoaded(var2.add(-var3, -var3, -var3), var2.add(var3, var3, var3))) {
                FallingBlockEntity var5 = new FallingBlockEntity(var1, var2.getX() + 0.5F, var2.getY(), var2.getZ() + 0.5F, this);
                var1.addEntity(var5);
            } else {
                var1.removeBlock(var2);
                BlockPos var4 = var2;

                while (FallingBlock.canFallThrough(var1, var4) && var4.getY() > 0) {
                    var4 = var4.down();
                }

                if (var4.getY() > 0) {
                    var1.setBlockState(var4, this.defaultState(), 2);
                }
            }
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        this.tryTeleport(var1, var2);
        return true;
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
        this.tryTeleport(var1, var2);
    }

    private void tryTeleport(World var1, BlockPos var2) {
        if (var1.getBlockState(var2).getBlock() == this) {
            for (int var3 = 0; var3 < 1000; var3++) {
                BlockPos var4 = var2.add(
                    var1.random.nextInt(16) - var1.random.nextInt(16),
                    var1.random.nextInt(8) - var1.random.nextInt(8),
                    var1.random.nextInt(16) - var1.random.nextInt(16)
                );
                if (var1.getBlockState(var4).getBlock().material == Material.AIR) {
                    if (!var1.isClient) {
                        var1.setBlockWithMetadata(var4, this, var1.getBlockMetadata(var2), 2);
                        var1.removeBlock(var2);
                    } else {
                        short var5 = 128;

                        for (int var6 = 0; var6 < var5; var6++) {
                            double var7 = var1.random.nextDouble();
                            float var9 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var10 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var11 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            double var12 = var4.getX() + (var2.getX() - var4.getX()) * var7 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            double var14 = var4.getY() + (var2.getY() - var4.getY()) * var7 + var1.random.nextDouble() * 1.0 - 0.5;
                            double var16 = var4.getZ() + (var2.getZ() - var4.getZ()) * var7 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            var1.addParticle(ParticleType.PORTAL, var12, var14, var16, var9, var10, var11);
                        }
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
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byId(0);
    }
}

