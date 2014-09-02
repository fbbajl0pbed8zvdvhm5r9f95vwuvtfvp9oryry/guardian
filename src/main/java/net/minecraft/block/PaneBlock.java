package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PaneBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    private final boolean canDrop;

    protected PaneBlock(Material var1, boolean var2) {
        super(var1);
        this.setDefaultState(this.stateManager.getDefaultState().with(NORTH, false).with(EAST, false).with(SOUTH, false).with(WEST, false));
        this.canDrop = var2;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        return var1.with(NORTH, this.canConnectToGlass(var2.getBlockState(var3.north()).getBlock()))
            .with(SOUTH, this.canConnectToGlass(var2.getBlockState(var3.south()).getBlock()))
            .with(WEST, this.canConnectToGlass(var2.getBlockState(var3.west()).getBlock()))
            .with(EAST, this.canConnectToGlass(var2.getBlockState(var3.east()).getBlock()));
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return !this.canDrop ? null : super.getDropItem(var1, var2, var3);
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
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2).getBlock() == this ? false : super.isSideInvisible(var1, var2, var3);
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        boolean var7 = this.canConnectToGlass(var1.getBlockState(var2.north()).getBlock());
        boolean var8 = this.canConnectToGlass(var1.getBlockState(var2.south()).getBlock());
        boolean var9 = this.canConnectToGlass(var1.getBlockState(var2.west()).getBlock());
        boolean var10 = this.canConnectToGlass(var1.getBlockState(var2.east()).getBlock());
        if ((!var9 || !var10) && (var9 || var10 || var7 || var8)) {
            if (var9) {
                this.setBoundingBox(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
            } else if (var10) {
                this.setBoundingBox(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
            }
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        }

        if ((!var7 || !var8) && (var9 || var10 || var7 || var8)) {
            if (var7) {
                this.setBoundingBox(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
            } else if (var8) {
                this.setBoundingBox(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
            }
        } else {
            this.setBoundingBox(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        float var3 = 0.4375F;
        float var4 = 0.5625F;
        float var5 = 0.4375F;
        float var6 = 0.5625F;
        boolean var7 = this.canConnectToGlass(var1.getBlockState(var2.north()).getBlock());
        boolean var8 = this.canConnectToGlass(var1.getBlockState(var2.south()).getBlock());
        boolean var9 = this.canConnectToGlass(var1.getBlockState(var2.west()).getBlock());
        boolean var10 = this.canConnectToGlass(var1.getBlockState(var2.east()).getBlock());
        if ((!var9 || !var10) && (var9 || var10 || var7 || var8)) {
            if (var9) {
                var3 = 0.0F;
            } else if (var10) {
                var4 = 1.0F;
            }
        } else {
            var3 = 0.0F;
            var4 = 1.0F;
        }

        if ((!var7 || !var8) && (var9 || var10 || var7 || var8)) {
            if (var7) {
                var5 = 0.0F;
            } else if (var8) {
                var6 = 1.0F;
            }
        } else {
            var5 = 0.0F;
            var6 = 1.0F;
        }

        this.setBoundingBox(var3, 0.0F, var5, var4, 1.0F, var6);
    }

    public final boolean canConnectToGlass(Block var1) {
        return var1.isFullBlock()
            || var1 == this
            || var1 == Blocks.GLASS
            || var1 == Blocks.STAINED_GLASS
            || var1 == Blocks.STAINED_GLASS_PANE
            || var1 instanceof PaneBlock;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }

    @Override
    public int getData(BlockState var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT_MIPPED;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, NORTH, EAST, WEST, SOUTH);
    }
}

