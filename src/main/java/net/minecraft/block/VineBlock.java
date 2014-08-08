package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class VineBlock extends Block {
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final BooleanProperty[] PROPERTIES = new BooleanProperty[]{UP, NORTH, SOUTH, WEST, EAST};
    public static final int SOUTH_METADATA = getMetadataForConnection(Direction.SOUTH);
    public static final int NORTH_METADATA = getMetadataForConnection(Direction.NORTH);
    public static final int EAST_METADATA = getMetadataForConnection(Direction.EAST);
    public static final int WEST_METADATA = getMetadataForConnection(Direction.WEST);

    public VineBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(this.stateDefinition.any().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        return var1.set(UP, var2.getBlockState(var3.up()).getBlock().blocksAmbientLight());
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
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
    public boolean canBeReplaced(World var1, BlockPos var2) {
        return true;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        float var3 = 0.0625F;
        float var4 = 1.0F;
        float var5 = 1.0F;
        float var6 = 1.0F;
        float var7 = 0.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        boolean var10 = false;
        if ((Boolean)var1.getBlockState(var2).get(WEST)) {
            var7 = Math.max(var7, 0.0625F);
            var4 = 0.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var10 = true;
        }

        if ((Boolean)var1.getBlockState(var2).get(EAST)) {
            var4 = Math.min(var4, 0.9375F);
            var7 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var10 = true;
        }

        if ((Boolean)var1.getBlockState(var2).get(NORTH)) {
            var9 = Math.max(var9, 0.0625F);
            var6 = 0.0F;
            var4 = 0.0F;
            var7 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var10 = true;
        }

        if ((Boolean)var1.getBlockState(var2).get(SOUTH)) {
            var6 = Math.min(var6, 0.9375F);
            var9 = 1.0F;
            var4 = 0.0F;
            var7 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var10 = true;
        }

        if (!var10 && this.canGrowOn(var1.getBlockState(var2.up()).getBlock())) {
            var5 = Math.min(var5, 0.9375F);
            var8 = 1.0F;
            var4 = 0.0F;
            var7 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
        }

        this.setShape(var4, var5, var6, var7, var8, var9);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        switch (var3) {
            case UP:
                return this.canGrowOn(var1.getBlockState(var2.up()).getBlock());
            case NORTH:
            case SOUTH:
            case EAST:
            case WEST:
                return this.canGrowOn(var1.getBlockState(var2.offset(var3.getOpposite())).getBlock());
            default:
                return false;
        }
    }

    private boolean canGrowOn(Block var1) {
        return var1.isCube() && var1.material.blocksMovement();
    }

    private boolean hasConnections(World var1, BlockPos var2, BlockState var3) {
        BlockState var4 = var3;

        for (Direction var6 : Direction__Plane.HORIZONTAL) {
            BooleanProperty var7 = getPropertyForDirection(var6);
            if ((Boolean)var3.get(var7) && !this.canGrowOn(var1.getBlockState(var2.offset(var6)).getBlock())) {
                BlockState var8 = var1.getBlockState(var2.up());
                if (var8.getBlock() != this || !(Boolean)var8.get(var7)) {
                    var3 = var3.set(var7, false);
                }
            }
        }

        if (getConnectionCount(var3) == 0) {
            return false;
        }

        if (var4 != var3) {
            var1.setBlockState(var2, var3, 2);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        return var1.getBiome(var2).getFoliageColor(var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient && !this.hasConnections(var1, var2, var3)) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if (var1.random.nextInt(4) == 0) {
                byte var5 = 4;
                int var6 = 5;
                boolean var7 = false;

                label191:
                for (int var8 = -var5; var8 <= var5; var8++) {
                    for (int var9 = -var5; var9 <= var5; var9++) {
                        for (int var10 = -1; var10 <= 1; var10++) {
                            if (var1.getBlockState(var2.add(var8, var10, var9)).getBlock() == this && --var6 <= 0) {
                                var7 = true;
                                break label191;
                            }
                        }
                    }
                }

                Direction var17 = Direction.pick(var4);
                if (var17 == Direction.UP && var2.getY() < 255 && var1.isAir(var2.up())) {
                    if (!var7) {
                        BlockState var20 = var3;

                        for (Direction var25 : Direction__Plane.HORIZONTAL) {
                            if (var4.nextBoolean() || !this.canGrowOn(var1.getBlockState(var2.offset(var25).up()).getBlock())) {
                                var20 = var20.set(getPropertyForDirection(var25), false);
                            }
                        }

                        if ((Boolean)var20.get(NORTH) || (Boolean)var20.get(EAST) || (Boolean)var20.get(SOUTH) || (Boolean)var20.get(WEST)) {
                            var1.setBlockState(var2.up(), var20, 2);
                        }
                    }
                } else if (!var17.getAxis().isHorizontal() || (Boolean)var3.get(getPropertyForDirection(var17))) {
                    if (var2.getY() > 1) {
                        BlockPos var19 = var2.down();
                        BlockState var22 = var1.getBlockState(var19);
                        Block var24 = var22.getBlock();
                        if (var24.material == Material.AIR) {
                            BlockState var26 = var3;

                            for (Direction var30 : Direction__Plane.HORIZONTAL) {
                                if (var4.nextBoolean()) {
                                    var26 = var26.set(getPropertyForDirection(var30), false);
                                }
                            }

                            if ((Boolean)var26.get(NORTH) || (Boolean)var26.get(EAST) || (Boolean)var26.get(SOUTH) || (Boolean)var26.get(WEST)) {
                                var1.setBlockState(var19, var26, 2);
                            }
                        } else if (var24 == this) {
                            BlockState var27 = var22;

                            for (Direction var31 : Direction__Plane.HORIZONTAL) {
                                BooleanProperty var32 = getPropertyForDirection(var31);
                                if (var4.nextBoolean() || !(Boolean)var3.get(var32)) {
                                    var27 = var27.set(var32, false);
                                }
                            }

                            if ((Boolean)var27.get(NORTH) || (Boolean)var27.get(EAST) || (Boolean)var27.get(SOUTH) || (Boolean)var27.get(WEST)) {
                                var1.setBlockState(var19, var27, 2);
                            }
                        }
                    }
                } else if (!var7) {
                    BlockPos var18 = var2.offset(var17);
                    Block var21 = var1.getBlockState(var18).getBlock();
                    if (var21.material == Material.AIR) {
                        Direction var11 = var17.clockwiseY();
                        Direction var12 = var17.counterClockwiseY();
                        boolean var13 = (Boolean)var3.get(getPropertyForDirection(var11));
                        boolean var14 = (Boolean)var3.get(getPropertyForDirection(var12));
                        BlockPos var15 = var18.offset(var11);
                        BlockPos var16 = var18.offset(var12);
                        if (var13 && this.canGrowOn(var1.getBlockState(var15).getBlock())) {
                            var1.setBlockState(var18, this.defaultState().set(getPropertyForDirection(var11), true), 2);
                        } else if (var14 && this.canGrowOn(var1.getBlockState(var16).getBlock())) {
                            var1.setBlockState(var18, this.defaultState().set(getPropertyForDirection(var12), true), 2);
                        } else if (var13 && var1.isAir(var15) && this.canGrowOn(var1.getBlockState(var2.offset(var11)).getBlock())) {
                            var1.setBlockState(var15, this.defaultState().set(getPropertyForDirection(var17.getOpposite()), true), 2);
                        } else if (var14 && var1.isAir(var16) && this.canGrowOn(var1.getBlockState(var2.offset(var12)).getBlock())) {
                            var1.setBlockState(var16, this.defaultState().set(getPropertyForDirection(var17.getOpposite()), true), 2);
                        } else if (this.canGrowOn(var1.getBlockState(var18.up()).getBlock())) {
                            var1.setBlockState(var18, this.defaultState(), 2);
                        }
                    } else if (var21.material.isSolidBlocking() && var21.isCube()) {
                        var1.setBlockState(var2, var3.set(getPropertyForDirection(var17), true), 2);
                    }
                }
            }
        }
    }

    private static int getMetadataForConnection(Direction var0) {
        return 1 << var0.getIdHorizontal();
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = this.defaultState().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false);
        return var3.getAxis().isHorizontal() ? var9.set(getPropertyForDirection(var3.getOpposite()), true) : var9;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            dropItem(var1, var3, new ItemStack(Blocks.VINE, 1, 0));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState()
            .set(NORTH, (var1 & NORTH_METADATA) > 0)
            .set(EAST, (var1 & EAST_METADATA) > 0)
            .set(SOUTH, (var1 & SOUTH_METADATA) > 0)
            .set(WEST, (var1 & WEST_METADATA) > 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        if ((Boolean)var1.get(NORTH)) {
            var2 |= NORTH_METADATA;
        }

        if ((Boolean)var1.get(EAST)) {
            var2 |= EAST_METADATA;
        }

        if ((Boolean)var1.get(SOUTH)) {
            var2 |= SOUTH_METADATA;
        }

        if ((Boolean)var1.get(WEST)) {
            var2 |= WEST_METADATA;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, NORTH, EAST, SOUTH, WEST);
    }

    public static BooleanProperty getPropertyForDirection(Direction var0) {
        switch (var0) {
            case UP:
                return UP;
            case NORTH:
                return NORTH;
            case SOUTH:
                return SOUTH;
            case EAST:
                return EAST;
            case WEST:
                return WEST;
            default:
                throw new IllegalArgumentException(var0 + " is an invalid choice");
        }
    }

    public static int getConnectionCount(BlockState var0) {
        int var1 = 0;

        for (BooleanProperty var5 : PROPERTIES) {
            if ((Boolean)var0.get(var5)) {
                var1++;
            }
        }

        return var1;
    }
}

