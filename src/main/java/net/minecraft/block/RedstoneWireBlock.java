package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.block.enums.WireConnection;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RedstoneWireBlock extends Block {
    public static final EnumProperty NORTH = EnumProperty.of("north", WireConnection.class);
    public static final EnumProperty EAST = EnumProperty.of("east", WireConnection.class);
    public static final EnumProperty SOUTH = EnumProperty.of("south", WireConnection.class);
    public static final EnumProperty WEST = EnumProperty.of("west", WireConnection.class);
    public static final IntProperty POWER = IntProperty.of("power", 0, 15);
    private boolean wiresGivePower = true;
    private final Set affectedNeighbors = Sets.newHashSet();

    public RedstoneWireBlock() {
        super(Material.DECORATION);
        this.setDefaultState(
            this.stateManager
                .getDefaultState()
                .with(NORTH, WireConnection.NONE)
                .with(EAST, WireConnection.NONE)
                .with(SOUTH, WireConnection.NONE)
                .with(WEST, WireConnection.NONE)
                .with(POWER, 0)
        );
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        var1 = var1.with(WEST, this.method_8878(var2, var3, Direction.WEST));
        var1 = var1.with(EAST, this.method_8878(var2, var3, Direction.EAST));
        var1 = var1.with(NORTH, this.method_8878(var2, var3, Direction.NORTH));
        return var1.with(SOUTH, this.method_8878(var2, var3, Direction.SOUTH));
    }

    private WireConnection method_8878(BlockView var1, BlockPos var2, Direction var3) {
        BlockPos var4 = var2.offset(var3);
        Block var5 = var1.getBlockState(var2.offset(var3)).getBlock();
        if (!connectsTo(var1.getBlockState(var4), var3) && (var5.isNormalBlock() || !connectsTo(var1.getBlockState(var4.down())))) {
            Block var6 = var1.getBlockState(var2.up()).getBlock();
            return !var6.isNormalBlock() && var5.isNormalBlock() && connectsTo(var1.getBlockState(var4.up())) ? WireConnection.UP : WireConnection.NONE;
        } else {
            return WireConnection.SIDE;
        }
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        BlockState var4 = var1.getBlockState(var2);
        return var4.getBlock() != this ? super.getBlockColor(var1, var2, var3) : this.getColorIntensity((Integer)var4.get(POWER));
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return World.isOpaque(var1, var2.down()) || var1.getBlockState(var2.down()).getBlock() == Blocks.GLOWSTONE;
    }

    private BlockState update(World var1, BlockPos var2, BlockState var3) {
        var3 = this.update(var1, var2, var2, var3);
        ArrayList var4 = Lists.newArrayList(this.affectedNeighbors);
        this.affectedNeighbors.clear();

        for (BlockPos var6 : var4) {
            var1.updateNeighborsAlways(var6, this);
        }

        return var3;
    }

    private BlockState update(World var1, BlockPos var2, BlockPos var3, BlockState var4) {
        BlockState var5 = var4;
        int var6 = (Integer)var5.get(POWER);
        int var7 = 0;
        var7 = this.getPower(var1, var3, var7);
        this.wiresGivePower = false;
        int var8 = var1.getReceivedRedstonePower(var2);
        this.wiresGivePower = true;
        if (var8 > 0 && var8 > var7 - 1) {
            var7 = var8;
        }

        int var9 = 0;

        for (Direction var11 : class_2560.HORIZONTAL) {
            BlockPos var12 = var2.offset(var11);
            boolean var13 = var12.getX() != var3.getX() || var12.getZ() != var3.getZ();
            if (var13) {
                var9 = this.getPower(var1, var12, var9);
            }

            if (var1.getBlockState(var12).getBlock().isFullCube() && !var1.getBlockState(var2.up()).getBlock().isFullCube()) {
                if (var13 && var2.getY() >= var3.getY()) {
                    var9 = this.getPower(var1, var12.up(), var9);
                }
            } else if (!var1.getBlockState(var12).getBlock().isFullCube() && var13 && var2.getY() <= var3.getY()) {
                var9 = this.getPower(var1, var12.down(), var9);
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
            var4 = var4.with(POWER, var7);
            if (var1.getBlockState(var2) == var5) {
                var1.setBlockState(var2, var4, 2);
            }

            this.affectedNeighbors.add(var2);

            for (Direction var19 : Direction.values()) {
                this.affectedNeighbors.add(var2.offset(var19));
            }
        }

        return var4;
    }

    private void updateNeighbors(World var1, BlockPos var2) {
        if (var1.getBlockState(var2).getBlock() == this) {
            var1.updateNeighborsAlways(var2, this);

            for (Direction var6 : Direction.values()) {
                var1.updateNeighborsAlways(var2.offset(var6), this);
            }
        }
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            this.update(var1, var2, var3);

            for (Direction var5 : class_2560.VERTICAL) {
                var1.updateNeighborsAlways(var2.offset(var5), this);
            }

            for (Direction var9 : class_2560.HORIZONTAL) {
                this.updateNeighbors(var1, var2.offset(var9));
            }

            for (Direction var10 : class_2560.HORIZONTAL) {
                BlockPos var6 = var2.offset(var10);
                if (var1.getBlockState(var6).getBlock().isFullCube()) {
                    this.updateNeighbors(var1, var6.up());
                } else {
                    this.updateNeighbors(var1, var6.down());
                }
            }
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        super.onBreaking(var1, var2, var3);
        if (!var1.isClient) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighborsAlways(var2.offset(var7), this);
            }

            this.update(var1, var2, var3);

            for (Direction var10 : class_2560.HORIZONTAL) {
                this.updateNeighbors(var1, var2.offset(var10));
            }

            for (Direction var11 : class_2560.HORIZONTAL) {
                BlockPos var12 = var2.offset(var11);
                if (var1.getBlockState(var12).getBlock().isFullCube()) {
                    this.updateNeighbors(var1, var12.up());
                } else {
                    this.updateNeighbors(var1, var12.down());
                }
            }
        }
    }

    private int getPower(World var1, BlockPos var2, int var3) {
        if (var1.getBlockState(var2).getBlock() != this) {
            return var3;
        }

        int var4 = (Integer)var1.getBlockState(var2).get(POWER);
        return var4 > var3 ? var4 : var3;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            if (this.canBePlacedAtPos(var1, var2)) {
                this.update(var1, var2, var3);
            } else {
                this.dropAsItem(var1, var2, var3, 0);
                var1.setAir(var2);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.REDSTONE;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return !this.wiresGivePower ? 0 : this.getWeakRedstonePower(var1, var2, var3, var4);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!this.wiresGivePower) {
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

        for (Direction var8 : class_2560.HORIZONTAL) {
            if (this.connectsTo(var1, var2, var8)) {
                var6.add(var8);
            }
        }

        if (var4.method_10538().method_10546() && var6.isEmpty()) {
            return var5;
        } else {
            return var6.contains(var4) && !var6.contains(var4.rotateYCounterclockwise()) && !var6.contains(var4.rotateYClockwise()) ? var5 : 0;
        }
    }

    private boolean connectsTo(BlockView var1, BlockPos var2, Direction var3) {
        BlockPos var4 = var2.offset(var3);
        BlockState var5 = var1.getBlockState(var4);
        Block var6 = var5.getBlock();
        boolean var7 = var6.isFullCube();
        boolean var8 = var1.getBlockState(var2.up()).getBlock().isFullCube();
        if (!var8 && var7 && connectsTo(var1, var4.up())) {
            return true;
        } else if (connectsTo(var5, var3)) {
            return true;
        } else {
            return var6 == Blocks.POWERED_REPEATER && var5.get(AbstractRedstoneGateBlock.FACING) == var3 ? true : !var7 && connectsTo(var1, var4.down());
        }
    }

    protected static boolean connectsTo(BlockView var0, BlockPos var1) {
        return connectsTo(var0.getBlockState(var1));
    }

    protected static boolean connectsTo(BlockState var0) {
        return connectsTo(var0, null);
    }

    protected static boolean connectsTo(BlockState var0, Direction var1) {
        Block var2 = var0.getBlock();
        if (var2 == Blocks.REDSTONE_WIRE) {
            return true;
        } else if (Blocks.UNPOWERED_REPEATER.isComparator(var2)) {
            Direction var3 = (Direction)var0.get(RepeaterBlock.FACING);
            return var3 == var1 || var3.getOpposite() == var1;
        } else {
            return var2.emitsRedstonePower() && var1 != null;
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return this.wiresGivePower;
    }

    @Environment(EnvType.CLIENT)
    private int getColorIntensity(int var1) {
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
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(POWER, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, NORTH, EAST, SOUTH, WEST, POWER);
    }
}

