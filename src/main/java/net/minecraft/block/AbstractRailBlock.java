package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractRailBlock extends Block {
    protected final boolean alwaysStraight;

    public static boolean isRail(World var0, BlockPos var1) {
        return isRail(var0.getBlockState(var1));
    }

    public static boolean isRail(BlockState var0) {
        Block var1 = var0.getBlock();
        return var1 == Blocks.RAIL || var1 == Blocks.POWERED_RAIL || var1 == Blocks.DETECTOR_RAIL || var1 == Blocks.ACTIVATOR_RAIL;
    }

    protected AbstractRailBlock(boolean var1) {
        super(Material.DECORATION);
        this.alwaysStraight = var1;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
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
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        AbstractRailBlock__Shape var4 = var3.getBlock() == this ? (AbstractRailBlock__Shape)var3.get(this.getShapeProperty()) : null;
        if (var4 != null && var4.isAscending()) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        }
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down());
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            var3 = this.updateShape(var1, var2, var3, true);
            if (this.alwaysStraight) {
                this.neighborChanged(var1, var2, var3, this);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            AbstractRailBlock__Shape var5 = (AbstractRailBlock__Shape)var3.get(this.getShapeProperty());
            boolean var6 = false;
            if (!World.hasSolidTop(var1, var2.down())) {
                var6 = true;
            }

            if (var5 == AbstractRailBlock__Shape.ASCENDING_EAST && !World.hasSolidTop(var1, var2.east())) {
                var6 = true;
            } else if (var5 == AbstractRailBlock__Shape.ASCENDING_WEST && !World.hasSolidTop(var1, var2.west())) {
                var6 = true;
            } else if (var5 == AbstractRailBlock__Shape.ASCENDING_NORTH && !World.hasSolidTop(var1, var2.north())) {
                var6 = true;
            } else if (var5 == AbstractRailBlock__Shape.ASCENDING_SOUTH && !World.hasSolidTop(var1, var2.south())) {
                var6 = true;
            }

            if (var6) {
                this.dropItems(var1, var2, var3, 0);
                var1.removeBlock(var2);
            } else {
                this.updateState(var1, var2, var3, var4);
            }
        }
    }

    protected void updateState(World var1, BlockPos var2, BlockState var3, Block var4) {
    }

    protected BlockState updateShape(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return var1.isClient ? var3 : new AbstractRailBlock__RailNode(this, var1, var2, var3).updateState(var1.hasNeighborSignal(var2), var4).getState();
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        super.onRemoved(var1, var2, var3);
        if (((AbstractRailBlock__Shape)var3.get(this.getShapeProperty())).isAscending()) {
            var1.updateNeighbors(var2.up(), this);
        }

        if (this.alwaysStraight) {
            var1.updateNeighbors(var2, this);
            var1.updateNeighbors(var2.down(), this);
        }
    }

    public abstract Property getShapeProperty();
}

