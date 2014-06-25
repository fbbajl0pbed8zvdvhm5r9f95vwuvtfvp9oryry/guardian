package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DirtBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("dirt", "coarse_dirt", "podzol");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", DirtBlock__Variant.class);
    private static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected DirtBlock() {
        super(Material.DIRT);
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

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants(String var1) {
        return var1.equals("podzol") ? Lists.newArrayList("normal", "snowed") : Lists.newArrayList("normal");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.DIRT.getId()));
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.COARSE_DIRT.getId()));
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.PODZOL.getId()));
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (var3 == DirtBlock__Variant.PODZOL.getId()) {
            return DirtBlock__Variant.PODZOL.getId();
        } else {
            return var3 == DirtBlock__Variant.COARSE_DIRT.getId() ? DirtBlock__Variant.COARSE_DIRT.getId() : DirtBlock__Variant.DIRT.getId();
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, DirtBlock__Variant.byId(var1));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DirtBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, SNOWY);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return var1.get(VARIANT) == DirtBlock__Variant.PODZOL ? DirtBlock__Variant.DIRT.getId() : ((DirtBlock__Variant)var1.get(VARIANT)).getId();
    }
}

