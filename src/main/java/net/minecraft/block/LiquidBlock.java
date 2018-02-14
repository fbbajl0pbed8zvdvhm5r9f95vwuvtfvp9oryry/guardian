package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.BlockView;
import net.minecraft.world.RayTraceFluidContext;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class LiquidBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 15);
    public static final VoxelShape FULL_LIQUID_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.8888889F, 1.0);

    protected LiquidBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return 3;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        return this.material != Material.LAVA;
    }

    public static float getHeightLoss(BlockState blockState) {
        int i = blockState.get(LEVEL);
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
    public boolean canRayTrace(BlockState blockState, RayTraceFluidContext rayTraceFluidContext) {
        return rayTraceFluidContext == RayTraceFluidContext.ALWAYS || rayTraceFluidContext == RayTraceFluidContext.SOURCE_ONLY && blockState.get(LEVEL) == 0;
    }

    private boolean isFaceSolid(BlockLightView blockLightView, BlockPos blockPos, Direction direction) {
        BlockState blockState = blockLightView.getBlockState(blockPos);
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

        boolean bl = isExceptionForAttachment(block) || block instanceof StairsBlock;
        return !bl && blockState.getFaceShape(blockLightView, blockPos, direction) == FaceShape.SOLID;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldNotRender(BlockState blockState, BlockState blockState2, Direction direction) {
        return blockState2.getBlock() instanceof LiquidBlock && blockState2.getMaterial() == blockState.getMaterial()
            ? true
            : super.hasAmbientOcclusion(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        BlockState blockState2 = blockView.getBlockState(blockPos.up());
        return blockState2.getBlock() instanceof LiquidBlock && blockState2.getMaterial() == blockState.getMaterial() ? VoxelShapes.block() : FULL_LIQUID_SHAPE;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.LIQUID;
    }

    @Environment(EnvType.CLIENT)
    public boolean isNeighboringGap(BlockLightView blockLightView, BlockPos blockPos) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockPos blockPos2 = blockPos.add(i, 0, j);
                BlockState blockState = blockLightView.getBlockState(blockPos2);
                if (blockState.getMaterial() != this.material && !blockState.isSolidRender(blockLightView, blockPos2)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    protected Vec3d getFlow(BlockLightView blockLightView, BlockPos blockPos, BlockState blockState) {
        double d = 0.0;
        double e = 0.0;
        double f = 0.0;
        int i = this.getLiquidDepth(blockState);
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            pooledMutable.set(blockPos).move(direction);
            int j = this.getLiquidDepth(blockLightView.getBlockState(pooledMutable));
            if (j < 0) {
                if (!blockLightView.getBlockState(pooledMutable).getMaterial().blocksMovement()) {
                    j = this.getLiquidDepth(blockLightView.getBlockState(pooledMutable.down()));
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
                if (this.isFaceSolid(blockLightView, pooledMutable, direction2) || this.isFaceSolid(blockLightView, pooledMutable.up(), direction2)) {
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
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        BlockState blockState2 = world.getBlockState(blockPos.down());
        if (blockState2.getBlock() == Blocks.BUBBLE_COLUMN) {
            boolean bl = blockState2.get(BubbleColumnBlock.DRAG);
            entity.onBubbleColumnSurfaceCollision(bl);
            if (!world.isClient) {
                ServerWorld serverWorld = (ServerWorld)world;

                for (int i = 0; i < 2; i++) {
                    serverWorld.addParticle(
                        ParticleTypes.SPLASH,
                        blockPos.getX() + world.random.nextFloat(),
                        blockPos.getY() + 1,
                        blockPos.getZ() + world.random.nextFloat(),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        1.0
                    );
                    serverWorld.addParticle(
                        ParticleTypes.BUBBLE,
                        blockPos.getX() + world.random.nextFloat(),
                        blockPos.getY() + 1,
                        blockPos.getZ() + world.random.nextFloat(),
                        1,
                        0.0,
                        0.01,
                        0.0,
                        0.2
                    );
                }
            }
        }
    }

    @Override
    public int getTickRate(WorldAccess worldAccess) {
        if (this.material == Material.WATER) {
            return 5;
        } else if (this.material == Material.LAVA) {
            return worldAccess.getDimension().hasCeiling() ? 10 : 30;
        } else {
            return 0;
        }
    }

    @Override
    public BlockLayer getRenderLayer() {
        return this.material == Material.WATER ? BlockLayer.TRANSLUCENT : BlockLayer.SOLID;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        int i = blockLightView.getLightColor(blockPos, 0);
        int j = blockLightView.getLightColor(blockPos.up(), 0);
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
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
                world.addParticle(ParticleTypes.SUSPENDED, d + random.nextFloat(), e + random.nextFloat(), f + random.nextFloat(), 0.0, 0.0, 0.0);
            }

            BlockState blockState2 = world.getBlockState(blockPos.down());
            if (blockState2.getBlock() == Blocks.BUBBLE_COLUMN) {
                boolean bl = blockState2.get(BubbleColumnBlock.DRAG);
                if (bl) {
                    world.addGlobalParticle(ParticleTypes.CURRENT_DOWN, blockPos.getX() + 0.3, blockPos.getY() + 0.8, blockPos.getZ() + 0.3, 0.0, 0.0, 0.0);
                } else {
                    double g = d + random.nextFloat();
                    double h = e + 1.05;
                    double j = f + random.nextFloat();
                    world.addGlobalParticle(ParticleTypes.BUBBLE_POP, g, h, j, 0.0, 0.0, 0.0);
                    world.playSound(
                        g,
                        h,
                        j,
                        SoundEvents.BLOCK_BUBBLE_COLUMN_BUBBLE_POP,
                        SoundCategory.BLOCKS,
                        0.2F + random.nextFloat() * 0.2F,
                        0.9F + random.nextFloat() * 0.15F,
                        false
                    );
                }
            }
        }

        if (this.material == Material.LAVA) {
            BlockPos blockPos2 = blockPos.up();
            if (world.getBlockState(blockPos2).isAir() && !world.getBlockState(blockPos2).isSolidRender(world, blockPos2)) {
                if (random.nextInt(100) == 0) {
                    double k = d + random.nextFloat();
                    double l = e + 1.0;
                    double m = f + random.nextFloat();
                    world.addParticle(ParticleTypes.LAVA, k, l, m, 0.0, 0.0, 0.0);
                    world.playSound(
                        k, l, m, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false
                    );
                }

                if (random.nextInt(200) == 0) {
                    world.playSound(
                        d,
                        e,
                        f,
                        SoundEvents.BLOCK_LAVA_AMBIENT,
                        SoundCategory.BLOCKS,
                        0.2F + random.nextFloat() * 0.2F,
                        0.9F + random.nextFloat() * 0.15F,
                        false
                    );
                }
            }
        }

        if (random.nextInt(10) == 0 && world.getBlockState(blockPos.down()).isFullBlock()) {
            Material material = world.getBlockState(blockPos.down(2)).getMaterial();
            if (!material.blocksMovement() && !material.isLiquid()) {
                double n = d + random.nextFloat();
                double o = e - 1.05;
                double p = f + random.nextFloat();
                if (this.material == Material.WATER) {
                    world.addParticle(ParticleTypes.DRIPPING_WATER, n, o, p, 0.0, 0.0, 0.0);
                } else {
                    world.addParticle(ParticleTypes.DRIPPING_LAVA, n, o, p, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static float getFlowAngle(BlockLightView blockLightView, BlockPos blockPos, Material material, BlockState blockState) {
        Vec3d vec3d = getFlowing(material).getFlow(blockLightView, blockPos, blockState);
        return vec3d.x == 0.0 && vec3d.z == 0.0 ? -1000.0F : (float)MathHelper.fastAtan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            this.checkSpreadCollisions(world, blockPos, blockState);
        }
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

    protected void fizz(WorldAccess worldAccess, BlockPos blockPos) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        worldAccess.playSound(
            null,
            blockPos,
            SoundEvents.BLOCK_LAVA_EXTINGUISH,
            SoundCategory.BLOCKS,
            0.5F,
            2.6F + (worldAccess.getRandom().nextFloat() - worldAccess.getRandom().nextFloat()) * 0.8F
        );

        for (int i = 0; i < 8; i++) {
            worldAccess.addParticle(ParticleTypes.LARGE_SMOKE, d + Math.random(), e + 1.2, f + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }

    public static FlowingLiquidBlock getFlowing(Material material) {
        if (material == Material.WATER) {
            return (FlowingLiquidBlock)Blocks.FLOWING_WATER;
        } else if (material == Material.LAVA) {
            return (FlowingLiquidBlock)Blocks.FLOWING_LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }

    public static LiquidSourceBlock getSource(Material material) {
        if (material == Material.WATER) {
            return (LiquidSourceBlock)Blocks.WATER;
        } else if (material == Material.LAVA) {
            return (LiquidSourceBlock)Blocks.LAVA;
        } else {
            throw new IllegalArgumentException("Invalid material");
        }
    }

    public static float getHeight(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        int i = blockState.get(LEVEL);
        return (i & 7) == 0 && blockLightView.getBlockState(blockPos.up()).getMaterial() == Material.WATER ? 1.0F : 1.0F - getHeightLoss(blockState);
    }

    public static float getHeightY(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        return blockPos.getY() + getHeight(blockState, blockLightView, blockPos);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

