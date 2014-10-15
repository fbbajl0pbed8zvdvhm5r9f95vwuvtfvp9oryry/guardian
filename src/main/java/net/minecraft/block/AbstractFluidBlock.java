package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractFluidBlock extends Block {
    public static final IntProperty LEVEL = IntProperty.of("level", 0, 15);

    protected AbstractFluidBlock(Material var1) {
        super(var1);
        this.setDefaultState(this.stateManager.getDefaultState().with(LEVEL, 0));
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.setTickRandomly(true);
    }

    @Override
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return this.material != Material.LAVA;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return this.material == Material.WATER ? BiomeColors.getWaterColor(var1, var2) : 16777215;
    }

    public static float getHeightPercent(int var0) {
        if (var0 >= 8) {
            var0 = 0;
        }

        return (var0 + 1) / 9.0F;
    }

    protected int getFluidLevel(BlockView var1, BlockPos var2) {
        return var1.getBlockState(var2).getBlock().getMaterial() == this.material ? (Integer)var1.getBlockState(var2).get(LEVEL) : -1;
    }

    protected int getFlowReduction(BlockView var1, BlockPos var2) {
        int var3 = this.getFluidLevel(var1, var2);
        return var3 >= 8 ? 0 : var3;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean canCollide(BlockState var1, boolean var2) {
        return var2 && (Integer)var1.get(LEVEL) == 0;
    }

    @Override
    public boolean hasCollision(BlockView var1, BlockPos var2, Direction var3) {
        Material var4 = var1.getBlockState(var2).getBlock().getMaterial();
        if (var4 == this.material) {
            return false;
        } else if (var3 == Direction.UP) {
            return true;
        } else {
            return var4 == Material.ICE ? false : super.hasCollision(var1, var2, var3);
        }
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        if (var1.getBlockState(var2).getBlock().getMaterial() == this.material) {
            return false;
        } else {
            return var3 == Direction.UP ? true : super.isSideInvisible(var1, var2, var3);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldDisableCullingSides(BlockView var1, BlockPos var2) {
        for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = -1; var4 <= 1; var4++) {
                BlockState var5 = var1.getBlockState(var2.add(var3, 0, var4));
                Block var6 = var5.getBlock();
                Material var7 = var6.getMaterial();
                if (var7 != this.material && !var6.isFullBlock()) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public int getBlockType() {
        return 1;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    protected Vec3d getFluidVec(BlockView var1, BlockPos var2) {
        Vec3d var3 = new Vec3d(0.0, 0.0, 0.0);
        int var4 = this.getFlowReduction(var1, var2);

        for (Direction var6 : class_2560.HORIZONTAL) {
            BlockPos var7 = var2.offset(var6);
            int var8 = this.getFlowReduction(var1, var7);
            if (var8 < 0) {
                if (!var1.getBlockState(var7).getBlock().getMaterial().blocksMovement()) {
                    var8 = this.getFlowReduction(var1, var7.down());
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
            for (Direction var11 : class_2560.HORIZONTAL) {
                BlockPos var12 = var2.offset(var11);
                if (this.hasCollision(var1, var12, var11) || this.hasCollision(var1, var12.up(), var11)) {
                    var3 = var3.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }

        return var3.normalize();
    }

    @Override
    public Vec3d onEntityCollision(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return var4.add(this.getFluidVec(var1, var2));
    }

    @Override
    public int getTickRate(World var1) {
        if (this.material == Material.WATER) {
            return 5;
        } else if (this.material == Material.LAVA) {
            return var1.dimension.hasNoSkylight() ? 10 : 30;
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBrightness(BlockView var1, BlockPos var2) {
        int var3 = var1.getLight(var2, 0);
        int var4 = var1.getLight(var2.up(), 0);
        int var5 = var3 & 0xFF;
        int var6 = var4 & 0xFF;
        int var7 = var3 >> 16 & 0xFF;
        int var8 = var4 >> 16 & 0xFF;
        return (var5 > var6 ? var5 : var6) | (var7 > var8 ? var7 : var8) << 16;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return this.material == Material.WATER ? RenderLayer.TRANSLUCENT : RenderLayer.SOLID;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        double var5 = var2.getX();
        double var7 = var2.getY();
        double var9 = var2.getZ();
        if (this.material == Material.WATER) {
            int var11 = (Integer)var3.get(LEVEL);
            if (var11 > 0 && var11 < 8) {
                if (var4.nextInt(64) == 0) {
                    var1.playSound(var5 + 0.5, var7 + 0.5, var9 + 0.5, "liquid.water", var4.nextFloat() * 0.25F + 0.75F, var4.nextFloat() * 1.0F + 0.5F, false);
                }
            } else if (var4.nextInt(10) == 0) {
                var1.addParticle(ParticleType.SUSPENDED, var5 + var4.nextFloat(), var7 + var4.nextFloat(), var9 + var4.nextFloat(), 0.0, 0.0, 0.0);
            }
        }

        if (this.material == Material.LAVA
            && var1.getBlockState(var2.up()).getBlock().getMaterial() == Material.AIR
            && !var1.getBlockState(var2.up()).getBlock().hasTransparency()) {
            if (var4.nextInt(100) == 0) {
                double var18 = var5 + var4.nextFloat();
                double var13 = var7 + this.boundingBoxMaxY;
                double var15 = var9 + var4.nextFloat();
                var1.addParticle(ParticleType.LAVA, var18, var13, var15, 0.0, 0.0, 0.0);
                var1.playSound(var18, var13, var15, "liquid.lavapop", 0.2F + var4.nextFloat() * 0.2F, 0.9F + var4.nextFloat() * 0.15F, false);
            }

            if (var4.nextInt(200) == 0) {
                var1.playSound(var5, var7, var9, "liquid.lava", 0.2F + var4.nextFloat() * 0.2F, 0.9F + var4.nextFloat() * 0.15F, false);
            }
        }

        if (var4.nextInt(10) == 0 && World.isOpaque(var1, var2.down())) {
            Material var19 = var1.getBlockState(var2.down(2)).getBlock().getMaterial();
            if (!var19.blocksMovement() && !var19.isFluid()) {
                double var12 = var5 + var4.nextFloat();
                double var14 = var7 - 1.05;
                double var16 = var9 + var4.nextFloat();
                if (this.material == Material.WATER) {
                    var1.addParticle(ParticleType.WATER_DRIP, var12, var14, var16, 0.0, 0.0, 0.0);
                } else {
                    var1.addParticle(ParticleType.LAVA_DRIP, var12, var14, var16, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static double getDirection(BlockView var0, BlockPos var1, Material var2) {
        Vec3d var3 = getFlowingFluidByMaterial(var2).getFluidVec(var0, var1);
        return var3.x == 0.0 && var3.z == 0.0 ? -1000.0 : MathHelper.atan2(var3.z, var3.x) - (Math.PI / 2);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.canChangeFromLava(var1, var2, var3);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.canChangeFromLava(var1, var2, var3);
    }

    public boolean canChangeFromLava(World var1, BlockPos var2, BlockState var3) {
        if (this.material == Material.LAVA) {
            boolean var4 = false;

            for (Direction var8 : Direction.values()) {
                if (var8 != Direction.DOWN && var1.getBlockState(var2.offset(var8)).getBlock().getMaterial() == Material.WATER) {
                    var4 = true;
                    break;
                }
            }

            if (var4) {
                Integer var9 = (Integer)var3.get(LEVEL);
                if (var9 == 0) {
                    var1.setBlockState(var2, Blocks.OBSIDIAN.getDefaultState());
                    this.playExtinguishEffects(var1, var2);
                    return true;
                }

                if (var9 <= 4) {
                    var1.setBlockState(var2, Blocks.COBBLESTONE.getDefaultState());
                    this.playExtinguishEffects(var1, var2);
                    return true;
                }
            }
        }

        return false;
    }

    protected void playExtinguishEffects(World var1, BlockPos var2) {
        double var3 = var2.getX();
        double var5 = var2.getY();
        double var7 = var2.getZ();
        var1.playSound(var3 + 0.5, var5 + 0.5, var7 + 0.5, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

        for (int var9 = 0; var9 < 8; var9++) {
            var1.addParticle(ParticleType.SMOKE_LARGE, var3 + Math.random(), var5 + 1.2, var7 + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(LEVEL, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(LEVEL);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, LEVEL);
    }

    public static FlowingFluidBlock getFlowingFluidByMaterial(Material var0) {
        if (var0 == Material.WATER) {
            return Blocks.FLOWING_WATER;
        } else if (var0 == Material.LAVA) {
            return Blocks.FLOWING_LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }

    public static FluidBlock getFluidByMaterial(Material var0) {
        if (var0 == Material.WATER) {
            return Blocks.WATER;
        } else if (var0 == Material.LAVA) {
            return Blocks.LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }
}

