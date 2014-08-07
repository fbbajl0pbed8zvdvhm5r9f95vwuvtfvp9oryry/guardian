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
    private final Map flammability = Maps.newIdentityHashMap();
    private final Map burnChance = Maps.newIdentityHashMap();

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        int var4 = var3.getX();
        int var5 = var3.getY();
        int var6 = var3.getZ();
        if (!World.hasSolidTop(var2, var3.down()) && !Blocks.FIRE.isFlammable(var2, var3.down())) {
            boolean var7 = (var4 + var5 + var6 & 1) == 1;
            boolean var8 = (var4 / 2 + var5 / 2 + var6 / 2 & 1) == 1;
            byte var9 = 0;
            if (this.isFlammable(var2, var3.up())) {
                var9 = (byte)(var7 ? 1 : 2);
            }

            return var1.set(NORTH, this.isFlammable(var2, var3.north()))
                .set(EAST, this.isFlammable(var2, var3.east()))
                .set(SOUTH, this.isFlammable(var2, var3.south()))
                .set(WEST, this.isFlammable(var2, var3.west()))
                .set(UPPER, Integer.valueOf(var9))
                .set(FLIP, var8)
                .set(ALT, var7);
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

    public void setFlammable(Block var1, int var2, int var3) {
        this.flammability.put(var1, var2);
        this.burnChance.put(var1, var3);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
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
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public int getTickRate(World var1) {
        return 30;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getGameRules().getBoolean("doFireTick")) {
            if (!this.canBePlaced(var1, var2)) {
                var1.removeBlock(var2);
            }

            Block var5 = var1.getBlockState(var2.down()).getBlock();
            boolean var6 = var5 == Blocks.NETHERRACK;
            if (var1.dimension instanceof TheEndDimension && var5 == Blocks.BEDROCK) {
                var6 = true;
            }

            if (!var6 && var1.isRaining() && this.shouldExtinguish(var1, var2)) {
                var1.removeBlock(var2);
            } else {
                int var7 = (Integer)var3.get(AGE);
                if (var7 < 15) {
                    var3 = var3.set(AGE, var7 + var4.nextInt(3) / 2);
                    var1.setBlockState(var2, var3, 4);
                }

                var1.scheduleTick(var2, this, this.getTickRate(var1) + var4.nextInt(10));
                if (!var6) {
                    if (!this.hasFlammableNeighbor(var1, var2)) {
                        if (!World.hasSolidTop(var1, var2.down()) || var7 > 3) {
                            var1.removeBlock(var2);
                        }

                        return;
                    }

                    if (!this.isFlammable(var1, var2.down()) && var7 == 15 && var4.nextInt(4) == 0) {
                        var1.removeBlock(var2);
                        return;
                    }
                }

                boolean var8 = var1.isHumid(var2);
                byte var9 = 0;
                if (var8) {
                    var9 = -50;
                }

                this.burnNeighbor(var1, var2.east(), 300 + var9, var4, var7);
                this.burnNeighbor(var1, var2.west(), 300 + var9, var4, var7);
                this.burnNeighbor(var1, var2.down(), 250 + var9, var4, var7);
                this.burnNeighbor(var1, var2.up(), 250 + var9, var4, var7);
                this.burnNeighbor(var1, var2.north(), 300 + var9, var4, var7);
                this.burnNeighbor(var1, var2.south(), 300 + var9, var4, var7);

                for (int var10 = -1; var10 <= 1; var10++) {
                    for (int var11 = -1; var11 <= 1; var11++) {
                        for (int var12 = -1; var12 <= 4; var12++) {
                            if (var10 != 0 || var12 != 0 || var11 != 0) {
                                int var13 = 100;
                                if (var12 > 1) {
                                    var13 += (var12 - 1) * 100;
                                }

                                BlockPos var14 = var2.add(var10, var12, var11);
                                int var15 = this.getSpreadChance(var1, var14);
                                if (var15 > 0) {
                                    int var16 = (var15 + 40 + var1.getDifficulty().getId() * 7) / (var7 + 30);
                                    if (var8) {
                                        var16 /= 2;
                                    }

                                    if (var16 > 0 && var4.nextInt(var13) <= var16 && (!var1.isRaining() || !this.shouldExtinguish(var1, var14))) {
                                        int var17 = var7 + var4.nextInt(5) / 4;
                                        if (var17 > 15) {
                                            var17 = 15;
                                        }

                                        var1.setBlockState(var14, var3.set(AGE, var17), 3);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    protected boolean shouldExtinguish(World var1, BlockPos var2) {
        return var1.isRaining(var2)
            || var1.isRaining(var2.west())
            || var1.isRaining(var2.east())
            || var1.isRaining(var2.north())
            || var1.isRaining(var2.south());
    }

    @Override
    public boolean acceptsImmediateTicks() {
        return false;
    }

    private int getBurnChance(Block var1) {
        Integer var2 = (Integer)this.burnChance.get(var1);
        return var2 == null ? 0 : var2;
    }

    private int getFlammability(Block var1) {
        Integer var2 = (Integer)this.flammability.get(var1);
        return var2 == null ? 0 : var2;
    }

    private void burnNeighbor(World var1, BlockPos var2, int var3, Random var4, int var5) {
        int var6 = this.getBurnChance(var1.getBlockState(var2).getBlock());
        if (var4.nextInt(var3) < var6) {
            BlockState var7 = var1.getBlockState(var2);
            if (var4.nextInt(var5 + 10) < 5 && !var1.isRaining(var2)) {
                int var8 = var5 + var4.nextInt(5) / 4;
                if (var8 > 15) {
                    var8 = 15;
                }

                var1.setBlockState(var2, this.defaultState().set(AGE, var8), 3);
            } else {
                var1.removeBlock(var2);
            }

            if (var7.getBlock() == Blocks.TNT) {
                Blocks.TNT.onBroken(var1, var2, var7.set(TntBlock.EXPLODE, true));
            }
        }
    }

    private boolean hasFlammableNeighbor(World var1, BlockPos var2) {
        for (Direction var6 : Direction.values()) {
            if (this.isFlammable(var1, var2.offset(var6))) {
                return true;
            }
        }

        return false;
    }

    private int getSpreadChance(World var1, BlockPos var2) {
        if (!var1.isAir(var2)) {
            return 0;
        }

        int var3 = 0;

        for (Direction var7 : Direction.values()) {
            var3 = Math.max(this.getFlammability(var1.getBlockState(var2.offset(var7)).getBlock()), var3);
        }

        return var3;
    }

    @Override
    public boolean canRayTrace() {
        return false;
    }

    public boolean isFlammable(WorldView var1, BlockPos var2) {
        return this.getFlammability(var1.getBlockState(var2).getBlock()) > 0;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down()) || this.hasFlammableNeighbor(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!World.hasSolidTop(var1, var2.down()) && !this.hasFlammableNeighbor(var1, var2)) {
            var1.removeBlock(var2);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        if (var1.dimension.getId() > 0 || !Blocks.NETHER_PORTAL.create(var1, var2)) {
            if (!World.hasSolidTop(var1, var2.down()) && !this.hasFlammableNeighbor(var1, var2)) {
                var1.removeBlock(var2);
            } else {
                var1.scheduleTick(var2, this, this.getTickRate(var1) + var1.random.nextInt(10));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var4.nextInt(24) == 0) {
            var1.playSound(
                var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, "fire.fire", 1.0F + var4.nextFloat(), var4.nextFloat() * 0.7F + 0.3F, false
            );
        }

        if (!World.hasSolidTop(var1, var2.down()) && !Blocks.FIRE.isFlammable(var1, var2.down())) {
            if (Blocks.FIRE.isFlammable(var1, var2.west())) {
                for (int var12 = 0; var12 < 2; var12++) {
                    double var17 = var2.getX() + var4.nextDouble() * 0.1F;
                    double var22 = var2.getY() + var4.nextDouble();
                    double var27 = var2.getZ() + var4.nextDouble();
                    var1.addParticle(ParticleType.SMOKE_LARGE, var17, var22, var27, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.east())) {
                for (int var13 = 0; var13 < 2; var13++) {
                    double var18 = var2.getX() + 1 - var4.nextDouble() * 0.1F;
                    double var23 = var2.getY() + var4.nextDouble();
                    double var28 = var2.getZ() + var4.nextDouble();
                    var1.addParticle(ParticleType.SMOKE_LARGE, var18, var23, var28, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.north())) {
                for (int var14 = 0; var14 < 2; var14++) {
                    double var19 = var2.getX() + var4.nextDouble();
                    double var24 = var2.getY() + var4.nextDouble();
                    double var29 = var2.getZ() + var4.nextDouble() * 0.1F;
                    var1.addParticle(ParticleType.SMOKE_LARGE, var19, var24, var29, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.south())) {
                for (int var15 = 0; var15 < 2; var15++) {
                    double var20 = var2.getX() + var4.nextDouble();
                    double var25 = var2.getY() + var4.nextDouble();
                    double var30 = var2.getZ() + 1 - var4.nextDouble() * 0.1F;
                    var1.addParticle(ParticleType.SMOKE_LARGE, var20, var25, var30, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.up())) {
                for (int var16 = 0; var16 < 2; var16++) {
                    double var21 = var2.getX() + var4.nextDouble();
                    double var26 = var2.getY() + 1 - var4.nextDouble() * 0.1F;
                    double var31 = var2.getZ() + var4.nextDouble();
                    var1.addParticle(ParticleType.SMOKE_LARGE, var21, var26, var31, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for (int var5 = 0; var5 < 3; var5++) {
                double var6 = var2.getX() + var4.nextDouble();
                double var8 = var2.getY() + var4.nextDouble() * 0.5 + 0.5;
                double var10 = var2.getZ() + var4.nextDouble();
                var1.addParticle(ParticleType.SMOKE_LARGE, var6, var8, var10, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return MapColor.LAVA;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(AGE, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE, NORTH, EAST, SOUTH, WEST, UPPER, FLIP, ALT);
    }
}

