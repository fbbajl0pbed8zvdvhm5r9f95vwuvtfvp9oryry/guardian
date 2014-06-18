package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class PrismarineBlock extends Block {
    private static final List MODEL_DEFINITIONS = Lists.newArrayList("prismarine_rough", "prismarine_bricks", "prismarine_dark");
    private static final EnumProperty VARIANT = EnumProperty.of("variant", PrismarineBlock__Variant.class);
    public static final int ROUGH_VARIANT = PrismarineBlock__Variant.ROUGH.getId();
    public static final int BRICKS_VARIANT = PrismarineBlock__Variant.BRICKS.getId();
    public static final int DARK_VARIANT = PrismarineBlock__Variant.DARK.getId();
    public static final String[] f_52309254 = new String[]{"rough", "bricks", "dark"};

    public PrismarineBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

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
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(VARIANT, PrismarineBlock__Variant.byId(var3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, ROUGH_VARIANT));
        var3.add(new ItemStack(var1, 1, BRICKS_VARIANT));
        var3.add(new ItemStack(var1, 1, DARK_VARIANT));
    }
}

