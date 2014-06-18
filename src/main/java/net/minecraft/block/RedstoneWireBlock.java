package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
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
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "none",
        "n",
        "un",
        "s",
        "ns",
        "uns",
        "us",
        "nus",
        "unus",
        "e",
        "ne",
        "une",
        "se",
        "nse",
        "unse",
        "use",
        "nuse",
        "unuse",
        "ue",
        "nue",
        "unue",
        "sue",
        "nsue",
        "unsue",
        "usue",
        "nusue",
        "unusue",
        "w",
        "nw",
        "unw",
        "sw",
        "nsw",
        "unsw",
        "usw",
        "nusw",
        "unusw",
        "ew",
        "new",
        "unew",
        "sew",
        "nsew",
        "unsew",
        "usew",
        "nusew",
        "unusew",
        "uew",
        "nuew",
        "unuew",
        "suew",
        "nsuew",
        "unsuew",
        "usuew",
        "nusuew",
        "unusuew",
        "uw",
        "nuw",
        "unuw",
        "suw",
        "nsuw",
        "unsuw",
        "usuw",
        "nusuw",
        "unusuw",
        "euw",
        "neuw",
        "uneuw",
        "seuw",
        "nseuw",
        "unseuw",
        "useuw",
        "nuseuw",
        "unuseuw",
        "ueuw",
        "nueuw",
        "unueuw",
        "sueuw",
        "nsueuw",
        "unsueuw",
        "usueuw",
        "nusueuw",
        "unusueuw"
    );
    private static final EnumProperty NORTH = EnumProperty.of("north", RedstoneWireBlock__ConnectionSide.class);
    private static final EnumProperty EAST = EnumProperty.of("east", RedstoneWireBlock__ConnectionSide.class);
    private static final EnumProperty SOUTH = EnumProperty.of("south", RedstoneWireBlock__ConnectionSide.class);
    private static final EnumProperty WEST = EnumProperty.of("west", RedstoneWireBlock__ConnectionSide.class);
    private static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    private boolean shouldSignal = true;
    private Set neighborsToUpdate = Sets.newHashSet();

    public RedstoneWireBlock() {
        super(Material.DECORATION);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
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
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        return this.getColorForPower(var1.getBlockMetadata(var2));
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down()) || var1.getBlock(var2.down()) == Blocks.GLOWSTONE;
    }

    private BlockState updatePower(World var1, BlockPos var2, BlockState var3) {
        var3 = this.doUpdatePower(var1, var2, var2, var3);
        ArrayList var4 = Lists.newArrayList(this.neighborsToUpdate);
        this.neighborsToUpdate.clear();

        for (int var5 = 0; var5 < var4.size(); var5++) {
            BlockPos var6 = (BlockPos)var4.get(var5);
            var1.updateNeighbors(var6, this);
        }

        return var3;
    }

    private BlockState doUpdatePower(World var1, BlockPos var2, BlockPos var3, BlockState var4) {
        int var5 = (Integer)var4.get(POWER);
        int var6 = 0;
        var6 = this.getHighestWirePower(var1, var3, var6);
        this.shouldSignal = false;
        int var7 = var1.getNeighborSignal(var2);
        this.shouldSignal = true;
        if (var7 > 0 && var7 > var6 - 1) {
            var6 = var7;
        }

        int var8 = 0;

        for (Direction var12 : Direction__Plane.HORIZONTAL.get()) {
            BlockPos var13 = var2.offset(var12);
            boolean var14 = var13.getX() != var3.getX() || var13.getZ() != var3.getZ();
            if (var14) {
                var8 = this.getHighestWirePower(var1, var13, var8);
            }

            if (var1.getBlock(var13).isSolid() && !var1.getBlock(var2.up()).isSolid()) {
                if (var14 && var2.getY() >= var3.getY()) {
                    var8 = this.getHighestWirePower(var1, var13.up(), var8);
                }
            } else if (!var1.getBlock(var13).isSolid() && var14 && var2.getY() <= var3.getY()) {
                var8 = this.getHighestWirePower(var1, var13.down(), var8);
            }
        }

        if (var8 > var6) {
            var6 = var8 - 1;
        } else if (var6 > 0) {
            var6--;
        } else {
            var6 = 0;
        }

        if (var7 > var6 - 1) {
            var6 = var7;
        }

        if (var5 != var6) {
            var4 = var4.set(POWER, var6);
            var1.setBlockState(var2, var4, 2);
            this.neighborsToUpdate.add(var2);

            for (Direction var20 : Direction.values()) {
                this.neighborsToUpdate.add(var2.offset(var20));
            }
        }

        return var4;
    }

    private void updateNeighborsOfWire(World var1, BlockPos var2) {
        if (var1.getBlock(var2) == this) {
            var1.updateNeighbors(var2, this);

            for (Direction var6 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var6), this);
            }
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            var3 = this.updatePower(var1, var2, var3);

            for (Direction var7 : Direction__Plane.VERTICAL.get()) {
                var1.updateNeighbors(var2.offset(var7), this);
            }

            for (Direction var16 : Direction__Plane.HORIZONTAL.get()) {
                this.updateNeighborsOfWire(var1, var2.offset(var16));
            }

            for (Direction var17 : Direction__Plane.HORIZONTAL.get()) {
                BlockPos var8 = var2.offset(var17);
                if (var1.getBlock(var8).isSolid()) {
                    this.updateNeighborsOfWire(var1, var8.up());
                } else {
                    this.updateNeighborsOfWire(var1, var8.down());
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

            for (Direction var15 : Direction__Plane.HORIZONTAL.get()) {
                this.updateNeighborsOfWire(var1, var2.offset(var15));
            }

            for (Direction var16 : Direction__Plane.HORIZONTAL.get()) {
                BlockPos var8 = var2.offset(var16);
                if (var1.getBlock(var8).isSolid()) {
                    this.updateNeighborsOfWire(var1, var8.up());
                } else {
                    this.updateNeighborsOfWire(var1, var8.down());
                }
            }
        }
    }

    private int getHighestWirePower(World var1, BlockPos var2, int var3) {
        if (var1.getBlock(var2) != this) {
            return var3;
        }

        int var4 = var1.getBlockMetadata(var2);
        return var4 > var3 ? var4 : var3;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            boolean var5 = this.canBePlaced(var1, var2);
            if (var5) {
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

        BlockPos var6 = var2.west();
        BlockPos var7 = var2.east();
        BlockPos var8 = var2.north();
        BlockPos var9 = var2.south();
        boolean var10 = connectsTo(var1, var6, Direction.WEST) || !var1.getBlock(var6).isSolid() && shouldConnectTo(var1, var6.down());
        boolean var11 = connectsTo(var1, var7, Direction.EAST) || !var1.getBlock(var7).isSolid() && shouldConnectTo(var1, var7.down());
        boolean var12 = connectsTo(var1, var8, Direction.NORTH) || !var1.getBlock(var8).isSolid() && shouldConnectTo(var1, var8.down());
        boolean var13 = connectsTo(var1, var9, Direction.SOUTH) || !var1.getBlock(var9).isSolid() && shouldConnectTo(var1, var9.down());
        if (!var1.getBlock(var2.up()).isSolid()) {
            BlockPos var14 = var6.up();
            if (var1.getBlock(var6).isSolid() && shouldConnectTo(var1, var14)) {
                var10 = true;
            }

            if (var1.getBlock(var7).isSolid() && shouldConnectTo(var1, var7.up())) {
                var11 = true;
            }

            if (var1.getBlock(var8).isSolid() && shouldConnectTo(var1, var8.up())) {
                var12 = true;
            }

            if (var1.getBlock(var9).isSolid() && shouldConnectTo(var1, var9.up())) {
                var13 = true;
            }
        }

        if (!var12 && !var11 && !var10 && !var13 && var4.getAxis().isHorizontal()) {
            return var5;
        } else if (var4 == Direction.NORTH && var12 && !var10 && !var11) {
            return var5;
        } else if (var4 == Direction.SOUTH && var13 && !var10 && !var11) {
            return var5;
        } else if (var4 == Direction.WEST && var10 && !var12 && !var13) {
            return var5;
        } else {
            return var4 == Direction.EAST && var11 && !var12 && !var13 ? var5 : 0;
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
        if (var5 > 0) {
            double var6 = var2.getX() + 0.5 + (var4.nextFloat() - 0.5) * 0.2;
            double var8 = var2.getY() + 0.0625F;
            double var10 = var2.getZ() + 0.5 + (var4.nextFloat() - 0.5) * 0.2;
            float var12 = var5 / 15.0F;
            float var13 = var12 * 0.6F + 0.4F;
            if (var5 == 0) {
                var13 = 0.0F;
            }

            float var14 = var12 * var12 * 0.7F - 0.5F;
            float var15 = var12 * var12 * 0.6F - 0.7F;
            if (var14 < 0.0F) {
                var14 = 0.0F;
            }

            if (var15 < 0.0F) {
                var15 = 0.0F;
            }

            var1.addParticle(ParticleType.REDSTONE, var6, var8, var10, var13, var14, var15);
        }
    }

    public static boolean shouldRenderConnectionTo(WorldView var0, BlockPos var1) {
        return shouldConnectTo(var0, var1, null);
    }

    public static boolean shouldConnectTo(WorldView var0, BlockPos var1, Direction var2) {
        Block var3 = var0.getBlock(var1);
        if (var3 == Blocks.REDSTONE_WIRE) {
            return true;
        }

        if (!Blocks.REPEATER.isSameDiode(var3)) {
            return var3.isSignalSource() && var2 != null;
        }

        int var4 = var0.getBlockMetadata(var1) & 3;
        Direction var5 = Direction.byIdHorizontal(var4);
        return var5 == var2 || var5.getOpposite() == var2;
    }

    public static boolean shouldConnectTo(WorldView var0, BlockPos var1) {
        return shouldConnectTo(var0, var1, null);
    }

    public static boolean connectsTo(WorldView var0, BlockPos var1, Direction var2) {
        if (shouldConnectTo(var0, var1, var2)) {
            return true;
        } else {
            return var0.getBlock(var1) == Blocks.POWERED_REPEATER ? Direction.byIdHorizontal(var0.getBlockMetadata(var1) & 3) == var2 : false;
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
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        BlockPos var4 = var2.west();
        BlockPos var5 = var2.east();
        BlockPos var6 = var2.north();
        BlockPos var7 = var2.south();
        Block var8 = var1.getBlock(var4);
        Block var9 = var1.getBlock(var5);
        Block var10 = var1.getBlock(var7);
        Block var11 = var1.getBlock(var6);
        Block var12 = var1.getBlock(var2.up());
        BlockState var13 = this.defaultState().set(POWER, var3);
        if (!shouldConnectTo(var1, var4, Direction.WEST) && (var8.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var4.down()))) {
            if (!var12.blocksAmbientLight() && var8.blocksAmbientLight() && shouldRenderConnectionTo(var1, var4.up())) {
                var13 = var13.set(WEST, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var13 = var13.set(WEST, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var13 = var13.set(WEST, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        if (!shouldConnectTo(var1, var5, Direction.EAST) && (var9.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var5.down()))) {
            if (!var12.blocksAmbientLight() && var9.blocksAmbientLight() && shouldRenderConnectionTo(var1, var5.up())) {
                var13 = var13.set(EAST, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var13 = var13.set(EAST, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var13 = var13.set(EAST, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        if (!shouldConnectTo(var1, var6, Direction.NORTH) && (var11.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var6.down()))) {
            if (!var12.blocksAmbientLight() && var11.blocksAmbientLight() && shouldRenderConnectionTo(var1, var6.up())) {
                var13 = var13.set(NORTH, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var13 = var13.set(NORTH, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var13 = var13.set(NORTH, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        if (!shouldConnectTo(var1, var7, Direction.SOUTH) && (var10.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var7.down()))) {
            if (!var12.blocksAmbientLight() && var10.blocksAmbientLight() && shouldRenderConnectionTo(var1, var7.up())) {
                var13 = var13.set(SOUTH, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var13 = var13.set(SOUTH, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var13 = var13.set(SOUTH, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        return var13;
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

