package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2210;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public class SandBlock extends FallingBlock {
    public static final EnumProperty sandType = EnumProperty.of("variant", class_2210.class);

    public SandBlock() {
        this.setDefaultState(this.stateManager.getDefaultState().with(sandType, class_2210.SAND));
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2210)var1.get(sandType)).method_8888();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2210 var7 : class_2210.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8888()));
        }
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((class_2210)var1.get(sandType)).method_8890();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(sandType, class_2210.method_8889(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2210)var1.get(sandType)).method_8888();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, sandType);
    }
}

