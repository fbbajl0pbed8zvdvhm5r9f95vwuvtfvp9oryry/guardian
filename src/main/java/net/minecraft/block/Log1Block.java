package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2197;
import net.minecraft.class_2202;
import net.minecraft.class_4650;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public class Log1Block extends LogBlock {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2202.class, new class_4650());

    public Log1Block() {
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2202.OAK).with(LOG_AXIS, class_2197.Y));
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        class_2202 var2 = (class_2202)var1.get(VARIANT);
        switch ((class_2197)var1.get(LOG_AXIS)) {
            case X:
            case Z:
            case NONE:
            default:
                switch (var2) {
                    case OAK:
                    default:
                        return class_2202.SPRUCE.method_8844();
                    case SPRUCE:
                        return class_2202.DARK_OAK.method_8844();
                    case BIRCH:
                        return MaterialColor.QUARTZ;
                    case JUNGLE:
                        return class_2202.SPRUCE.method_8844();
                }
            case Y:
                return var2.method_8844();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, class_2202.OAK.method_8842()));
        var3.add(new ItemStack(var1, 1, class_2202.SPRUCE.method_8842()));
        var3.add(new ItemStack(var1, 1, class_2202.BIRCH.method_8842()));
        var3.add(new ItemStack(var1, 1, class_2202.JUNGLE.method_8842()));
    }

    @Override
    public BlockState stateFromData(int var1) {
        BlockState var2 = this.getDefaultState().with(VARIANT, class_2202.method_8843((var1 & 3) % 4));
        switch (var1 & 12) {
            case 0:
                var2 = var2.with(LOG_AXIS, class_2197.Y);
                break;
            case 4:
                var2 = var2.with(LOG_AXIS, class_2197.X);
                break;
            case 8:
                var2 = var2.with(LOG_AXIS, class_2197.Z);
                break;
            default:
                var2 = var2.with(LOG_AXIS, class_2197.NONE);
        }

        return var2;
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((class_2202)var1.get(VARIANT)).method_8842();
        switch ((class_2197)var1.get(LOG_AXIS)) {
            case X:
                var2 |= 4;
                break;
            case Z:
                var2 |= 8;
                break;
            case NONE:
                var2 |= 12;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT, LOG_AXIS);
    }

    @Override
    protected ItemStack createStackFromBlock(BlockState var1) {
        return new ItemStack(Item.fromBlock(this), 1, ((class_2202)var1.get(VARIANT)).method_8842());
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2202)var1.get(VARIANT)).method_8842();
    }
}

