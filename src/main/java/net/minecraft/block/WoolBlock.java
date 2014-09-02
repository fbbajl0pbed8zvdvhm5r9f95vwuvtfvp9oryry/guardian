package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.DyeColor;

public class WoolBlock extends Block {
    public static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    public WoolBlock(Material var1) {
        super(var1);
        this.setDefaultState(this.stateManager.getDefaultState().with(COLOR, DyeColor.WHITE));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (DyeColor var7 : DyeColor.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getMaterialColor();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(COLOR, DyeColor.byId(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, COLOR);
    }
}

