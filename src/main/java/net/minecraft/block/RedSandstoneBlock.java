package net.minecraft.block;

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

public class RedSandstoneBlock extends Block {
    public static final EnumProperty TYPE = EnumProperty.of("type", RedSandstoneBlock__Type.class);

    public RedSandstoneBlock() {
        super(Material.STONE, SandBlock__Variant.RED_SAND.getColor());
        this.setDefaultState(this.stateDefinition.any().set(TYPE, RedSandstoneBlock__Type.DEFAULT));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((RedSandstoneBlock__Type)var1.get(TYPE)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (RedSandstoneBlock__Type var7 : RedSandstoneBlock__Type.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(TYPE, RedSandstoneBlock__Type.byId(var1));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((RedSandstoneBlock__Type)var1.get(TYPE)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TYPE);
    }
}

