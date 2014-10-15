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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PlanksBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class);

    public PlanksBlock() {
        super(Material.WOOD);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PlanksBlock__Variant.OAK));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (PlanksBlock__Variant var7 : PlanksBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, PlanksBlock__Variant.byId(var1));
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((PlanksBlock__Variant)var1.get(VARIANT)).getColor();
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

