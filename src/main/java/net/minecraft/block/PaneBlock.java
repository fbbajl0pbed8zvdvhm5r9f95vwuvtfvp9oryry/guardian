package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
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
    private final String topSpriteName;
    private final boolean hasDrops;
    private final String sideSpriteName;
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    protected PaneBlock(String var1, String var2, Material var3, boolean var4) {
        super(var3);
        this.topSpriteName = var2;
        this.hasDrops = var4;
        this.sideSpriteName = var1;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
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
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var1.getBlock(var2) == this ? false : super.shouldRenderFace(var1, var2, var3);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        boolean var6 = this.shouldConnectTo(var1.getBlock(var2.north()));
        boolean var7 = this.shouldConnectTo(var1.getBlock(var2.south()));
        boolean var8 = this.shouldConnectTo(var1.getBlock(var2.west()));
        boolean var9 = this.shouldConnectTo(var1.getBlock(var2.east()));
        if ((!var8 || !var9) && (var8 || var9 || var6 || var7)) {
            if (var8 && !var9) {
                this.setShape(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
                super.addCollisions(var1, var2, var3, var4, var5);
            } else if (!var8 && var9) {
                this.setShape(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
                super.addCollisions(var1, var2, var3, var4, var5);
            }
        } else {
            this.setShape(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.addCollisions(var1, var2, var3, var4, var5);
        }

        if ((!var6 || !var7) && (var8 || var9 || var6 || var7)) {
            if (var6 && !var7) {
                this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
                super.addCollisions(var1, var2, var3, var4, var5);
            } else if (!var6 && var7) {
                this.setShape(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5);
            }
        } else {
            this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.addCollisions(var1, var2, var3, var4, var5);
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

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 == Direction.DOWN ? this.topSprite : this.sprite;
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

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(this), 1, var1);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.sideSpriteName);
        this.topSprite = var1.registerSprite(this.topSpriteName);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(NORTH, this.shouldConnectTo(var1.getBlock(var2.north())));
        var4.put(EAST, this.shouldConnectTo(var1.getBlock(var2.east())));
        var4.put(SOUTH, this.shouldConnectTo(var1.getBlock(var2.south())));
        var4.put(WEST, this.shouldConnectTo(var1.getBlock(var2.west())));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }
}

