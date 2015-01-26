package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.dimension.TheEndDimension;

public class FireBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);
    public static final BooleanProperty FLIP = BooleanProperty.of("flip");
    public static final BooleanProperty ALT = BooleanProperty.of("alt");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final IntegerProperty UPPER = IntegerProperty.of("upper", 0, 2);
    private final Map<Block, Integer> flammability = Maps.newIdentityHashMap();
    private final Map<Block, Integer> burnChance = Maps.newIdentityHashMap();

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (!World.hasSolidTop(worldView, blockPos.down()) && !Blocks.FIRE.isFlammable(worldView, blockPos.down())) {
            boolean bl = (i + j + k & 1) == 1;
            boolean bl2 = (i / 2 + j / 2 + k / 2 & 1) == 1;
            int l = 0;
            if (this.isFlammable(worldView, blockPos.up())) {
                l = bl ? 1 : 2;
            }

            return blockState.set(NORTH, this.isFlammable(worldView, blockPos.north()))
                .set(EAST, this.isFlammable(worldView, blockPos.east()))
                .set(SOUTH, this.isFlammable(worldView, blockPos.south()))
                .set(WEST, this.isFlammable(worldView, blockPos.west()))
                .set(UPPER, l)
                .set(FLIP, bl2)
                .set(ALT, bl);
        } else {
            return this.defaultState();
        }
    }

    protected FireBlock() {
        super(Material.FIRE);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(AGE, 0)
                .set(FLIP, false)
                .set(ALT, false)
                .set(NORTH, false)
                .set(EAST, false)
                .set(SOUTH, false)
                .set(WEST, false)
                .set(UPPER, 0)
        );
        this.setTicksRandomly(true);
    }

    public static void init() {
        Blocks.FIRE.setFlammable(Blocks.PLANKS, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.DOUBLE_WOODEN_SLAB, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.WOODEN_SLAB, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.FENCE_GATE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.SPRUCE_FENCE_GATE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.BIRCH_FENCE_GATE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.JUNGLE_FENCE_GATE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.DARK_OAK_FENCE_GATE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.ACACIA_FENCE_GATE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.FENCE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.SPRUCE_FENCE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.BIRCH_FENCE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.JUNGLE_FENCE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.DARK_OAK_FENCE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.ACACIA_FENCE, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.OAK_STAIRS, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.BIRCH_STAIRS, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.SPRUCE_STAIRS, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.JUNGLE_STAIRS, 5, 20);
        Blocks.FIRE.setFlammable(Blocks.LOG, 5, 5);
        Blocks.FIRE.setFlammable(Blocks.LOG2, 5, 5);
        Blocks.FIRE.setFlammable(Blocks.LEAVES, 30, 60);
        Blocks.FIRE.setFlammable(Blocks.LEAVES2, 30, 60);
        Blocks.FIRE.setFlammable(Blocks.BOOKSHELF, 30, 20);
        Blocks.FIRE.setFlammable(Blocks.TNT, 15, 100);
        Blocks.FIRE.setFlammable(Blocks.TALLGRASS, 60, 100);
        Blocks.FIRE.setFlammable(Blocks.DOUBLE_PLANT, 60, 100);
        Blocks.FIRE.setFlammable(Blocks.YELLOW_FLOWER, 60, 100);
        Blocks.FIRE.setFlammable(Blocks.RED_FLOWER, 60, 100);
        Blocks.FIRE.setFlammable(Blocks.DEADBUSH, 60, 100);
        Blocks.FIRE.setFlammable(Blocks.WOOL, 30, 60);
        Blocks.FIRE.setFlammable(Blocks.VINE, 15, 100);
        Blocks.FIRE.setFlammable(Blocks.COAL_BLOCK, 5, 5);
        Blocks.FIRE.setFlammable(Blocks.HAY, 60, 20);
        Blocks.FIRE.setFlammable(Blocks.CARPET, 60, 20);
    }

    public void setFlammable(Block block, int i, int j) {
        this.flammability.put(block, i);
        this.burnChance.put(block, j);
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public int getTickRate(World world) {
        return 30;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (world.getGameRules().getBoolean("doFireTick")) {
            if (!this.canBePlaced(world, blockPos)) {
                world.removeBlock(blockPos);
            }

            Block block = world.getBlockState(blockPos.down()).getBlock();
            boolean bl = block == Blocks.NETHERRACK;
            if (world.dimension instanceof TheEndDimension && block == Blocks.BEDROCK) {
                bl = true;
            }

            if (!bl && world.isRaining() && this.shouldExtinguish(world, blockPos)) {
                world.removeBlock(blockPos);
            } else {
                int i = blockState.get(AGE);
                if (i < 15) {
                    blockState = blockState.set(AGE, i + random.nextInt(3) / 2);
                    world.setBlockState(blockPos, blockState, 4);
                }

                world.scheduleTick(blockPos, this, this.getTickRate(world) + random.nextInt(10));
                if (!bl) {
                    if (!this.hasFlammableNeighbor(world, blockPos)) {
                        if (!World.hasSolidTop(world, blockPos.down()) || i > 3) {
                            world.removeBlock(blockPos);
                        }

                        return;
                    }

                    if (!this.isFlammable(world, blockPos.down()) && i == 15 && random.nextInt(4) == 0) {
                        world.removeBlock(blockPos);
                        return;
                    }
                }

                boolean bl2 = world.isHumid(blockPos);
                int j = 0;
                if (bl2) {
                    j = -50;
                }

                this.burnNeighbor(world, blockPos.east(), 300 + j, random, i);
                this.burnNeighbor(world, blockPos.west(), 300 + j, random, i);
                this.burnNeighbor(world, blockPos.down(), 250 + j, random, i);
                this.burnNeighbor(world, blockPos.up(), 250 + j, random, i);
                this.burnNeighbor(world, blockPos.north(), 300 + j, random, i);
                this.burnNeighbor(world, blockPos.south(), 300 + j, random, i);

                for (int k = -1; k <= 1; k++) {
                    for (int l = -1; l <= 1; l++) {
                        for (int m = -1; m <= 4; m++) {
                            if (k != 0 || m != 0 || l != 0) {
                                int n = 100;
                                if (m > 1) {
                                    n += (m - 1) * 100;
                                }

                                BlockPos blockPos2 = blockPos.add(k, m, l);
                                int o = this.getSpreadChance(world, blockPos2);
                                if (o > 0) {
                                    int p = (o + 40 + world.getDifficulty().getId() * 7) / (i + 30);
                                    if (bl2) {
                                        p /= 2;
                                    }

                                    if (p > 0 && random.nextInt(n) <= p && (!world.isRaining() || !this.shouldExtinguish(world, blockPos2))) {
                                        int q = i + random.nextInt(5) / 4;
                                        if (q > 15) {
                                            q = 15;
                                        }

                                        world.setBlockState(blockPos2, blockState.set(AGE, q), 3);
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

    @Override
    public boolean acceptsImmediateTicks() {
        return false;
    }

    private int getBurnChance(Block block) {
        Integer integer = this.burnChance.get(block);
        return integer == null ? 0 : integer;
    }

    private int getFlammability(Block block) {
        Integer integer = this.flammability.get(block);
        return integer == null ? 0 : integer;
    }

    private void burnNeighbor(World world, BlockPos blockPos, int i, Random random, int j) {
        int k = this.getBurnChance(world.getBlockState(blockPos).getBlock());
        if (random.nextInt(i) < k) {
            BlockState blockState = world.getBlockState(blockPos);
            if (random.nextInt(j + 10) < 5 && !world.isRaining(blockPos)) {
                int l = j + random.nextInt(5) / 4;
                if (l > 15) {
                    l = 15;
                }

                world.setBlockState(blockPos, this.defaultState().set(AGE, l), 3);
            } else {
                world.removeBlock(blockPos);
            }

            if (blockState.getBlock() == Blocks.TNT) {
                Blocks.TNT.onBroken(world, blockPos, blockState.set(TntBlock.EXPLODE, true));
            }
        }
    }

    private boolean hasFlammableNeighbor(World world, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (this.isFlammable(world, blockPos.offset(direction))) {
                return true;
            }
        }

        return false;
    }

    private int getSpreadChance(World world, BlockPos blockPos) {
        if (!world.isAir(blockPos)) {
            return 0;
        }

        int i = 0;

        for (Direction direction : Direction.values()) {
            i = Math.max(this.getFlammability(world.getBlockState(blockPos.offset(direction)).getBlock()), i);
        }

        return i;
    }

    @Override
    public boolean canRayTrace() {
        return false;
    }

    public boolean isFlammable(WorldView worldView, BlockPos blockPos) {
        return this.getFlammability(worldView.getBlockState(blockPos).getBlock()) > 0;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return World.hasSolidTop(world, blockPos.down()) || this.hasFlammableNeighbor(world, blockPos);
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!World.hasSolidTop(world, blockPos.down()) && !this.hasFlammableNeighbor(world, blockPos)) {
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (world.dimension.getId() > 0 || !Blocks.NETHER_PORTAL.create(world, blockPos)) {
            if (!World.hasSolidTop(world, blockPos.down()) && !this.hasFlammableNeighbor(world, blockPos)) {
                world.removeBlock(blockPos);
            } else {
                world.scheduleTick(blockPos, this, this.getTickRate(world) + world.random.nextInt(10));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (random.nextInt(24) == 0) {
            world.playSound(
                blockPos.getX() + 0.5F,
                blockPos.getY() + 0.5F,
                blockPos.getZ() + 0.5F,
                "fire.fire",
                1.0F + random.nextFloat(),
                random.nextFloat() * 0.7F + 0.3F,
                false
            );
        }

        if (!World.hasSolidTop(world, blockPos.down()) && !Blocks.FIRE.isFlammable(world, blockPos.down())) {
            if (Blocks.FIRE.isFlammable(world, blockPos.west())) {
                for (int j = 0; j < 2; j++) {
                    double g = blockPos.getX() + random.nextDouble() * 0.1F;
                    double h = blockPos.getY() + random.nextDouble();
                    double k = blockPos.getZ() + random.nextDouble();
                    world.addParticle(ParticleType.SMOKE_LARGE, g, h, k, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(world, blockPos.east())) {
                for (int l = 0; l < 2; l++) {
                    double m = blockPos.getX() + 1 - random.nextDouble() * 0.1F;
                    double n = blockPos.getY() + random.nextDouble();
                    double o = blockPos.getZ() + random.nextDouble();
                    world.addParticle(ParticleType.SMOKE_LARGE, m, n, o, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(world, blockPos.north())) {
                for (int p = 0; p < 2; p++) {
                    double q = blockPos.getX() + random.nextDouble();
                    double r = blockPos.getY() + random.nextDouble();
                    double s = blockPos.getZ() + random.nextDouble() * 0.1F;
                    world.addParticle(ParticleType.SMOKE_LARGE, q, r, s, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(world, blockPos.south())) {
                for (int t = 0; t < 2; t++) {
                    double u = blockPos.getX() + random.nextDouble();
                    double v = blockPos.getY() + random.nextDouble();
                    double w = blockPos.getZ() + 1 - random.nextDouble() * 0.1F;
                    world.addParticle(ParticleType.SMOKE_LARGE, u, v, w, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(world, blockPos.up())) {
                for (int x = 0; x < 2; x++) {
                    double y = blockPos.getX() + random.nextDouble();
                    double z = blockPos.getY() + 1 - random.nextDouble() * 0.1F;
                    double ab = blockPos.getZ() + random.nextDouble();
                    world.addParticle(ParticleType.SMOKE_LARGE, y, z, ab, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for (int i = 0; i < 3; i++) {
                double d = blockPos.getX() + random.nextDouble();
                double e = blockPos.getY() + random.nextDouble() * 0.5 + 0.5;
                double f = blockPos.getZ() + random.nextDouble();
                world.addParticle(ParticleType.SMOKE_LARGE, d, e, f, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return MapColor.LAVA;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AGE, i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE, NORTH, EAST, SOUTH, WEST, UPPER, FLIP, ALT);
    }
}

