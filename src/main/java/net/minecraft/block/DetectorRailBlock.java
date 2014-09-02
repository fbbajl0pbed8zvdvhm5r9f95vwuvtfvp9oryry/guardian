package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import net.minecraft.class_4628;
import net.minecraft.block.enums.RailShape;
import net.minecraft.entity.Entity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DetectorRailBlock extends AbstractRailBlock {
    public static final EnumProperty SHAPE = EnumProperty.of("shape", RailShape.class, new class_4628());
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    public DetectorRailBlock() {
        super(true);
        this.setDefaultState(this.stateManager.getDefaultState().with(POWERED, false).with(SHAPE, RailShape.NORTH_SOUTH));
        this.setTickRandomly(true);
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient) {
            if (!(Boolean)var3.get(POWERED)) {
                this.updatePoweredStatus(var1, var2, var3);
            }
        }
    }

    @Override
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient && (Boolean)var3.get(POWERED)) {
            this.updatePoweredStatus(var1, var2, var3);
        }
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
            return var4 == Direction.UP ? 15 : 0;
        }
    }

    private void updatePoweredStatus(World var1, BlockPos var2, BlockState var3) {
        boolean var4 = (Boolean)var3.get(POWERED);
        boolean var5 = false;
        List var6 = this.getDetectedMinecarts(var1, var2, AbstractMinecartEntity.class);
        if (!var6.isEmpty()) {
            var5 = true;
        }

        if (var5 && !var4) {
            var1.setBlockState(var2, var3.with(POWERED, true), 3);
            var1.updateNeighborsAlways(var2, this);
            var1.updateNeighborsAlways(var2.down(), this);
            var1.onRenderRegionUpdate(var2, var2);
        }

        if (!var5 && var4) {
            var1.setBlockState(var2, var3.with(POWERED, false), 3);
            var1.updateNeighborsAlways(var2, this);
            var1.updateNeighborsAlways(var2.down(), this);
            var1.onRenderRegionUpdate(var2, var2);
        }

        if (var5) {
            var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
        }

        var1.updateHorizontalAdjacent(var2, this);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        super.onCreation(var1, var2, var3);
        this.updatePoweredStatus(var1, var2, var3);
    }

    @Override
    public Property getShapeProperty() {
        return SHAPE;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        if ((Boolean)var1.getBlockState(var2).get(POWERED)) {
            List var3 = this.getDetectedMinecarts(var1, var2, CommandBlockMinecartEntity.class);
            if (!var3.isEmpty()) {
                return ((CommandBlockMinecartEntity)var3.get(0)).getCommandExecutor().getSuccessCount();
            }

            List var4 = this.getDetectedMinecarts(var1, var2, AbstractMinecartEntity.class, EntityPredicate.VALID_INVENTORY);
            if (!var4.isEmpty()) {
                return ScreenHandler.calculateComparatorOutput((Inventory)var4.get(0));
            }
        }

        return 0;
    }

    protected List getDetectedMinecarts(World var1, BlockPos var2, Class var3, Predicate... var4) {
        Box var5 = this.getCartDetectionBox(var2);
        return var4.length != 1 ? var1.getEntitiesInBox(var3, var5) : var1.getEntitiesInBox(var3, var5, var4[0]);
    }

    private Box getCartDetectionBox(BlockPos var1) {
        float var2 = 0.2F;
        return new Box(var1.getX() + 0.2F, var1.getY(), var1.getZ() + 0.2F, var1.getX() + 1 - 0.2F, var1.getY() + 1 - 0.2F, var1.getZ() + 1 - 0.2F);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(SHAPE, RailShape.method_8626(var1 & 7)).with(POWERED, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((RailShape)var1.get(SHAPE)).getId();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, SHAPE, POWERED);
    }
}

