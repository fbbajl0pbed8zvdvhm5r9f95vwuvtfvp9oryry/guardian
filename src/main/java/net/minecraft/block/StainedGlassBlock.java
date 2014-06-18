package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class StainedGlassBlock extends TransparentBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "black_stained_glass",
        "red_stained_glass",
        "green_stained_glass",
        "brown_stained_glass",
        "blue_stained_glass",
        "purple_stained_glass",
        "cyan_stained_glass",
        "silver_stained_glass",
        "gray_stained_glass",
        "pink_stained_glass",
        "lime_stained_glass",
        "yellow_stained_glass",
        "light_blue_stained_glass",
        "magenta_stained_glass",
        "orange_stained_glass",
        "white_stained_glass"
    );
    public static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    public StainedGlassBlock(Material var1) {
        super(var1, false);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getMapColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (DyeColor var7 : DyeColor.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(COLOR, DyeColor.byId(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, COLOR);
    }
}

