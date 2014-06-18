package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "flat_ns",
        "flat_ew",
        "raised_e",
        "raised_w",
        "raised_n",
        "raised_s",
        "active_flat_ns",
        "active_flat_ew",
        "active_raised_e",
        "active_raised_w",
        "active_raised_n",
        "active_raised_s"
    );
    protected static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class, new DetectorRailBlock__48902148());
    private static final BooleanProperty POWERED = BooleanProperty.of("powered");

    public DetectorRailBlock() {
        super(true);
        this.setTicksRandomly(true);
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
        if (!var1.isClient) {
            if ((Boolean)var3.get(POWERED)) {
                this.updateOutputState(var1, var2, var3);
            }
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
        float var6 = 0.125F;
        List var7 = var1.getEntitiesOfType(
            MinecartEntity.class,
            new Box(var2.getX() + var6, var2.getY(), var2.getZ() + var6, var2.getX() + 1 - var6, var2.getY() + 1 - var6, var2.getZ() + 1 - var6)
        );
        if (!var7.isEmpty()) {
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
        if ((var1.getBlockMetadata(var2) & 8) > 0) {
            float var3 = 0.125F;
            List var4 = var1.getEntitiesOfType(
                CommandBlockMinecartEntity.class,
                new Box(var2.getX() + var3, var2.getY(), var2.getZ() + var3, var2.getX() + 1 - var3, var2.getY() + 1 - var3, var2.getZ() + 1 - var3)
            );
            if (var4.size() > 0) {
                return ((CommandBlockMinecartEntity)var4.get(0)).getCommandExecutor().getSuccessCount();
            }

            List var5 = var1.getEntitiesOfType(
                MinecartEntity.class,
                new Box(var2.getX() + var3, var2.getY(), var2.getZ() + var3, var2.getX() + 1 - var3, var2.getY() + 1 - var3, var2.getZ() + 1 - var3),
                EntityFilter.INVENTORY
            );
            if (var5.size() > 0) {
                return InventoryMenu.getAnalogSignal((Inventory)var5.get(0));
            }
        }

        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(SHAPE, AbstractRailBlock__Shape.byId(var3 & 7)).set(POWERED, (var3 & 8) > 0);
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

