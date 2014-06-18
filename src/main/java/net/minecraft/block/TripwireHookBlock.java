package net.minecraft.block;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireHookBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "north",
        "south",
        "west",
        "east",
        "attached_north",
        "attached_south",
        "attached_west",
        "attached_east",
        "attached_suspended_north",
        "attached_suspended_south",
        "attached_suspended_west",
        "attached_suspended_east",
        "powered_north",
        "powered_south",
        "powered_west",
        "powered_east",
        "attached_powered_north",
        "attached_powered_south",
        "attached_powered_west",
        "attached_powered_east",
        "attached_suspended_powered_north",
        "attached_suspended_powered_south",
        "attached_suspended_powered_west",
        "attached_suspended_powered_east"
    );
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");

    public TripwireHookBlock() {
        super(Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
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

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return var3.getAxis().isHorizontal() && var1.getBlock(var2.offset(var3.getOpposite())).isSolid();
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        for (Direction var6 : Direction__Plane.HORIZONTAL.get()) {
            if (var1.getBlock(var2.offset(var6)).isSolid()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return var3.getAxis().isHorizontal() ? this.defaultState().set(FACING, var3) : this.defaultState();
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        this.updateState(var1, var2, var3, false, false, -1, null);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var4 != this) {
            if (this.canSurviveOrBreak(var1, var2, var3)) {
                Direction var5 = (Direction)var3.get(FACING);
                if (!var1.getBlock(var2.offset(var5.getOpposite())).isSolid()) {
                    this.dropItems(var1, var2, var3, 0);
                    var1.removeBlock(var2);
                }
            }
        }
    }

    public void updateState(World var1, BlockPos var2, BlockState var3, boolean var4, boolean var5, int var6, BlockState var7) {
        Direction var8 = (Direction)var3.get(FACING);
        boolean var9 = (Boolean)var3.get(ATTACHED);
        boolean var10 = (Boolean)var3.get(POWERED);
        boolean var11 = !var4;
        boolean var12 = false;
        boolean var13 = !World.hasSolidTop(var1, var2.down());
        int var14 = 0;
        BlockState[] var15 = new BlockState[42];

        for (int var16 = 1; var16 < 42; var16++) {
            BlockPos var17 = var2.offset(var8, var16);
            BlockState var18 = var1.getBlockState(var17);
            if (var18.getBlock() == Blocks.TRIPWIRE_HOOK) {
                int var29 = var1.getBlockMetadata(var17);
                if ((var29 & 3) == var8.getOpposite().getIdHorizontal()) {
                    var14 = var16;
                }
                break;
            }

            if (var18.getBlock() != Blocks.TRIPWIRE && var16 != var6) {
                var15[var16] = null;
                var11 = false;
            } else {
                if (var16 == var6) {
                    var18 = (BlockState)Objects.firstNonNull(var7, var18);
                }

                boolean var19 = !(Boolean)var18.get(TripwireBlock.DISARMED);
                boolean var20 = (Boolean)var18.get(TripwireBlock.POWERED);
                boolean var21 = (Boolean)var18.get(TripwireBlock.SUSPENDED);
                var11 &= var21 == var13;
                var12 |= var19 && var20;
                var15[var16] = var18;
                if (var16 == var6) {
                    var1.scheduleTick(var2, this, this.getTickRate(var1));
                    var11 &= var19;
                }
            }
        }

        var11 &= var14 > 1;
        var12 &= var11;
        BlockState var24 = this.defaultState().set(ATTACHED, var11).set(POWERED, var12);
        if (var14 > 0) {
            BlockPos var25 = var2.offset(var8, var14);
            Direction var27 = var8.getOpposite();
            var1.setBlockState(var25, var24.set(FACING, var27), 3);
            this.updateNeighbors(var1, var25, var27);
            this.playClickSound(var1, var25, var11, var12, var9, var10);
        }

        this.playClickSound(var1, var2, var11, var12, var9, var10);
        if (!var4) {
            var1.setBlockState(var2, var24.set(FACING, var8), 3);
            if (var5) {
                this.updateNeighbors(var1, var2, var8);
            }
        }

        if (var9 != var11) {
            for (int var26 = 1; var26 < var14; var26++) {
                BlockPos var28 = var2.offset(var8, var26);
                BlockState var30 = var15[var26];
                if (var30 != null) {
                    var1.setBlockState(var28, var30.set(ATTACHED, var11), 3);
                }
            }
        }
    }

    @Override
    public void randomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.updateState(var1, var2, var3, false, true, -1, null);
    }

    private void playClickSound(World var1, BlockPos var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        if (var4 && !var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.6F);
        } else if (!var4 && var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.5F);
        } else if (var3 && !var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.7F);
        } else if (!var3 && var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.bowhit", 0.4F, 1.2F / (var1.random.nextFloat() * 0.2F + 0.9F));
        }
    }

    private void updateNeighbors(World var1, BlockPos var2, Direction var3) {
        var1.updateNeighbors(var2, this);
        var1.updateNeighbors(var2.offset(var3.getOpposite()), this);
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) & 3;
        float var4 = 0.1875F;
        switch (Direction.byIdHorizontal(var3)) {
            case EAST:
                this.setShape(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
                break;
            case WEST:
                this.setShape(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
                break;
            case SOUTH:
                this.setShape(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
                break;
            case NORTH:
                this.setShape(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        boolean var4 = (Boolean)var3.get(ATTACHED);
        boolean var5 = (Boolean)var3.get(POWERED);
        if (var4 || var5) {
            this.updateState(var1, var2, var3, true, false, -1, null);
        }

        if (var5) {
            var1.updateNeighbors(var2, this);
            var1.updateNeighbors(var2.offset(((Direction)var3.get(FACING)).getOpposite()), this);
        }

        super.onRemoved(var1, var2, var3);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var3.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!(Boolean)var3.get(POWERED)) {
            return 0;
        } else {
            return var3.get(FACING) == var4 ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(var3 & 3)).set(POWERED, (var3 & 8) > 0).set(ATTACHED, (var3 & 4) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        if ((Boolean)var1.get(ATTACHED)) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED, ATTACHED);
    }
}

