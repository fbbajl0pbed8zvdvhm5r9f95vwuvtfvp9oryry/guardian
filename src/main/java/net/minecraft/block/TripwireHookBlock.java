package net.minecraft.block;

import com.google.common.base.Objects;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class TripwireHookBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");
    public static final BooleanProperty SUSPENDED = BooleanProperty.of("suspended");

    public TripwireHookBlock() {
        super(Material.DECORATION);
        this.setDefaultState(
            this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(POWERED, false).with(ATTACHED, false).with(SUSPENDED, false)
        );
        this.setItemGroup(ItemGroup.REDSTONE);
        this.setTickRandomly(true);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        return var1.with(SUSPENDED, !World.isOpaque(var2, var3.down()));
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

    @Override
    public boolean canBePlacedAdjacent(World var1, BlockPos var2, Direction var3) {
        return var3.method_10538().method_10546() && var1.getBlockState(var2.offset(var3.getOpposite())).getBlock().isFullCube();
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        for (Direction var4 : class_2560.HORIZONTAL) {
            if (var1.getBlockState(var2.offset(var4)).getBlock().isFullCube()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = this.getDefaultState().with(POWERED, false).with(ATTACHED, false).with(SUSPENDED, false);
        if (var3.method_10538().method_10546()) {
            var9 = var9.with(FACING, var3);
        }

        return var9;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        this.update(var1, var2, var3, false, false, -1, null);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var4 != this) {
            if (this.canBePlacedAtPos(var1, var2, var3)) {
                Direction var5 = (Direction)var3.get(FACING);
                if (!var1.getBlockState(var2.offset(var5.getOpposite())).getBlock().isFullCube()) {
                    this.dropAsItem(var1, var2, var3, 0);
                    var1.setAir(var2);
                }
            }
        }
    }

    public void update(World var1, BlockPos var2, BlockState var3, boolean var4, boolean var5, int var6, BlockState var7) {
        Direction var8 = (Direction)var3.get(FACING);
        boolean var9 = (Boolean)var3.get(ATTACHED);
        boolean var10 = (Boolean)var3.get(POWERED);
        boolean var11 = !World.isOpaque(var1, var2.down());
        boolean var12 = !var4;
        boolean var13 = false;
        int var14 = 0;
        BlockState[] var15 = new BlockState[42];

        for (int var16 = 1; var16 < 42; var16++) {
            BlockPos var17 = var2.offset(var8, var16);
            BlockState var18 = var1.getBlockState(var17);
            if (var18.getBlock() == Blocks.TRIPWIRE_HOOK) {
                if (var18.get(FACING) == var8.getOpposite()) {
                    var14 = var16;
                }
                break;
            }

            if (var18.getBlock() != Blocks.TRIPWIRE && var16 != var6) {
                var15[var16] = null;
                var12 = false;
            } else {
                if (var16 == var6) {
                    var18 = (BlockState)Objects.firstNonNull(var7, var18);
                }

                boolean var19 = !(Boolean)var18.get(TripwireBlock.DISARMED);
                boolean var20 = (Boolean)var18.get(TripwireBlock.POWERED);
                boolean var21 = (Boolean)var18.get(TripwireBlock.SUSPENDED);
                var12 &= var21 == var11;
                var13 |= var19 && var20;
                var15[var16] = var18;
                if (var16 == var6) {
                    var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
                    var12 &= var19;
                }
            }
        }

        var12 &= var14 > 1;
        var13 &= var12;
        BlockState var24 = this.getDefaultState().with(ATTACHED, var12).with(POWERED, var13);
        if (var14 > 0) {
            BlockPos var25 = var2.offset(var8, var14);
            Direction var27 = var8.getOpposite();
            var1.setBlockState(var25, var24.with(FACING, var27), 3);
            this.updateNeighborsOnAxis(var1, var25, var27);
            this.playSound(var1, var25, var12, var13, var9, var10);
        }

        this.playSound(var1, var2, var12, var13, var9, var10);
        if (!var4) {
            var1.setBlockState(var2, var24.with(FACING, var8), 3);
            if (var5) {
                this.updateNeighborsOnAxis(var1, var2, var8);
            }
        }

        if (var9 != var12) {
            for (int var26 = 1; var26 < var14; var26++) {
                BlockPos var28 = var2.offset(var8, var26);
                BlockState var29 = var15[var26];
                if (var29 != null && var1.getBlockState(var28).getBlock() != Blocks.AIR) {
                    var1.setBlockState(var28, var29.with(ATTACHED, var12), 3);
                }
            }
        }
    }

    @Override
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.update(var1, var2, var3, false, true, -1, null);
    }

    private void playSound(World var1, BlockPos var2, boolean var3, boolean var4, boolean var5, boolean var6) {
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

    private void updateNeighborsOnAxis(World var1, BlockPos var2, Direction var3) {
        var1.updateNeighborsAlways(var2, this);
        var1.updateNeighborsAlways(var2.offset(var3.getOpposite()), this);
    }

    private boolean canBePlacedAtPos(World var1, BlockPos var2, BlockState var3) {
        if (!this.canBePlacedAtPos(var1, var2)) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        float var3 = 0.1875F;
        switch ((Direction)var1.getBlockState(var2).get(FACING)) {
            case EAST:
                this.setBoundingBox(0.0F, 0.2F, 0.5F - var3, var3 * 2.0F, 0.8F, 0.5F + var3);
                break;
            case WEST:
                this.setBoundingBox(1.0F - var3 * 2.0F, 0.2F, 0.5F - var3, 1.0F, 0.8F, 0.5F + var3);
                break;
            case SOUTH:
                this.setBoundingBox(0.5F - var3, 0.2F, 0.0F, 0.5F + var3, 0.8F, var3 * 2.0F);
                break;
            case NORTH:
                this.setBoundingBox(0.5F - var3, 0.2F, 1.0F - var3 * 2.0F, 0.5F + var3, 0.8F, 1.0F);
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        boolean var4 = (Boolean)var3.get(ATTACHED);
        boolean var5 = (Boolean)var3.get(POWERED);
        if (var4 || var5) {
            this.update(var1, var2, var3, true, false, -1, null);
        }

        if (var5) {
            var1.updateNeighborsAlways(var2, this);
            var1.updateNeighborsAlways(var2.offset(((Direction)var3.get(FACING)).getOpposite()), this);
        }

        super.onBreaking(var1, var2, var3);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var3.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!(Boolean)var3.get(POWERED)) {
            return 0;
        } else {
            return var3.get(FACING) == var4 ? 15 : 0;
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, Direction.fromHorizontal(var1 & 3)).with(POWERED, (var1 & 8) > 0).with(ATTACHED, (var1 & 4) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        if ((Boolean)var1.get(ATTACHED)) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, POWERED, ATTACHED, SUSPENDED);
    }
}

