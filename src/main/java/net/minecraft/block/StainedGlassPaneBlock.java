package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

public class StainedGlassPaneBlock extends PaneBlock {
    protected static final List MODEL_VARIANTS = Lists.newArrayList(
        "none", "n", "e", "s", "w", "ne", "es", "sw", "nw", "ns", "ew", "nse", "sew", "swn", "new", "nsew"
    );
    private static final List MODEL_DEFINITIONS = Lists.newArrayList(
        "black_stained_glass_pane",
        "red_stained_glass_pane",
        "green_stained_glass_pane",
        "brown_stained_glass_pane",
        "blue_stained_glass_pane",
        "purple_stained_glass_pane",
        "cyan_stained_glass_pane",
        "silver_stained_glass_pane",
        "gray_stained_glass_pane",
        "pink_stained_glass_pane",
        "lime_stained_glass_pane",
        "yellow_stained_glass_pane",
        "light_blue_stained_glass_pane",
        "magenta_stained_glass_pane",
        "orange_stained_glass_pane",
        "white_stained_glass_pane"
    );
    private static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    public StainedGlassPaneBlock() {
        super(Material.GLASS, false);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < DyeColor.values().length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState()
            .set(NORTH, this.shouldConnectTo(var1.getBlock(var2.north())))
            .set(EAST, this.shouldConnectTo(var1.getBlock(var2.east())))
            .set(SOUTH, this.shouldConnectTo(var1.getBlock(var2.south())))
            .set(WEST, this.shouldConnectTo(var1.getBlock(var2.west())))
            .set(COLOR, DyeColor.byId(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH, COLOR);
    }
}

