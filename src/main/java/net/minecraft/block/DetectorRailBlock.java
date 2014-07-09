package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DetectorRailBlock extends AbstractRailBlock {
    public static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class, new DetectorRailBlock__48902148());
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    public DetectorRailBlock() {
        super(true);
        this.setTicksRandomly(true);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(POWERED, false).set(SHAPE, AbstractRailBlock__Shape.NORTH_SOUTH);
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient) {
            if (!(Boolean)var3.get(POWERED)) {
                this.updateOutputState(var1, var2, var3);
            }
        }
    }

    @Override
    public void randomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient && (Boolean)var3.get(POWERED)) {
            this.updateOutputState(var1, var2, var3);
        }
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
            return var4 == Direction.UP ? 15 : 0;
        }
    }

    private void updateOutputState(World var1, BlockPos var2, BlockState var3) {
        boolean var4 = (Boolean)var3.get(POWERED);
        boolean var5 = false;
        List var6 = this.getMinecarts(var1, var2, MinecartEntity.class);
        if (!var6.isEmpty()) {
            var5 = true;
        }

        if (var5 && !var4) {
            var1.setBlockState(var2, var3.set(POWERED, true), 3);
            var1.updateNeighbors(var2, this);
            var1.updateNeighbors(var2.down(), this);
            var1.notifyRegionChanged(var2, var2);
        }

        if (!var5 && var4) {
            var1.setBlockState(var2, var3.set(POWERED, false), 3);
            var1.updateNeighbors(var2, this);
            var1.updateNeighbors(var2.down(), this);
            var1.notifyRegionChanged(var2, var2);
        }

        if (var5) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }

        var1.updateNeighborComparators(var2, this);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        super.onAdded(var1, var2, var3);
        this.updateOutputState(var1, var2, var3);
    }

    @Override
    public Property getShapeProperty() {
        return SHAPE;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        if ((Boolean)var1.getBlockState(var2).get(POWERED)) {
            List var3 = this.getMinecarts(var1, var2, CommandBlockMinecartEntity.class);
            if (!var3.isEmpty()) {
                return ((CommandBlockMinecartEntity)var3.get(0)).getCommandExecutor().getSuccessCount();
            }

            List var4 = this.getMinecarts(var1, var2, MinecartEntity.class, EntityFilter.INVENTORY);
            if (!var4.isEmpty()) {
                return InventoryMenu.getAnalogSignal((Inventory)var4.get(0));
            }
        }

        return 0;
    }

    protected List getMinecarts(World var1, BlockPos var2, Class var3, Predicate... var4) {
        Box var5 = this.getBoundsForMinecarts(var2);
        return var4.length != 1 ? var1.getEntitiesOfType(var3, var5) : var1.getEntitiesOfType(var3, var5, var4[0]);
    }

    private Box getBoundsForMinecarts(BlockPos var1) {
        float var2 = 0.2F;
        return new Box(var1.getX() + 0.2F, var1.getY(), var1.getZ() + 0.2F, var1.getX() + 1 - 0.2F, var1.getY() + 1 - 0.2F, var1.getZ() + 1 - 0.2F);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(SHAPE, AbstractRailBlock__Shape.byId(var1 & 7)).set(POWERED, (var1 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((AbstractRailBlock__Shape)var1.get(SHAPE)).getId();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE, POWERED);
    }
}

