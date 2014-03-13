package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.HashMap;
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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneWireBlock extends Block {
    private static final EnumProperty NORTH = EnumProperty.of("north", RedstoneWireBlock__ConnectionSide.class);
    private static final EnumProperty EAST = EnumProperty.of("east", RedstoneWireBlock__ConnectionSide.class);
    private static final EnumProperty SOUTH = EnumProperty.of("south", RedstoneWireBlock__ConnectionSide.class);
    private static final EnumProperty WEST = EnumProperty.of("west", RedstoneWireBlock__ConnectionSide.class);
    private static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    private final StateDefinition stateDefinition = new StateDefinition(NORTH, EAST, SOUTH, WEST, POWER);
    private boolean shouldSignal = true;
    private Set neighborsToUpdate = Sets.newHashSet();
    @Environment(EnvType.CLIENT)
    private Sprite crossSprite;
    @Environment(EnvType.CLIENT)
    private Sprite lineSprite;
    @Environment(EnvType.CLIENT)
    private Sprite crossOverlaySprite;
    @Environment(EnvType.CLIENT)
    private Sprite lineOverlaySprite;

    public RedstoneWireBlock() {
        super(Material.DECORATION);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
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
    public int getRenderType() {
        return 5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        return 8388608;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down()) || var1.getBlock(var2.down()) == Blocks.GLOWSTONE;
    }

    private void updatePower(World var1, BlockPos var2) {
        this.doUpdatePower(var1, var2, var2);
        ArrayList var3 = Lists.newArrayList(this.neighborsToUpdate);
        this.neighborsToUpdate.clear();

        for (int var4 = 0; var4 < var3.size(); var4++) {
            BlockPos var5 = (BlockPos)var3.get(var4);
            var1.updateNeighbors(var5, this);
        }
    }

    private void doUpdatePower(World var1, BlockPos var2, BlockPos var3) {
        int var4 = var1.getBlockMetadata(var2);
        int var5 = 0;
        var5 = this.getHighestWirePower(var1, var3, var5);
        this.shouldSignal = false;
        int var6 = var1.getNeighborSignal(var2);
        this.shouldSignal = true;
        if (var6 > 0 && var6 > var5 - 1) {
            var5 = var6;
        }

        int var7 = 0;

        for (Direction var11 : Direction__Plane.HORIZONTAL.get()) {
            BlockPos var12 = var2.offset(var11);
            boolean var13 = var12.getX() != var3.getX() || var12.getZ() != var3.getZ();
            if (var13) {
                var7 = this.getHighestWirePower(var1, var12, var7);
            }

            if (var1.getBlock(var12).isSolid() && !var1.getBlock(var2.up()).isSolid()) {
                if (var13 && var2.getY() >= var3.getY()) {
                    var7 = this.getHighestWirePower(var1, var12.up(), var7);
                }
            } else if (!var1.getBlock(var12).isSolid() && var13 && var2.getY() <= var3.getY()) {
                var7 = this.getHighestWirePower(var1, var12.down(), var7);
            }
        }

        if (var7 > var5) {
            var5 = var7 - 1;
        } else if (var5 > 0) {
            var5--;
        } else {
            var5 = 0;
        }

        if (var6 > var5 - 1) {
            var5 = var6;
        }

        if (var4 != var5) {
            var1.setBlockMetadata(var2, var5, 2);
            this.neighborsToUpdate.add(var2);

            for (Direction var19 : Direction.values()) {
                this.neighborsToUpdate.add(var2.offset(var19));
            }
        }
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
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        if (!var1.isClient) {
            this.updatePower(var1, var2);

            for (Direction var6 : Direction__Plane.VERTICAL.get()) {
                var1.updateNeighbors(var2.offset(var6), this);
            }

            for (Direction var14 : Direction__Plane.HORIZONTAL.get()) {
                this.updateNeighborsOfWire(var1, var2.offset(var14));
            }

            for (Direction var15 : Direction__Plane.HORIZONTAL.get()) {
                BlockPos var7 = var2.offset(var15);
                if (var1.getBlock(var7).isSolid()) {
                    this.updateNeighborsOfWire(var1, var7.up());
                } else {
                    this.updateNeighborsOfWire(var1, var7.down());
                }
            }
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        super.onRemoved(var1, var2, var3, var4);
        if (!var1.isClient) {
            for (Direction var8 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var8), this);
            }

            this.updatePower(var1, var2);

            for (Direction var16 : Direction__Plane.HORIZONTAL.get()) {
                this.updateNeighborsOfWire(var1, var2.offset(var16));
            }

            for (Direction var17 : Direction__Plane.HORIZONTAL.get()) {
                BlockPos var9 = var2.offset(var17);
                if (var1.getBlock(var9).isSolid()) {
                    this.updateNeighborsOfWire(var1, var9.up());
                } else {
                    this.updateNeighborsOfWire(var1, var9.down());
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
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient) {
            boolean var4 = this.canBePlaced(var1, var2);
            if (var4) {
                this.updatePower(var1, var2);
            } else {
                this.dropItems(var1, var2, 0, 0);
                var1.removeBlock(var2);
            }

            super.neighborChanged(var1, var2, var3);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.REDSTONE;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        return !this.shouldSignal ? 0 : this.getSignal(var1, var2, var3);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        if (!this.shouldSignal) {
            return 0;
        }

        int var4 = var1.getBlockMetadata(var2);
        if (var4 == Direction.DOWN.getId()) {
            return 0;
        }

        if (var3 == Direction.UP) {
            return var4;
        }

        BlockPos var5 = var2.west();
        BlockPos var6 = var2.east();
        BlockPos var7 = var2.north();
        BlockPos var8 = var2.south();
        boolean var9 = connectsTo(var1, var5, Direction.WEST) || !var1.getBlock(var5).isSolid() && shouldConnectTo(var1, var5.down());
        boolean var10 = connectsTo(var1, var6, Direction.EAST) || !var1.getBlock(var6).isSolid() && shouldConnectTo(var1, var6.down());
        boolean var11 = connectsTo(var1, var7, Direction.NORTH) || !var1.getBlock(var7).isSolid() && shouldConnectTo(var1, var7.down());
        boolean var12 = connectsTo(var1, var8, Direction.SOUTH) || !var1.getBlock(var8).isSolid() && shouldConnectTo(var1, var8.down());
        if (!var1.getBlock(var2.up()).isSolid()) {
            BlockPos var13 = var5.up();
            if (var1.getBlock(var5).isSolid() && shouldConnectTo(var1, var13)) {
                var9 = true;
            }

            if (var1.getBlock(var6).isSolid() && shouldConnectTo(var1, var6.up())) {
                var10 = true;
            }

            if (var1.getBlock(var7).isSolid() && shouldConnectTo(var1, var7.up())) {
                var11 = true;
            }

            if (var1.getBlock(var8).isSolid() && shouldConnectTo(var1, var8.up())) {
                var12 = true;
            }
        }

        if (!var11 && !var10 && !var9 && !var12 && var3.getAxis().isHorizontal()) {
            return var4;
        } else if (var3 == Direction.NORTH && var11 && !var9 && !var10) {
            return var4;
        } else if (var3 == Direction.SOUTH && var12 && !var9 && !var10) {
            return var4;
        } else if (var3 == Direction.WEST && var9 && !var11 && !var12) {
            return var4;
        } else {
            return var3 == Direction.EAST && var10 && !var11 && !var12 ? var4 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return this.shouldSignal;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (var4 > 0) {
            double var5 = var2.getX() + 0.5 + (var3.nextFloat() - 0.5) * 0.2;
            double var7 = var2.getY() + 0.0625F;
            double var9 = var2.getZ() + 0.5 + (var3.nextFloat() - 0.5) * 0.2;
            float var11 = var4 / 15.0F;
            float var12 = var11 * 0.6F + 0.4F;
            if (var4 == 0) {
                var12 = 0.0F;
            }

            float var13 = var11 * var11 * 0.7F - 0.5F;
            float var14 = var11 * var11 * 0.6F - 0.7F;
            if (var13 < 0.0F) {
                var13 = 0.0F;
            }

            if (var14 < 0.0F) {
                var14 = 0.0F;
            }

            var1.addParticle("reddust", var5, var7, var9, var12, var13, var14);
        }
    }

    @Environment(EnvType.CLIENT)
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
    public void registerSprites(SpriteRegistry var1) {
        this.crossSprite = var1.registerSprite(this.getSpriteName() + "_" + "cross");
        this.lineSprite = var1.registerSprite(this.getSpriteName() + "_" + "line");
        this.crossOverlaySprite = var1.registerSprite(this.getSpriteName() + "_" + "cross_overlay");
        this.lineOverlaySprite = var1.registerSprite(this.getSpriteName() + "_" + "line_overlay");
        this.sprite = this.crossSprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getSprite(String var0) {
        if (var0.equals("cross")) {
            return Blocks.REDSTONE_WIRE.crossSprite;
        } else if (var0.equals("line")) {
            return Blocks.REDSTONE_WIRE.lineSprite;
        } else if (var0.equals("cross_overlay")) {
            return Blocks.REDSTONE_WIRE.crossOverlaySprite;
        } else {
            return var0.equals("line_overlay") ? Blocks.REDSTONE_WIRE.lineOverlaySprite : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2) {
        HashMap var3 = Maps.newHashMap();
        BlockPos var4 = var2.west();
        BlockPos var5 = var2.east();
        BlockPos var6 = var2.north();
        BlockPos var7 = var2.south();
        Block var8 = var1.getBlock(var4);
        Block var9 = var1.getBlock(var5);
        Block var10 = var1.getBlock(var7);
        Block var11 = var1.getBlock(var6);
        Block var12 = var1.getBlock(var2.up());
        if (!shouldConnectTo(var1, var4, Direction.WEST) && (var8.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var4.down()))) {
            if (!var12.blocksAmbientLight() && var8.blocksAmbientLight() && shouldRenderConnectionTo(var1, var4.up())) {
                var3.put(WEST, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var3.put(WEST, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var3.put(WEST, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        if (!shouldConnectTo(var1, var5, Direction.EAST) && (var9.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var5.down()))) {
            if (!var12.blocksAmbientLight() && var9.blocksAmbientLight() && shouldRenderConnectionTo(var1, var5.up())) {
                var3.put(EAST, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var3.put(EAST, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var3.put(EAST, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        if (!shouldConnectTo(var1, var6, Direction.NORTH) && (var11.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var6.down()))) {
            if (!var12.blocksAmbientLight() && var11.blocksAmbientLight() && shouldRenderConnectionTo(var1, var6.up())) {
                var3.put(NORTH, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var3.put(NORTH, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var3.put(NORTH, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        if (!shouldConnectTo(var1, var7, Direction.SOUTH) && (var10.blocksAmbientLight() || !shouldRenderConnectionTo(var1, var7.down()))) {
            if (!var12.blocksAmbientLight() && var10.blocksAmbientLight() && shouldRenderConnectionTo(var1, var7.up())) {
                var3.put(SOUTH, RedstoneWireBlock__ConnectionSide.UP);
            } else {
                var3.put(SOUTH, RedstoneWireBlock__ConnectionSide.NONE);
            }
        } else {
            var3.put(SOUTH, RedstoneWireBlock__ConnectionSide.SIDE);
        }

        var3.put(POWER, var1.getBlockMetadata(var2));
        return this.stateDefinition.get(var3);
    }
}

