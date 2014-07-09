package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class LiquidBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 15);

    protected LiquidBlock(Material var1) {
        super(var1);
        float var2 = 0.0F;
        float var3 = 0.0F;
        this.setShape(0.0F + var3, 0.0F + var2, 0.0F + var3, 1.0F + var3, 1.0F + var2, 1.0F + var3);
        this.setTicksRandomly(true);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(LEVEL, 0);
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return this.material != Material.LAVA;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        if (this.material != Material.WATER) {
            return 16777215;
        }

        int var4 = 0;
        int var5 = 0;
        int var6 = 0;

        for (int var7 = -1; var7 <= 1; var7++) {
            for (int var8 = -1; var8 <= 1; var8++) {
                int var9 = var1.getBiome(var2.add(var8, 0, var7)).waterFogColor;
                var4 += (var9 & 0xFF0000) >> 16;
                var5 += (var9 & 0xFF00) >> 8;
                var6 += var9 & 0xFF;
            }
        }

        return (var4 / 9 & 0xFF) << 16 | (var5 / 9 & 0xFF) << 8 | var6 / 9 & 0xFF;
    }

    public static float getHeightLoss(int var0) {
        if (var0 >= 8) {
            var0 = 0;
        }

        return (var0 + 1) / 9.0F;
    }

    protected int getLiquidState(World var1, BlockPos var2) {
        return var1.getBlockState(var2).getBlock().getMaterial() == this.material ? (Integer)var1.getBlockState(var2).get(LEVEL) : -1;
    }

    protected int getLiquidDepth(WorldView var1, BlockPos var2) {
        if (var1.getBlockState(var2).getBlock().getMaterial() != this.material) {
            return -1;
        }

        int var3 = (Integer)var1.getBlockState(var2).get(LEVEL);
        if (var3 >= 8) {
            var3 = 0;
        }

        return var3;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canRayTrace(BlockState var1, boolean var2) {
        return var2 && (Integer)var1.get(LEVEL) == 0;
    }

    @Override
    public boolean isFaceSolid(WorldView var1, BlockPos var2, Direction var3) {
        Material var4 = var1.getBlockState(var2).getBlock().getMaterial();
        if (var4 == this.material) {
            return false;
        } else if (var3 == Direction.UP) {
            return true;
        } else {
            return var4 == Material.ICE ? false : super.isFaceSolid(var1, var2, var3);
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        Block var4 = var1.getBlockState(var2).getBlock();
        Material var5 = var4.getMaterial();
        if (var5 == this.material) {
            return false;
        }

        if (var3 != Direction.UP) {
            return super.shouldRenderFace(var1, var2, var3);
        }

        if (!var4.isOpaque()) {
            return true;
        }

        for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
                if (var6 != 0 || var7 != 0) {
                    var4 = var1.getBlockState(var2.add(var6, 0, var7)).getBlock();
                    var5 = var4.getMaterial();
                    if (var5 != this.material && !var4.isOpaque()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    protected Vec3d getFlow(WorldView var1, BlockPos var2) {
        Vec3d var3 = new Vec3d(0.0, 0.0, 0.0);
        int var4 = this.getLiquidDepth(var1, var2);

        for (Direction var6 : Direction__Plane.HORIZONTAL) {
            BlockPos var7 = var2.offset(var6);
            int var8 = this.getLiquidDepth(var1, var7);
            if (var8 < 0) {
                if (!var1.getBlockState(var7).getBlock().getMaterial().blocksMovement()) {
                    var8 = this.getLiquidDepth(var1, var7.down());
                    if (var8 >= 0) {
                        int var9 = var8 - (var4 - 8);
                        var3 = var3.add((var7.getX() - var2.getX()) * var9, (var7.getY() - var2.getY()) * var9, (var7.getZ() - var2.getZ()) * var9);
                    }
                }
            } else if (var8 >= 0) {
                int var14 = var8 - var4;
                var3 = var3.add((var7.getX() - var2.getX()) * var14, (var7.getY() - var2.getY()) * var14, (var7.getZ() - var2.getZ()) * var14);
            }
        }

        if ((Integer)var1.getBlockState(var2).get(LEVEL) >= 8) {
            for (Direction var11 : Direction__Plane.HORIZONTAL) {
                BlockPos var12 = var2.offset(var11);
                if (this.isFaceSolid(var1, var12, var11) || this.isFaceSolid(var1, var12.up(), var11)) {
                    var3 = var3.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }

        return var3.normalize();
    }

    @Override
    public Vec3d applyMaterialDrag(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return var4.add(this.getFlow(var1, var2));
    }

    @Override
    public int getTickRate(World var1) {
        if (this.material == Material.WATER) {
            return 5;
        } else if (this.material == Material.LAVA) {
            return var1.dimension.hasNoSky() ? 10 : 30;
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(WorldView var1, BlockPos var2) {
        int var3 = var1.getLightColor(var2, 0);
        int var4 = var1.getLightColor(var2.up(), 0);
        int var5 = var3 & 0xFF;
        int var6 = var4 & 0xFF;
        int var7 = var3 >> 16 & 0xFF;
        int var8 = var4 >> 16 & 0xFF;
        return (var5 > var6 ? var5 : var6) | (var7 > var8 ? var7 : var8) << 16;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.material == Material.WATER ? BlockLayer.TRANSLUCENT : BlockLayer.SOLID;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        double var5 = var2.getX();
        double var7 = var2.getY();
        double var9 = var2.getZ();
        if (this.material == Material.WATER && var4.nextInt(10) == 0) {
            int var11 = (Integer)var3.get(LEVEL);
            if (var11 <= 0 || var11 >= 8) {
                var1.addParticle(ParticleType.SUSPENDED, var5 + var4.nextFloat(), var7 + var4.nextFloat(), var9 + var4.nextFloat(), 0.0, 0.0, 0.0);
            }
        }

        if (this.material == Material.WATER && var4.nextInt(64) == 0) {
            int var18 = (Integer)var3.get(LEVEL);
            if (var18 > 0 && var18 < 8) {
                var1.playSound(var5 + 0.5, var7 + 0.5, var9 + 0.5, "liquid.water", var4.nextFloat() * 0.25F + 0.75F, var4.nextFloat() * 1.0F + 0.5F, false);
            }
        }

        if (this.material == Material.LAVA
            && var1.getBlockState(var2.up()).getBlock().getMaterial() == Material.AIR
            && !var1.getBlockState(var2.up()).getBlock().isSolidRender()) {
            if (var4.nextInt(100) == 0) {
                double var19 = var5 + var4.nextFloat();
                double var13 = var7 + this.maxY;
                double var15 = var9 + var4.nextFloat();
                var1.addParticle(ParticleType.LAVA, var19, var13, var15, 0.0, 0.0, 0.0);
                var1.playSound(var19, var13, var15, "liquid.lavapop", 0.2F + var4.nextFloat() * 0.2F, 0.9F + var4.nextFloat() * 0.15F, false);
            }

            if (var4.nextInt(200) == 0) {
                var1.playSound(var5, var7, var9, "liquid.lava", 0.2F + var4.nextFloat() * 0.2F, 0.9F + var4.nextFloat() * 0.15F, false);
            }
        }

        if (var4.nextInt(10) == 0 && World.hasSolidTop(var1, var2.down())) {
            Material var20 = var1.getBlockState(var2.down(2)).getBlock().getMaterial();
            if (!var20.blocksMovement() && !var20.isLiquid()) {
                double var12 = var5 + var4.nextFloat();
                double var14 = var7 - 1.05;
                double var16 = var9 + var4.nextFloat();
                if (this.material == Material.WATER) {
                    var1.addParticle(ParticleType.DRIP_WATER, var12, var14, var16, 0.0, 0.0, 0.0);
                } else {
                    var1.addParticle(ParticleType.DRIP_LAVA, var12, var14, var16, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static double getFlowAngle(WorldView var0, BlockPos var1, Material var2) {
        Vec3d var3 = getFlowing(var2).getFlow(var0, var1);
        return var3.x == 0.0 && var3.z == 0.0 ? -1000.0 : Math.atan2(var3.z, var3.x) - (Math.PI / 2);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.checkSpreadCollisions(var1, var2, var3);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.checkSpreadCollisions(var1, var2, var3);
    }

    public boolean checkSpreadCollisions(World var1, BlockPos var2, BlockState var3) {
        if (this.material == Material.LAVA) {
            boolean var4 = false;

            for (Direction var8 : Direction.values()) {
                if (var8 != Direction.DOWN && var1.getBlockState(var2.offset(var8)).getBlock().getMaterial() == Material.WATER) {
                    var4 = true;
                    break;
                }
            }

            if (var4) {
                if ((Integer)var3.get(LEVEL) == 0) {
                    var1.setBlock(var2, Blocks.OBSIDIAN);
                    this.fizz(var1, var2);
                    return true;
                }

                if ((Integer)var3.get(LEVEL) <= 4) {
                    var1.setBlock(var2, Blocks.COBBLESTONE);
                    this.fizz(var1, var2);
                    return true;
                }
            }
        }

        return false;
    }

    protected void fizz(World var1, BlockPos var2) {
        double var3 = var2.getX();
        double var5 = var2.getY();
        double var7 = var2.getZ();
        var1.playSound(var3 + 0.5, var5 + 0.5, var7 + 0.5, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

        for (int var9 = 0; var9 < 8; var9++) {
            var1.addParticle(ParticleType.SMOKE_LARGE, var3 + Math.random(), var5 + 1.2, var7 + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(LEVEL, var1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(LEVEL);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }

    public static FlowingLiquidBlock getFlowing(Material var0) {
        if (var0 == Material.WATER) {
            return Blocks.FLOWING_WATER;
        } else if (var0 == Material.LAVA) {
            return Blocks.FLOWING_LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }

    public static LiquidSourceBlock getSource(Material var0) {
        if (var0 == Material.WATER) {
            return Blocks.WATER;
        } else if (var0 == Material.LAVA) {
            return Blocks.LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }
}

