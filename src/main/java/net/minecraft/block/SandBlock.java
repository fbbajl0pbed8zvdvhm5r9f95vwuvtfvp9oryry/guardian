package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class SandBlock extends FallingBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("sand", "red_sand");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", SandBlock__Variant.class);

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
        return ((SandBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((SandBlock__Variant)var1.get(VARIANT)).getColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (SandBlock__Variant var7 : SandBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(VARIANT, SandBlock__Variant.byId(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((SandBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

