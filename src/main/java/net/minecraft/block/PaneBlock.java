package net.minecraft.block;

import com.google.common.collect.Lists;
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
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PaneBlock extends Block {
    protected static final List MODEL_VARIANTS = Lists.newArrayList(
        "none", "n", "e", "s", "w", "ne", "es", "sw", "nw", "ns", "ew", "nse", "sew", "swn", "new", "nsew"
    );
    protected static final BooleanProperty NORTH = BooleanProperty.of("north");
    protected static final BooleanProperty EAST = BooleanProperty.of("east");
    protected static final BooleanProperty SOUTH = BooleanProperty.of("south");
    protected static final BooleanProperty WEST = BooleanProperty.of("west");
    private final boolean hasDrops;

    protected PaneBlock(Material var1, boolean var2) {
        super(var1);
        this.hasDrops = var2;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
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

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var1.getBlock(var2) == this ? false : super.shouldRenderFace(var1, var2, var3);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        boolean var7 = (Boolean)var3.get(NORTH);
        boolean var8 = (Boolean)var3.get(SOUTH);
        boolean var9 = (Boolean)var3.get(WEST);
        boolean var10 = (Boolean)var3.get(EAST);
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
        boolean var7 = this.shouldConnectTo(var1.getBlock(var2.north()));
        boolean var8 = this.shouldConnectTo(var1.getBlock(var2.south()));
        boolean var9 = this.shouldConnectTo(var1.getBlock(var2.west()));
        boolean var10 = this.shouldConnectTo(var1.getBlock(var2.east()));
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

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Item.byBlock(this), 1, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState()
            .set(NORTH, this.shouldConnectTo(var1.getBlock(var2.north())))
            .set(EAST, this.shouldConnectTo(var1.getBlock(var2.east())))
            .set(SOUTH, this.shouldConnectTo(var1.getBlock(var2.south())))
            .set(WEST, this.shouldConnectTo(var1.getBlock(var2.west())));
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

