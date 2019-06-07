package net.minecraft.block;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.TheEndDimension;

public class FireBlock extends Block {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_15;
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final BooleanProperty UP = PipeBlock.UP;
    private static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = PipeBlock.PROPERTIES_BY_DIRECTION
        .entrySet()
        .stream()
        .filter(entry -> entry.getKey() != Direction.DOWN)
        .collect(Utils.mapCollector());
    private final Object2IntMap<Block> flammability = new Object2IntOpenHashMap<>();
    private final Object2IntMap<Block> burnChance = new Object2IntOpenHashMap<>();

    protected FireBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(UP, false));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return VoxelShapes.empty();
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return this.canBePlaced(blockState, worldAccess, blockPos)
            ? this.getPlacementState(worldAccess, blockPos).set(AGE, blockState.get(AGE))
            : Blocks.AIR.defaultState();
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.getPlacementState(blockPlaceContext.getWorld(), blockPlaceContext.getPos());
    }

    public BlockState getPlacementState(BlockView blockView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState = blockView.getBlockState(blockPos2);
        if (!this.canBurn(blockState) && !Block.m_32626984(blockState, blockView, blockPos2, Direction.UP)) {
            BlockState blockState2 = this.defaultState();

            for (Direction direction : Direction.values()) {
                BooleanProperty booleanProperty = PROPERTIES_BY_DIRECTION.get(direction);
                if (booleanProperty != null) {
                    blockState2 = blockState2.set(booleanProperty, this.canBurn(blockView.getBlockState(blockPos.offset(direction))));
                }
            }

            return blockState2;
        } else {
            return this.defaultState();
        }
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        return Block.m_32626984(worldView.getBlockState(blockPos2), worldView, blockPos2, Direction.UP) || this.isFlammable(worldView, blockPos);
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 30;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (world.getGameRules().getBoolean(GameRules.DO_FIRE_TICK)) {
            if (!blockState.canSurvive(world, blockPos)) {
                world.removeBlock(blockPos, false);
            }

            Block block = world.getBlockState(blockPos.down()).getBlock();
            boolean bl = world.dimension instanceof TheEndDimension && block == Blocks.BEDROCK || block == Blocks.NETHERRACK || block == Blocks.MAGMA;
            int i = blockState.get(AGE);
            if (!bl && world.isRaining() && this.shouldExtinguish(world, blockPos) && random.nextFloat() < 0.2F + i * 0.03F) {
                world.removeBlock(blockPos, false);
            } else {
                int j = Math.min(15, i + random.nextInt(3) / 2);
                if (i != j) {
                    blockState = blockState.set(AGE, j);
                    world.setBlockState(blockPos, blockState, 4);
                }

                if (!bl) {
                    world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world) + random.nextInt(10));
                    if (!this.isFlammable(world, blockPos)) {
                        BlockPos blockPos2 = blockPos.down();
                        if (!Block.m_32626984(world.getBlockState(blockPos2), world, blockPos2, Direction.UP) || i > 3) {
                            world.removeBlock(blockPos, false);
                        }

                        return;
                    }

                    if (i == 15 && random.nextInt(4) == 0 && !this.canBurn(world.getBlockState(blockPos.down()))) {
                        world.removeBlock(blockPos, false);
                        return;
                    }
                }

                boolean bl2 = world.isHumid(blockPos);
                int k = bl2 ? -50 : 0;
                this.burnNeighbor(world, blockPos.east(), 300 + k, random, i);
                this.burnNeighbor(world, blockPos.west(), 300 + k, random, i);
                this.burnNeighbor(world, blockPos.down(), 250 + k, random, i);
                this.burnNeighbor(world, blockPos.up(), 250 + k, random, i);
                this.burnNeighbor(world, blockPos.north(), 300 + k, random, i);
                this.burnNeighbor(world, blockPos.south(), 300 + k, random, i);
                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = -1; l <= 1; l++) {
                    for (int m = -1; m <= 1; m++) {
                        for (int n = -1; n <= 4; n++) {
                            if (l != 0 || n != 0 || m != 0) {
                                int o = 100;
                                if (n > 1) {
                                    o += (n - 1) * 100;
                                }

                                mutable.set(blockPos).move(l, n, m);
                                int p = this.getSpreadChance(world, mutable);
                                if (p > 0) {
                                    int q = (p + 40 + world.getDifficulty().getId() * 7) / (i + 30);
                                    if (bl2) {
                                        q /= 2;
                                    }

                                    if (q > 0 && random.nextInt(o) <= q && (!world.isRaining() || !this.shouldExtinguish(world, mutable))) {
                                        int r = Math.min(15, i + random.nextInt(5) / 4);
                                        world.setBlockState(mutable, this.getPlacementState(world, mutable).set(AGE, r), 3);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    protected boolean shouldExtinguish(World world, BlockPos blockPos) {
        return world.isRaining(blockPos)
            || world.isRaining(blockPos.west())
            || world.isRaining(blockPos.east())
            || world.isRaining(blockPos.north())
            || world.isRaining(blockPos.south());
    }

    private int getBurnChance(BlockState blockState) {
        return blockState.m_32529332(net.minecraft.state.property.Properties.WATERLOGGED)
                && blockState.get(net.minecraft.state.property.Properties.WATERLOGGED)
            ? 0
            : this.burnChance.getInt(blockState.getBlock());
    }

    private int getFlammability(BlockState blockState) {
        return blockState.m_32529332(net.minecraft.state.property.Properties.WATERLOGGED)
                && blockState.get(net.minecraft.state.property.Properties.WATERLOGGED)
            ? 0
            : this.flammability.getInt(blockState.getBlock());
    }

    private void burnNeighbor(World world, BlockPos blockPos, int i, Random random, int j) {
        int k = this.getBurnChance(world.getBlockState(blockPos));
        if (random.nextInt(i) < k) {
            BlockState blockState = world.getBlockState(blockPos);
            if (random.nextInt(j + 10) < 5 && !world.isRaining(blockPos)) {
                int l = Math.min(j + random.nextInt(5) / 4, 15);
                world.setBlockState(blockPos, this.getPlacementState(world, blockPos).set(AGE, l), 3);
            } else {
                world.removeBlock(blockPos, false);
            }

            Block block = blockState.getBlock();
            if (block instanceof TntBlock) {
                TntBlock.ignite(world, blockPos);
            }
        }
    }

    private boolean isFlammable(BlockView blockView, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (this.canBurn(blockView.getBlockState(blockPos.offset(direction)))) {
                return true;
            }
        }

        return false;
    }

    private int getSpreadChance(WorldView worldView, BlockPos blockPos) {
        if (!worldView.isAir(blockPos)) {
            return 0;
        }

        int i = 0;

        for (Direction direction : Direction.values()) {
            BlockState blockState = worldView.getBlockState(blockPos.offset(direction));
            i = Math.max(this.getFlammability(blockState), i);
        }

        return i;
    }

    public boolean canBurn(BlockState blockState) {
        return this.getFlammability(blockState) > 0;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            if (world.dimension.getType() != DimensionType.OVERWORLD && world.dimension.getType() != DimensionType.NETHER
                || !((PortalBlock)Blocks.NETHER_PORTAL).create(world, blockPos)) {
                if (!blockState.canSurvive(world, blockPos)) {
                    world.removeBlock(blockPos, false);
                } else {
                    world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world) + world.random.nextInt(10));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (random.nextInt(24) == 0) {
            world.playSound(
                blockPos.getX() + 0.5F,
                blockPos.getY() + 0.5F,
                blockPos.getZ() + 0.5F,
                SoundEvents.BLOCK_FIRE_AMBIENT,
                SoundCategory.BLOCKS,
                1.0F + random.nextFloat(),
                random.nextFloat() * 0.7F + 0.3F,
                false
            );
        }

        BlockPos blockPos2 = blockPos.down();
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (!this.canBurn(blockState2) && !Block.m_32626984(blockState2, world, blockPos2, Direction.UP)) {
            if (this.canBurn(world.getBlockState(blockPos.west()))) {
                for (int j = 0; j < 2; j++) {
                    double g = blockPos.getX() + random.nextDouble() * 0.1F;
                    double h = blockPos.getY() + random.nextDouble();
                    double k = blockPos.getZ() + random.nextDouble();
                    world.addParticle(ParticleTypes.LARGE_SMOKE, g, h, k, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(world.getBlockState(blockPos.east()))) {
                for (int l = 0; l < 2; l++) {
                    double m = blockPos.getX() + 1 - random.nextDouble() * 0.1F;
                    double n = blockPos.getY() + random.nextDouble();
                    double o = blockPos.getZ() + random.nextDouble();
                    world.addParticle(ParticleTypes.LARGE_SMOKE, m, n, o, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(world.getBlockState(blockPos.north()))) {
                for (int p = 0; p < 2; p++) {
                    double q = blockPos.getX() + random.nextDouble();
                    double r = blockPos.getY() + random.nextDouble();
                    double s = blockPos.getZ() + random.nextDouble() * 0.1F;
                    world.addParticle(ParticleTypes.LARGE_SMOKE, q, r, s, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(world.getBlockState(blockPos.south()))) {
                for (int t = 0; t < 2; t++) {
                    double u = blockPos.getX() + random.nextDouble();
                    double v = blockPos.getY() + random.nextDouble();
                    double w = blockPos.getZ() + 1 - random.nextDouble() * 0.1F;
                    world.addParticle(ParticleTypes.LARGE_SMOKE, u, v, w, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(world.getBlockState(blockPos.up()))) {
                for (int x = 0; x < 2; x++) {
                    double y = blockPos.getX() + random.nextDouble();
                    double z = blockPos.getY() + 1 - random.nextDouble() * 0.1F;
                    double ab = blockPos.getZ() + random.nextDouble();
                    world.addParticle(ParticleTypes.LARGE_SMOKE, y, z, ab, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for (int i = 0; i < 3; i++) {
                double d = blockPos.getX() + random.nextDouble();
                double e = blockPos.getY() + random.nextDouble() * 0.5 + 0.5;
                double f = blockPos.getZ() + random.nextDouble();
                world.addParticle(ParticleTypes.LARGE_SMOKE, d, e, f, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, NORTH, EAST, SOUTH, WEST, UP);
    }

    public void setFlammable(Block block, int i, int j) {
        this.flammability.put(block, i);
        this.burnChance.put(block, j);
    }

    public static void init() {
        FireBlock fireBlock = (FireBlock)Blocks.FIRE;
        fireBlock.setFlammable(Blocks.OAK_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.SPRUCE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.BIRCH_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.JUNGLE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.ACACIA_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.DARK_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_SPRUCE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_BIRCH_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_JUNGLE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_ACACIA_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_DARK_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_SPRUCE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_BIRCH_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_JUNGLE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_ACACIA_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_DARK_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.SPRUCE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.BIRCH_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.JUNGLE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.ACACIA_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.DARK_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.OAK_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.SPRUCE_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.BIRCH_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.JUNGLE_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.ACACIA_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.DARK_OAK_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.BOOKSHELF, 30, 20);
        fireBlock.setFlammable(Blocks.TNT, 15, 100);
        fireBlock.setFlammable(Blocks.GRASS, 60, 100);
        fireBlock.setFlammable(Blocks.FERN, 60, 100);
        fireBlock.setFlammable(Blocks.DEADBUSH, 60, 100);
        fireBlock.setFlammable(Blocks.SUNFLOWER, 60, 100);
        fireBlock.setFlammable(Blocks.LILAC, 60, 100);
        fireBlock.setFlammable(Blocks.ROSE_BUSH, 60, 100);
        fireBlock.setFlammable(Blocks.PEONY, 60, 100);
        fireBlock.setFlammable(Blocks.TALL_GRASS, 60, 100);
        fireBlock.setFlammable(Blocks.LARGE_FERN, 60, 100);
        fireBlock.setFlammable(Blocks.DANDELION, 60, 100);
        fireBlock.setFlammable(Blocks.POPPY, 60, 100);
        fireBlock.setFlammable(Blocks.BLUE_ORCHID, 60, 100);
        fireBlock.setFlammable(Blocks.ALLIUM, 60, 100);
        fireBlock.setFlammable(Blocks.AZURE_BLUET, 60, 100);
        fireBlock.setFlammable(Blocks.RED_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.ORANGE_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.WHITE_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.PINK_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.OXEYE_DAISY, 60, 100);
        fireBlock.setFlammable(Blocks.CORNFLOWER, 60, 100);
        fireBlock.setFlammable(Blocks.LILY_OF_THE_VALLEY, 60, 100);
        fireBlock.setFlammable(Blocks.WITHER_ROSE, 60, 100);
        fireBlock.setFlammable(Blocks.WHITE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.ORANGE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.MAGENTA_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.LIGHT_BLUE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.YELLOW_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.LIME_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.PINK_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.GRAY_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.LIGHT_GRAY_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.CYAN_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.PURPLE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.BLUE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.BROWN_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.GREEN_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.RED_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.BLACK_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.VINE, 15, 100);
        fireBlock.setFlammable(Blocks.COAL_BLOCK, 5, 5);
        fireBlock.setFlammable(Blocks.HAY, 60, 20);
        fireBlock.setFlammable(Blocks.WHITE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.ORANGE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.MAGENTA_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.LIGHT_BLUE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.YELLOW_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.LIME_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.PINK_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.GRAY_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.LIGHT_GRAY_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.CYAN_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.PURPLE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.BLUE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.BROWN_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.GREEN_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.RED_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.BLACK_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.DRIED_KELP_BLOCK, 30, 60);
        fireBlock.setFlammable(Blocks.BAMBOO, 60, 60);
        fireBlock.setFlammable(Blocks.SCAFFOLDING, 60, 60);
        fireBlock.setFlammable(Blocks.LECTERN, 30, 20);
        fireBlock.setFlammable(Blocks.COMPOSTER, 5, 20);
        fireBlock.setFlammable(Blocks.SWEET_BERRY_BUSH, 60, 100);
    }
}

