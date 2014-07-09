package net.minecraft.block;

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

public class ColoredBlock extends Block {
    public static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    public ColoredBlock(Material var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(COLOR, DyeColor.WHITE);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (DyeColor var7 : DyeColor.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getMapColor();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(COLOR, DyeColor.byId(var1));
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

