package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.RailShape;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.property.Property;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractRailBlock extends Block {
    protected final boolean forbidCurves;

    public static boolean isRail(World var0, BlockPos var1) {
        return isRail(var0.getBlockState(var1));
    }

    public static boolean isRail(BlockState var0) {
        Block var1 = var0.getBlock();
        return var1 == Blocks.RAIL || var1 == Blocks.POWERED_RAIL || var1 == Blocks.DETECTOR_RAIL || var1 == Blocks.ACTIVATOR_RAIL;
    }

    protected AbstractRailBlock(boolean var1) {
        super(Material.DECORATION);
        this.forbidCurves = var1;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setItemGroup(ItemGroup.TRANSPORTATION);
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
    public BlockHitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.setBoundingBox(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        RailShape var4 = var3.getBlock() == this ? (RailShape)var3.get(this.getShapeProperty()) : null;
        if (var4 != null && var4.isAscending()) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        }
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return World.isOpaque(var1, var2.down());
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            var3 = this.updateBlockState(var1, var2, var3, true);
            if (this.forbidCurves) {
                this.neighborUpdate(var1, var2, var3, this);
            }
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            RailShape var5 = (RailShape)var3.get(this.getShapeProperty());
            boolean var6 = false;
            if (!World.isOpaque(var1, var2.down())) {
                var6 = true;
            }

            if (var5 == RailShape.ASCENDING_EAST && !World.isOpaque(var1, var2.east())) {
                var6 = true;
            } else if (var5 == RailShape.ASCENDING_WEST && !World.isOpaque(var1, var2.west())) {
                var6 = true;
            } else if (var5 == RailShape.ASCENDING_NORTH && !World.isOpaque(var1, var2.north())) {
                var6 = true;
            } else if (var5 == RailShape.ASCENDING_SOUTH && !World.isOpaque(var1, var2.south())) {
                var6 = true;
            }

            if (var6) {
                this.dropAsItem(var1, var2, var3, 0);
                var1.setAir(var2);
            } else {
                this.updateBlockState(var1, var2, var3, var4);
            }
        }
    }

    protected void updateBlockState(World var1, BlockPos var2, BlockState var3, Block var4) {
    }

    protected BlockState updateBlockState(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return var1.isClient ? var3 : new class_174(this, var1, var2, var3).method_8620(var1.isReceivingRedstonePower(var2), var4).method_8621();
    }

    @Override
    public int getPistonInteractionType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        super.onBreaking(var1, var2, var3);
        if (((RailShape)var3.get(this.getShapeProperty())).isAscending()) {
            var1.updateNeighborsAlways(var2.up(), this);
        }

        if (this.forbidCurves) {
            var1.updateNeighborsAlways(var2, this);
            var1.updateNeighborsAlways(var2.down(), this);
        }
    }

    public abstract Property getShapeProperty();
}

