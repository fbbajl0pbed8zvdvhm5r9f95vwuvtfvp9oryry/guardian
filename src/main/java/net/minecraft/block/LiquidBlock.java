package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class LiquidBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 15);

    protected LiquidBlock(Material material) {
        super(material);
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
        this.setTicksRandomly(true);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return FULL_BLOCK_SHAPE;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return this.material != Material.LAVA;
    }

    public static float getHeightLoss(int i) {
        if (i >= 8) {
            i = 0;
        }

        return (i + 1) / 9.0F;
    }

    protected int getLiquidState(BlockState blockState) {
        return blockState.getMaterial() == this.material ? blockState.get(LEVEL) : -1;
    }

    protected int getLiquidDepth(BlockState blockState) {
        int i = this.getLiquidState(blockState);
        return i >= 8 ? 0 : i;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canRayTrace(BlockState blockState, boolean bl) {
        return bl && blockState.get(LEVEL) == 0;
    }

    private boolean isFaceSolid(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        Material material = blockState.getMaterial();
        if (material == this.material) {
            return false;
        }

        if (direction == Direction.UP) {
            return true;
        }

        if (material == Material.ICE) {
            return false;
        }

        boolean bl = block == Blocks.GLASS
            || block == Blocks.STAINED_GLASS
            || block == Blocks.GLOWSTONE
            || block == Blocks.SEA_LANTERN
            || block instanceof AbstractLeavesBlock
            || block == Blocks.CAULDRON
            || block == Blocks.BARRIER
            || block == Blocks.BEACON
            || block == Blocks.END_GATEWAY
            || block == Blocks.PISTON
            || block instanceof ShulkerBoxBlock
            || block == Blocks.TNT
            || block instanceof StairsBlock;
        return !bl && blockState.getFaceShape(worldView, blockPos, direction) == FaceShape.SOLID;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (worldView.getBlockState(blockPos.offset(direction)).getMaterial() == this.material) {
            return false;
        } else {
            return direction == Direction.UP ? true : super.shouldRenderFace(blockState, worldView, blockPos, direction);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean isNeighboringGap(WorldView worldView, BlockPos blockPos) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockState blockState = worldView.getBlockState(blockPos.add(i, 0, j));
                if (blockState.getMaterial() != this.material && !blockState.isOpaque()) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.LIQUID;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.AIR;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    protected Vec3d getFlow(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        double d = 0.0;
        double e = 0.0;
        double f = 0.0;
        int i = this.getLiquidDepth(blockState);
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            pooledMutable.set(blockPos).move(direction);
            int j = this.getLiquidDepth(worldView.getBlockState(pooledMutable));
            if (j < 0) {
                if (!worldView.getBlockState(pooledMutable).getMaterial().blocksMovement()) {
                    j = this.getLiquidDepth(worldView.getBlockState(pooledMutable.down()));
                    if (j >= 0) {
                        int k = j - (i - 8);
                        d += direction.getOffsetX() * k;
                        e += direction.getOffsetY() * k;
                        f += direction.getOffsetZ() * k;
                    }
                }
            } else if (j >= 0) {
                int l = j - i;
                d += direction.getOffsetX() * l;
                e += direction.getOffsetY() * l;
                f += direction.getOffsetZ() * l;
            }
        }

        Vec3d vec3d = new Vec3d(d, e, f);
        if (blockState.get(LEVEL) >= 8) {
            for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                pooledMutable.set(blockPos).move(direction2);
                if (this.isFaceSolid(worldView, pooledMutable, direction2) || this.isFaceSolid(worldView, pooledMutable.up(), direction2)) {
                    vec3d = vec3d.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }

        pooledMutable.release();
        return vec3d.normalize();
    }

    @Override
    public Vec3d applyMaterialDrag(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
        return vec3d.add(this.getFlow(world, blockPos, world.getBlockState(blockPos)));
    }

    @Override
    public int getTickRate(World world) {
        if (this.material == Material.WATER) {
            return 5;
        } else if (this.material == Material.LAVA) {
            return world.dimension.hasCeiling() ? 10 : 30;
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = worldView.getLightColor(blockPos, 0);
        int j = worldView.getLightColor(blockPos.up(), 0);
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.material == Material.WATER ? BlockLayer.TRANSLUCENT : BlockLayer.SOLID;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        if (this.material == Material.WATER) {
            int i = blockState.get(LEVEL);
            if (i > 0 && i < 8) {
                if (random.nextInt(64) == 0) {
                    world.playSound(
                        d + 0.5,
                        e + 0.5,
                        f + 0.5,
                        SoundEvents.BLOCK_WATER_AMBIENT,
                        SoundCategory.BLOCKS,
                        random.nextFloat() * 0.25F + 0.75F,
                        random.nextFloat() + 0.5F,
                        false
                    );
                }
            } else if (random.nextInt(10) == 0) {
                world.addParticle(ParticleType.SUSPENDED, d + random.nextFloat(), e + random.nextFloat(), f + random.nextFloat(), 0.0, 0.0, 0.0);
            }
        }

        if (this.material == Material.LAVA
            && world.getBlockState(blockPos.up()).getMaterial() == Material.AIR
            && !world.getBlockState(blockPos.up()).isSolidRender()) {
            if (random.nextInt(100) == 0) {
                double g = d + random.nextFloat();
                double h = e + blockState.getShape(world, blockPos).maxY;
                double j = f + random.nextFloat();
                world.addParticle(ParticleType.LAVA, g, h, j, 0.0, 0.0, 0.0);
                world.playSound(
                    g, h, j, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false
                );
            }

            if (random.nextInt(200) == 0) {
                world.playSound(
                    d, e, f, SoundEvents.BLOCK_LAVA_AMBIENT, SoundCategory.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false
                );
            }
        }

        if (random.nextInt(10) == 0 && world.getBlockState(blockPos.down()).isFullBlock()) {
            Material material = world.getBlockState(blockPos.down(2)).getMaterial();
            if (!material.blocksMovement() && !material.isLiquid()) {
                double k = d + random.nextFloat();
                double l = e - 1.05;
                double m = f + random.nextFloat();
                if (this.material == Material.WATER) {
                    world.addParticle(ParticleType.DRIP_WATER, k, l, m, 0.0, 0.0, 0.0);
                } else {
                    world.addParticle(ParticleType.DRIP_LAVA, k, l, m, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static float getFlowAngle(WorldView worldView, BlockPos blockPos, Material material, BlockState blockState) {
        Vec3d vec3d = getFlowing(material).getFlow(worldView, blockPos, blockState);
        return vec3d.x == 0.0 && vec3d.z == 0.0 ? -1000.0F : (float)MathHelper.fastAtan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.checkSpreadCollisions(world, blockPos, blockState);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.checkSpreadCollisions(world, blockPos, blockState);
    }

    public boolean checkSpreadCollisions(World world, BlockPos blockPos, BlockState blockState) {
        if (this.material == Material.LAVA) {
            boolean bl = false;

            for (Direction direction : Direction.values()) {
                if (direction != Direction.DOWN && world.getBlockState(blockPos.offset(direction)).getMaterial() == Material.WATER) {
                    bl = true;
                    break;
                }
            }

            if (bl) {
                Integer integer = blockState.get(LEVEL);
                if (integer == 0) {
                    world.setBlockState(blockPos, Blocks.OBSIDIAN.defaultState());
                    this.fizz(world, blockPos);
                    return true;
                }

                if (integer <= 4) {
                    world.setBlockState(blockPos, Blocks.COBBLESTONE.defaultState());
                    this.fizz(world, blockPos);
                    return true;
                }
            }
        }

        return false;
    }

    protected void fizz(World world, BlockPos blockPos) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        world.playSound(
            null, blockPos, SoundEvents.BLOCK_LAVA_EXTINGUISH, SoundCategory.BLOCKS, 0.5F, 2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F
        );

        for (int i = 0; i < 8; i++) {
            world.addParticle(ParticleType.SMOKE_LARGE, d + Math.random(), e + 1.2, f + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(LEVEL, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(LEVEL);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }

    public static FlowingLiquidBlock getFlowing(Material material) {
        if (material == Material.WATER) {
            return Blocks.FLOWING_WATER;
        } else if (material == Material.LAVA) {
            return Blocks.FLOWING_LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }

    public static LiquidSourceBlock getSource(Material material) {
        if (material == Material.WATER) {
            return Blocks.WATER;
        } else if (material == Material.LAVA) {
            return Blocks.LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }

    public static float getHeight(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = blockState.get(LEVEL);
        return (i & 7) == 0 && worldView.getBlockState(blockPos.up()).getMaterial() == Material.WATER ? 1.0F : 1.0F - getHeightLoss(i);
    }

    public static float getHeightY(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockPos.getY() + getHeight(blockState, worldView, blockPos);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

