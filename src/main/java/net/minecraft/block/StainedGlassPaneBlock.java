package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class StainedGlassPaneBlock extends PaneBlock {
    public static final Sprite[] SIDE_SPRITES = new Sprite[16];
    private static final Sprite[] TOP_SPRITES = new Sprite[16];
    private static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    public StainedGlassPaneBlock() {
        super("glass", "glass_pane_top", Material.GLASS, false);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 == Direction.DOWN ? TOP_SPRITES[~var2 & 15] : SIDE_SPRITES[~var2 & 15];
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH, COLOR);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < SIDE_SPRITES.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);

        for (int var2 = 0; var2 < SIDE_SPRITES.length; var2++) {
            String var3 = DyeColor.byMetadata(var2).getKey();
            SIDE_SPRITES[var2] = var1.registerSprite(this.getSpriteName() + "_" + var3);
            TOP_SPRITES[var2] = var1.registerSprite(this.getSpriteName() + "_pane_top_" + var3);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(NORTH, this.shouldConnectTo(var1.getBlock(var2.north())));
        var4.put(EAST, this.shouldConnectTo(var1.getBlock(var2.east())));
        var4.put(SOUTH, this.shouldConnectTo(var1.getBlock(var2.south())));
        var4.put(WEST, this.shouldConnectTo(var1.getBlock(var2.west())));
        var4.put(COLOR, DyeColor.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }
}

