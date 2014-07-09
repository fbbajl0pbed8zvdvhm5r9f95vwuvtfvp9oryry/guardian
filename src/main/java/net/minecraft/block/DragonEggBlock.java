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
                FallingBlockEntity var5 = new FallingBlockEntity(var1, var2.getX() + 0.5F, var2.getY(), var2.getZ() + 0.5F, this.defaultState());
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
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() == this) {
            for (int var4 = 0; var4 < 1000; var4++) {
                BlockPos var5 = var2.add(
                    var1.random.nextInt(16) - var1.random.nextInt(16),
                    var1.random.nextInt(8) - var1.random.nextInt(8),
                    var1.random.nextInt(16) - var1.random.nextInt(16)
                );
                if (var1.getBlockState(var5).getBlock().material == Material.AIR) {
                    if (!var1.isClient) {
                        var1.setBlockState(var5, var3, 2);
                        var1.removeBlock(var2);
                    } else {
                        short var6 = 128;

                        for (int var7 = 0; var7 < var6; var7++) {
                            double var8 = var1.random.nextDouble();
                            float var10 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var11 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var12 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            double var13 = var5.getX() + (var2.getX() - var5.getX()) * var8 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            double var15 = var5.getY() + (var2.getY() - var5.getY()) * var8 + var1.random.nextDouble() * 1.0 - 0.5;
                            double var17 = var5.getZ() + (var2.getZ() - var5.getZ()) * var8 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            var1.addParticle(ParticleType.PORTAL, var13, var15, var17, var10, var11, var12);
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

