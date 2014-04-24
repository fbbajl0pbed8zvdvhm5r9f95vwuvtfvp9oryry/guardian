package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.world.color.FoliageColors;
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
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "s",
        "w",
        "ws",
        "n",
        "ns",
        "nw",
        "nws",
        "e",
        "es",
        "ew",
        "ews",
        "en",
        "ens",
        "enw",
        "enws",
        "u",
        "us",
        "uw",
        "uws",
        "un",
        "uns",
        "unw",
        "unws",
        "ue",
        "ues",
        "uew",
        "uews",
        "uen",
        "uens",
        "uenw",
        "uenws"
    );
    private static final BooleanProperty UP = BooleanProperty.of("up");
    private static final BooleanProperty NORTH = BooleanProperty.of("north");
    private static final BooleanProperty EAST = BooleanProperty.of("east");
    private static final BooleanProperty SOUTH = BooleanProperty.of("south");
    private static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final int SOUTH_METADATA = getMetadataForConnection(Direction.SOUTH);
    public static final int NORTH_METADATA = getMetadataForConnection(Direction.NORTH);
    public static final int EAST_METADATA = getMetadataForConnection(Direction.EAST);
    public static final int WEST_METADATA = getMetadataForConnection(Direction.WEST);

    public VineBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int getRenderType() {
        return 3;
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
    public List getModelVariants() {
        return MODEL_VARIANTS;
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

        if (!var11 && this.canGrowOn(var1.getBlock(var2.up()))) {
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
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        switch (var3) {
            case UP:
                return this.canGrowOn(var1.getBlock(var2.up()));
            case NORTH:
            case SOUTH:
            case EAST:
            case WEST:
                return this.canGrowOn(var1.getBlock(var2.offset(var3.getOpposite())));
            default:
                return false;
        }
    }

    private boolean canGrowOn(Block var1) {
        return var1.isCube() && var1.material.blocksMovement();
    }

    private boolean hasConnections(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3;
        if (var4 > 0) {
            for (Direction var8 : Direction__Plane.HORIZONTAL.get()) {
                int var9 = getMetadataForConnection(var8);
                if ((var3 & var9) != 0 && !this.canGrowOn(var1.getBlock(var2.offset(var8)))) {
                    BlockPos var10 = var2.up();
                    if (var1.getBlock(var10) != this || (var1.getBlockMetadata(var10) & var9) == 0) {
                        var4 &= ~var9;
                    }
                }
            }
        }

        if (var4 == 0 && !this.canGrowOn(var1.getBlock(var2.up()))) {
            return false;
        }

        if (var4 != var3) {
            var1.setBlockMetadata(var2, var4, 2);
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
    public int getColor(int var1) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        return var1.getBiome(var2).getFoliageColor(var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient && !this.hasConnections(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient && var1.random.nextInt(4) == 0) {
            byte var4 = 4;
            int var5 = 5;
            boolean var6 = false;

            label145:
            for (int var7 = -var4; var7 <= var4; var7++) {
                for (int var8 = -var4; var8 <= var4; var8++) {
                    for (int var9 = -1; var9 <= 1; var9++) {
                        if (var1.getBlock(var2.add(var7, var9, var8)) == this && --var5 <= 0) {
                            var6 = true;
                            break label145;
                        }
                    }
                }
            }

            int var18 = var1.getBlockMetadata(var2);
            Direction var19 = Direction.pick(var3);
            if (var19 == Direction.UP && var2.getY() < 255 && var1.isAir(var2.up())) {
                if (var6) {
                    return;
                }

                int var22 = var1.random.nextInt(16) & var18;
                if (var22 > 0) {
                    for (Direction var29 : Direction__Plane.HORIZONTAL.get()) {
                        if (!this.canGrowOn(var1.getBlock(var2.offset(var29).up()))) {
                            var22 &= ~getMetadataForConnection(var29);
                        }
                    }

                    if (var22 > 0) {
                        var1.setBlockWithMetadata(var2.up(), this, var22, 2);
                    }
                }
            } else if (var19.getAxis().isHorizontal() && (var18 & getMetadataForConnection(var19)) == 0) {
                if (var6) {
                    return;
                }

                BlockPos var21 = var2.offset(var19);
                Block var24 = var1.getBlock(var21);
                if (var24.material == Material.AIR) {
                    Direction var26 = var19.clockwiseY();
                    Direction var12 = var19.counterClockwiseY();
                    boolean var13 = (var18 & getMetadataForConnection(var26)) != 0;
                    boolean var14 = (var18 & getMetadataForConnection(var12)) != 0;
                    BlockPos var15 = var21.offset(var26);
                    BlockPos var16 = var21.offset(var12);
                    if (var13 && this.canGrowOn(var1.getBlock(var15))) {
                        var1.setBlockWithMetadata(var21, this, getMetadataForConnection(var26), 2);
                    } else if (var14 && this.canGrowOn(var1.getBlock(var16))) {
                        var1.setBlockWithMetadata(var21, this, getMetadataForConnection(var12), 2);
                    } else {
                        int var17 = getMetadataForConnection(var19.getOpposite());
                        if (var13 && var1.isAir(var15) && this.canGrowOn(var1.getBlock(var2.offset(var26)))) {
                            var1.setBlockWithMetadata(var15, this, var17, 2);
                        } else if (var14 && var1.isAir(var16) && this.canGrowOn(var1.getBlock(var2.offset(var12)))) {
                            var1.setBlockWithMetadata(var16, this, var17, 2);
                        } else if (this.canGrowOn(var1.getBlock(var21.up()))) {
                            var1.setBlockWithMetadata(var21, this, 0, 2);
                        }
                    }
                } else if (var24.material.isSolidBlocking() && var24.isCube()) {
                    var1.setBlockMetadata(var2, var18 | getMetadataForConnection(var19), 2);
                }
            } else if (var2.getY() > 1) {
                Block var20 = var1.getBlock(var2.down());
                if (var20.material == Material.AIR) {
                    int var10 = var1.random.nextInt(16) & var18;
                    if (var10 > 0) {
                        var1.setBlockWithMetadata(var2.down(), this, var10, 2);
                    }
                } else if (var20 == this) {
                    int var23 = var1.random.nextInt(16) & var18;
                    int var11 = var1.getBlockMetadata(var2.down());
                    if (var11 != (var11 | var23)) {
                        var1.setBlockMetadata(var2.down(), var11 | var23, 2);
                    }
                }
            }
        }
    }

    private static int getMetadataForConnection(Direction var0) {
        return 1 << var0.getIdHorizontal();
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        int var8 = 0;
        switch (var3) {
            case NORTH:
                var8 = SOUTH_METADATA;
                break;
            case SOUTH:
                var8 = NORTH_METADATA;
                break;
            case EAST:
                var8 = WEST_METADATA;
                break;
            case WEST:
                var8 = EAST_METADATA;
        }

        return var8 != 0 ? var8 : var7;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, int var4) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            this.dropItem(var1, var3, new ItemStack(Blocks.VINE, 1, 0));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, NORTH, EAST, SOUTH, WEST);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(UP, var1.getBlock(var2.up()).blocksAmbientLight());
        var4.put(NORTH, (var3 & NORTH_METADATA) > 0);
        var4.put(EAST, (var3 & EAST_METADATA) > 0);
        var4.put(SOUTH, (var3 & SOUTH_METADATA) > 0);
        var4.put(WEST, (var3 & WEST_METADATA) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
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
}

