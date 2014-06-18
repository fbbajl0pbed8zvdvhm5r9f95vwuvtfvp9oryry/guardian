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

public class StonebrickBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("stonebrick", "mossy_stonebrick", "cracked_stonebrick", "chiseled_stonebrick");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", StonebrickBlock__Variant.class);
    public static final int DEFAULT_ID = StonebrickBlock__Variant.DEFAULT.getId();
    public static final int MOSSY_ID = StonebrickBlock__Variant.MOSSY.getId();
    public static final int CRACKED_ID = StonebrickBlock__Variant.CRACKED.getId();
    public static final int CHISELED_ID = StonebrickBlock__Variant.CHISELED.getId();

    public StonebrickBlock() {
        super(Material.STONE);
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
        return ((StonebrickBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(VARIANT, StonebrickBlock__Variant.byId(var3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (StonebrickBlock__Variant var7 : StonebrickBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((StonebrickBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

