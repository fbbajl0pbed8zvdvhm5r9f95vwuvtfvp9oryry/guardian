package net.minecraft.block;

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

public class SandBlock extends FallingBlock {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", SandBlock__Variant.class);

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(VARIANT, SandBlock__Variant.SAND);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((SandBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (SandBlock__Variant var7 : SandBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((SandBlock__Variant)var1.get(VARIANT)).getColor();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, SandBlock__Variant.byId(var1));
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

