package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneWireBlock extends Block {
    public static final EnumProperty NORTH = EnumProperty.of("north", RedstoneWireBlock__ConnectionSide.class);
    public static final EnumProperty EAST = EnumProperty.of("east", RedstoneWireBlock__ConnectionSide.class);
    public static final EnumProperty SOUTH = EnumProperty.of("south", RedstoneWireBlock__ConnectionSide.class);
    public static final EnumProperty WEST = EnumProperty.of("west", RedstoneWireBlock__ConnectionSide.class);
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    private boolean shouldSignal = true;
    private final Set neighborsToUpdate = Sets.newHashSet();

    public RedstoneWireBlock() {
        super(Material.DECORATION);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(NORTH, RedstoneWireBlock__ConnectionSide.NONE)
                .set(EAST, RedstoneWireBlock__ConnectionSide.NONE)
                .set(SOUTH, RedstoneWireBlock__ConnectionSide.NONE)
                .set(WEST, RedstoneWireBlock__ConnectionSide.NONE)
                .set(POWER, 0)
        );
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        var1 = var1.set(WEST, this.getConnection(var2, var3, Direction.WEST));
        var1 = var1.set(EAST, this.getConnection(var2, var3, Direction.EAST));
        var1 = var1.set(NORTH, this.getConnection(var2, var3, Direction.NORTH));
        return var1.set(SOUTH, this.getConnection(var2, var3, Direction.SOUTH));
    }

    private RedstoneWireBlock__ConnectionSide getConnection(WorldView var1, BlockPos var2, Direction var3) {
        BlockPos var4 = var2.offset(var3);
        Block var5 = var1.getBlockState(var2.offset(var3)).getBlock();
        if (!shouldConnectTo(var1.getBlockState(var4), var3) && (var5.blocksAmbientLight() || !shouldConnectTo(var1.getBlockState(var4.down())))) {
            Block var6 = var1.getBlockState(var2.up()).getBlock();
            return !var6.blocksAmbientLight() && var5.blocksAmbientLight() && shouldConnectTo(var1.getBlockState(var4.up()))
                ? RedstoneWireBlock__ConnectionSide.UP
                : RedstoneWireBlock__ConnectionSide.NONE;
        } else {
            return RedstoneWireBlock__ConnectionSide.SIDE;
        }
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

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        BlockState var4 = var1.getBlockState(var2);
        return var4.getBlock() != this ? super.getColor(var1, var2, var3) : this.getColorForPower((Integer)var4.get(POWER));
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down()) || var1.getBlockState(var2.down()).getBlock() == Blocks.GLOWSTONE;
    }

    private BlockState updatePower(World var1, BlockPos var2, BlockState var3) {
        var3 = this.doUpdatePower(var1, var2, var2, var3);
        ArrayList var4 = Lists.newArrayList(this.neighborsToUpdate);
        this.neighborsToUpdate.clear();

        for (BlockPos var6 : var4) {
            var1.updateNeighbors(var6, this);
        }

        return var3;
    }

    private BlockState doUpdatePower(World var1, BlockPos var2, BlockPos var3, BlockState var4) {
        BlockState var5 = var4;
        int var6 = (Integer)var5.get(POWER);
        int var7 = 0;
        var7 = this.getHighestWirePower(var1, var3, var7);
        this.shouldSignal = false;
        int var8 = var1.getNeighborSignal(var2);
        this.shouldSignal = true;
        if (var8 > 0 && var8 > var7 - 1) {
            var7 = var8;
        }

        int var9 = 0;

        for (Direction var11 : Direction__Plane.HORIZONTAL) {
            BlockPos var12 = var2.offset(var11);
            boolean var13 = var12.getX() != var3.getX() || var12.getZ() != var3.getZ();
            if (var13) {
                var9 = this.getHighestWirePower(var1, var12, var9);
            }

            if (var1.getBlockState(var12).getBlock().isSolid() && !var1.getBlockState(var2.up()).getBlock().isSolid()) {
                if (var13 && var2.getY() >= var3.getY()) {
                    var9 = this.getHighestWirePower(var1, var12.up(), var9);
                }
            } else if (!var1.getBlockState(var12).getBlock().isSolid() && var13 && var2.getY() <= var3.getY()) {
                var9 = this.getHighestWirePower(var1, var12.down(), var9);
            }
        }

        if (var9 > var7) {
            var7 = var9 - 1;
        } else if (var7 > 0) {
            var7--;
        } else {
            var7 = 0;
        }

        if (var8 > var7 - 1) {
            var7 = var8;
        }

        if (var6 != var7) {
            var4 = var4.set(POWER, var7);
            if (var1.getBlockState(var2) == var5) {
                var1.setBlockState(var2, var4, 2);
            }

            this.neighborsToUpdate.add(var2);

            for (Direction var19 : Direction.values()) {
                this.neighborsToUpdate.add(var2.offset(var19));
            }
        }

        return var4;
    }

    private void updateNeighborsOfWire(World var1, BlockPos var2) {
        if (var1.getBlockState(var2).getBlock() == this) {
            var1.updateNeighbors(var2, this);

            for (Direction var6 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var6), this);
            }
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            this.updatePower(var1, var2, var3);

            for (Direction var5 : Direction__Plane.VERTICAL) {
                var1.updateNeighbors(var2.offset(var5), this);
            }

            for (Direction var9 : Direction__Plane.HORIZONTAL) {
                this.updateNeighborsOfWire(var1, var2.offset(var9));
            }

            for (Direction var10 : Direction__Plane.HORIZONTAL) {
                BlockPos var6 = var2.offset(var10);
                if (var1.getBlockState(var6).getBlock().isSolid()) {
                    this.updateNeighborsOfWire(var1, var6.up());
                } else {
                    this.updateNeighborsOfWire(var1, var6.down());
                }
            }
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        super.onRemoved(var1, var2, var3);
        if (!var1.isClient) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var7), this);
            }

            this.updatePower(var1, var2, var3);

            for (Direction var10 : Direction__Plane.HORIZONTAL) {
                this.updateNeighborsOfWire(var1, var2.offset(var10));
            }

            for (Direction var11 : Direction__Plane.HORIZONTAL) {
                BlockPos var12 = var2.offset(var11);
                if (var1.getBlockState(var12).getBlock().isSolid()) {
                    this.updateNeighborsOfWire(var1, var12.up());
                } else {
                    this.updateNeighborsOfWire(var1, var12.down());
                }
            }
        }
    }

    private int getHighestWirePower(World var1, BlockPos var2, int var3) {
        if (var1.getBlockState(var2).getBlock() != this) {
            return var3;
        }

        int var4 = (Integer)var1.getBlockState(var2).get(POWER);
        return var4 > var3 ? var4 : var3;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            if (this.canBePlaced(var1, var2)) {
                this.updatePower(var1, var2, var3);
            } else {
                this.dropItems(var1, var2, var3, 0);
                var1.removeBlock(var2);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.REDSTONE;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return !this.shouldSignal ? 0 : this.getSignal(var1, var2, var3, var4);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!this.shouldSignal) {
            return 0;
        }

        int var5 = (Integer)var3.get(POWER);
        if (var5 == 0) {
            return 0;
        }

        if (var4 == Direction.UP) {
            return var5;
        }

        EnumSet var6 = EnumSet.noneOf(Direction.class);

        for (Direction var8 : Direction__Plane.HORIZONTAL) {
            if (this.connectsTo(var1, var2, var8)) {
                var6.add(var8);
            }
        }

        if (var4.getAxis().isHorizontal() && var6.isEmpty()) {
            return var5;
        } else {
            return var6.contains(var4) && !var6.contains(var4.counterClockwiseY()) && !var6.contains(var4.clockwiseY()) ? var5 : 0;
        }
    }

    private boolean connectsTo(WorldView var1, BlockPos var2, Direction var3) {
        BlockPos var4 = var2.offset(var3);
        BlockState var5 = var1.getBlockState(var4);
        Block var6 = var5.getBlock();
        boolean var7 = var6.isSolid();
        boolean var8 = var1.getBlockState(var2.up()).getBlock().isSolid();
        if (!var8 && var7 && shouldConnectTo(var1, var4.up())) {
            return true;
        } else if (shouldConnectTo(var5, var3)) {
            return true;
        } else {
            return var6 == Blocks.POWERED_REPEATER && var5.get(DiodeBlock.FACING) == var3 ? true : !var7 && shouldConnectTo(var1, var4.down());
        }
    }

    protected static boolean shouldConnectTo(WorldView var0, BlockPos var1) {
        return shouldConnectTo(var0.getBlockState(var1));
    }

    protected static boolean shouldConnectTo(BlockState var0) {
        return shouldConnectTo(var0, null);
    }

    protected static boolean shouldConnectTo(BlockState var0, Direction var1) {
        Block var2 = var0.getBlock();
        if (var2 == Blocks.REDSTONE_WIRE) {
            return true;
        } else if (Blocks.REPEATER.isSameDiode(var2)) {
            Direction var3 = (Direction)var0.get(RepeaterBlock.FACING);
            return var3 == var1 || var3.getOpposite() == var1;
        } else {
            return var2.isSignalSource() && var1 != null;
        }
    }

    @Override
    public boolean isSignalSource() {
        return this.shouldSignal;
    }

    @Environment(EnvType.CLIENT)
    private int getColorForPower(int var1) {
        float var2 = var1 / 15.0F;
        float var3 = var2 * 0.6F + 0.4F;
        if (var1 == 0) {
            var3 = 0.3F;
        }

        float var4 = var2 * var2 * 0.7F - 0.5F;
        float var5 = var2 * var2 * 0.6F - 0.7F;
        if (var4 < 0.0F) {
            var4 = 0.0F;
        }

        if (var5 < 0.0F) {
            var5 = 0.0F;
        }

        int var6 = MathHelper.clamp((int)(var3 * 255.0F), 0, 255);
        int var7 = MathHelper.clamp((int)(var4 * 255.0F), 0, 255);
        int var8 = MathHelper.clamp((int)(var5 * 255.0F), 0, 255);
        return 0xFF000000 | var6 << 16 | var7 << 8 | var8;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        int var5 = (Integer)var3.get(POWER);
        if (var5 != 0) {
            double var6 = var2.getX() + 0.5 + (var4.nextFloat() - 0.5) * 0.2;
            double var8 = var2.getY() + 0.0625F;
            double var10 = var2.getZ() + 0.5 + (var4.nextFloat() - 0.5) * 0.2;
            float var12 = var5 / 15.0F;
            float var13 = var12 * 0.6F + 0.4F;
            float var14 = Math.max(0.0F, var12 * var12 * 0.7F - 0.5F);
            float var15 = Math.max(0.0F, var12 * var12 * 0.6F - 0.7F);
            var1.addParticle(ParticleType.REDSTONE, var6, var8, var10, var13, var14, var15);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.REDSTONE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(POWER, var1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, SOUTH, WEST, POWER);
    }
}

