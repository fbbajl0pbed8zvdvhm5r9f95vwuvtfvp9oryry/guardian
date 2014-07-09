package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PaneBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    private final boolean hasDrops;

    protected PaneBlock(Material var1, boolean var2) {
        super(var1);
        this.hasDrops = var2;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        return var1.set(NORTH, this.shouldConnectTo(var2.getBlockState(var3.north()).getBlock()))
            .set(SOUTH, this.shouldConnectTo(var2.getBlockState(var3.south()).getBlock()))
            .set(WEST, this.shouldConnectTo(var2.getBlockState(var3.west()).getBlock()))
            .set(EAST, this.shouldConnectTo(var2.getBlockState(var3.east()).getBlock()));
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return !this.hasDrops ? null : super.getDropItem(var1, var2, var3);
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
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        boolean var7 = this.shouldConnectTo(var1.getBlockState(var2.north()).getBlock());
        boolean var8 = this.shouldConnectTo(var1.getBlockState(var2.south()).getBlock());
        boolean var9 = this.shouldConnectTo(var1.getBlockState(var2.west()).getBlock());
        boolean var10 = this.shouldConnectTo(var1.getBlockState(var2.east()).getBlock());
        if ((!var9 || !var10) && (var9 || var10 || var7 || var8)) {
            if (var9) {
                this.setShape(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
                super.addCollisions(var1, var2, var3, var4, var5, var6);
            } else if (var10) {
                this.setShape(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
                super.addCollisions(var1, var2, var3, var4, var5, var6);
            }
        } else {
            this.setShape(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.addCollisions(var1, var2, var3, var4, var5, var6);
        }

        if ((!var7 || !var8) && (var9 || var10 || var7 || var8)) {
            if (var7) {
                this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
                super.addCollisions(var1, var2, var3, var4, var5, var6);
            } else if (var8) {
                this.setShape(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6);
            }
        } else {
            this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.addCollisions(var1, var2, var3, var4, var5, var6);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2).getBlock() == this ? false : super.shouldRenderFace(var1, var2, var3);
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        float var3 = 0.4375F;
        float var4 = 0.5625F;
        float var5 = 0.4375F;
        float var6 = 0.5625F;
        boolean var7 = this.shouldConnectTo(var1.getBlockState(var2.north()).getBlock());
        boolean var8 = this.shouldConnectTo(var1.getBlockState(var2.south()).getBlock());
        boolean var9 = this.shouldConnectTo(var1.getBlockState(var2.west()).getBlock());
        boolean var10 = this.shouldConnectTo(var1.getBlockState(var2.east()).getBlock());
        if ((!var9 || !var10) && (var9 || var10 || var7 || var8)) {
            if (var9 && !var10) {
                var3 = 0.0F;
            } else if (!var9 && var10) {
                var4 = 1.0F;
            }
        } else {
            var3 = 0.0F;
            var4 = 1.0F;
        }

        if ((!var7 || !var8) && (var9 || var10 || var7 || var8)) {
            if (var7 && !var8) {
                var5 = 0.0F;
            } else if (!var7 && var8) {
                var6 = 1.0F;
            }
        } else {
            var5 = 0.0F;
            var6 = 1.0F;
        }

        this.setShape(var3, 0.0F, var5, var4, 1.0F, var6);
    }

    public final boolean shouldConnectTo(Block var1) {
        return var1.isOpaque()
            || var1 == this
            || var1 == Blocks.GLASS
            || var1 == Blocks.STAINED_GLASS
            || var1 == Blocks.STAINED_GLASS_PANE
            || var1 instanceof PaneBlock;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH);
    }
}

