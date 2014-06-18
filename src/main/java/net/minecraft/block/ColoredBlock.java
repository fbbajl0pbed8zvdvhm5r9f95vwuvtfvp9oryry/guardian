package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class ColoredBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    );
    private static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);
    private final String model;

    public ColoredBlock(Material var1, String var2) {
        super(var1);
        this.model = var2;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : MODEL_VARIANTS) {
            var2.add(var4 + "_" + this.model);
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        ArrayList var1 = Lists.newArrayList();

        for (String var3 : MODEL_VARIANTS) {
            var1.add(var3 + "_" + this.model);
        }

        return var1;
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

