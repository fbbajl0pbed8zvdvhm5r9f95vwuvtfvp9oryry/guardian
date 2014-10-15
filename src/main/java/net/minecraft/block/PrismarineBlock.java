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
import net.minecraft.locale.I18n;

public class PrismarineBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PrismarineBlock__Variant.class);
    public static final int ROUGH_VARIANT = PrismarineBlock__Variant.ROUGH.getId();
    public static final int BRICKS_VARIANT = PrismarineBlock__Variant.BRICKS.getId();
    public static final int DARK_VARIANT = PrismarineBlock__Variant.DARK.getId();

    public PrismarineBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PrismarineBlock__Variant.ROUGH));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + "." + PrismarineBlock__Variant.ROUGH.getName() + ".name");
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return var1.get(VARIANT) == PrismarineBlock__Variant.ROUGH ? MapColor.CYAN : MapColor.DIAMOND;
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((PrismarineBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((PrismarineBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, PrismarineBlock__Variant.byId(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, ROUGH_VARIANT));
        var3.add(new ItemStack(var1, 1, BRICKS_VARIANT));
        var3.add(new ItemStack(var1, 1, DARK_VARIANT));
    }
}

