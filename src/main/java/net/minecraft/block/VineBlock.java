package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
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
    public boolean canBeReplaced() {
        return true;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        float var3 = 0.0625F;
        int var4 = var1.getBlockMetadata(var2);
        float var5 = 1.0F;
        float var6 = 1.0F;
        float var7 = 1.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        boolean var11 = var4 > 0;
        if ((var4 & WEST_METADATA) != 0) {
            var8 = Math.max(var8, 0.0625F);
            var5 = 0.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var11 = true;
        }

        if ((var4 & EAST_METADATA) != 0) {
            var5 = Math.min(var5, 0.9375F);
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var11 = true;
        }

        if ((var4 & NORTH_METADATA) != 0) {
            var10 = Math.max(var10, 0.0625F);
            var7 = 0.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var11 = true;
        }

        if ((var4 & SOUTH_METADATA) != 0) {
            var7 = Math.min(var7, 0.9375F);
            var10 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var11 = true;
        }

        if (!var11 && this.canGrowOn(var1.getBlockState(var2.up()).getBlock())) {
            var6 = Math.min(var6, 0.9375F);
            var9 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
        }

        this.setShape(var5, var6, var7, var8, var9, var10);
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

        if (!var4.equals(var3)) {
            var1.setBlockState(var2, var3, 2);
        }

        return true;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient && !this.hasConnections(var1, var2, var3)) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        return var1.getBiome(var2).getFoliageColor(var2);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient && var1.random.nextInt(4) == 0) {
            byte var5 = 4;
            int var6 = 5;
            boolean var7 = false;

            label188:
            for (int var8 = -var5; var8 <= var5; var8++) {
                for (int var9 = -var5; var9 <= var5; var9++) {
                    for (int var10 = -1; var10 <= 1; var10++) {
                        if (var1.getBlockState(var2.add(var8, var10, var9)).getBlock() == this && --var6 <= 0) {
                            var7 = true;
                            break label188;
                        }
                    }
                }
            }

            Direction var18 = Direction.pick(var4);
            if (var18 == Direction.UP && var2.getY() < 255 && var1.isAir(var2.up())) {
                if (var7) {
                    return;
                }

                BlockState var21 = var3;

                for (Direction var27 : Direction__Plane.HORIZONTAL) {
                    BooleanProperty var30 = getPropertyForDirection(var27);
                    if (var4.nextBoolean() || !this.canGrowOn(var1.getBlockState(var2.offset(var27).up()).getBlock())) {
                        var21 = var21.set(var30, false);
                    }
                }

                if ((Boolean)var21.get(NORTH) || (Boolean)var21.get(EAST) || (Boolean)var21.get(SOUTH) || (Boolean)var21.get(WEST)) {
                    var1.setBlockState(var2.up(), var21, 2);
                }
            } else if (var18.getAxis().isHorizontal() && !(Boolean)var3.get(getPropertyForDirection(var18))) {
                if (var7) {
                    return;
                }

                BlockPos var20 = var2.offset(var18);
                Block var23 = var1.getBlockState(var20).getBlock();
                if (var23.material == Material.AIR) {
                    Direction var26 = var18.clockwiseY();
                    Direction var29 = var18.counterClockwiseY();
                    boolean var32 = (Boolean)var3.get(getPropertyForDirection(var26));
                    boolean var33 = (Boolean)var3.get(getPropertyForDirection(var29));
                    BlockPos var15 = var20.offset(var26);
                    BlockPos var16 = var20.offset(var29);
                    if (var32 && this.canGrowOn(var1.getBlockState(var15).getBlock())) {
                        var1.setBlockWithMetadata(var20, this, getMetadataForConnection(var26), 2);
                    } else if (var33 && this.canGrowOn(var1.getBlockState(var16).getBlock())) {
                        var1.setBlockWithMetadata(var20, this, getMetadataForConnection(var29), 2);
                    } else {
                        int var17 = getMetadataForConnection(var18.getOpposite());
                        if (var32 && var1.isAir(var15) && this.canGrowOn(var1.getBlockState(var2.offset(var26)).getBlock())) {
                            var1.setBlockWithMetadata(var15, this, var17, 2);
                        } else if (var33 && var1.isAir(var16) && this.canGrowOn(var1.getBlockState(var2.offset(var29)).getBlock())) {
                            var1.setBlockWithMetadata(var16, this, var17, 2);
                        } else if (this.canGrowOn(var1.getBlockState(var20.up()).getBlock())) {
                            var1.setBlockState(var20, this.defaultState(), 2);
                        }
                    }
                } else if (var23.material.isSolidBlocking() && var23.isCube()) {
                    var1.setBlockState(var2, var3.set(getPropertyForDirection(var18), true), 2);
                }
            } else if (var2.getY() > 1) {
                BlockPos var19 = var2.down();
                Block var22 = var1.getBlockState(var19).getBlock();
                if (var22.material == Material.AIR) {
                    BlockState var11 = var3;

                    for (Direction var13 : Direction__Plane.HORIZONTAL) {
                        if (var4.nextBoolean()) {
                            var11 = var11.set(getPropertyForDirection(var13), false);
                        }
                    }

                    if ((Boolean)var11.get(NORTH) || (Boolean)var11.get(EAST) || (Boolean)var11.get(SOUTH) || (Boolean)var11.get(WEST)) {
                        var1.setBlockState(var19, var11, 2);
                    }
                } else if (var22 == this) {
                    BlockState var25 = var1.getBlockState(var19);

                    for (Direction var31 : Direction__Plane.HORIZONTAL) {
                        BooleanProperty var14 = getPropertyForDirection(var31);
                        if (var4.nextBoolean() || !(Boolean)var3.get(var14)) {
                            var25 = var25.set(var14, false);
                        }
                    }

                    if ((Boolean)var25.get(NORTH) || (Boolean)var25.get(EAST) || (Boolean)var25.get(SOUTH) || (Boolean)var25.get(WEST)) {
                        var1.setBlockState(var19, var25, 2);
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
        return var3.getAxis().isHorizontal() ? this.defaultState().set(getPropertyForDirection(var3.getOpposite()), true) : this.defaultState();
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
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            this.dropItem(var1, var3, new ItemStack(Blocks.VINE, 1, 0));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState()
            .set(NORTH, (var1 & NORTH_METADATA) > 0)
            .set(EAST, (var1 & EAST_METADATA) > 0)
            .set(SOUTH, (var1 & SOUTH_METADATA) > 0)
            .set(WEST, (var1 & WEST_METADATA) > 0);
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

