package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2177;
import net.minecraft.class_2185;
import net.minecraft.class_2186;
import net.minecraft.class_4630;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;

public abstract class FlowerBlock extends PlantBlock {
    protected EnumProperty flowerProperties;

    protected FlowerBlock() {
        super(Material.PLANT);
        this.setDefaultState(
            this.stateManager
                .getDefaultState()
                .with(this.getFlowerProperties(), this.method_8780() == class_2186.RED ? class_2185.POPPY : class_2185.DANDELION)
        );
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2185)var1.get(this.getFlowerProperties())).method_8786();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2185 var7 : class_2185.method_8784(this.method_8780())) {
            var3.add(new ItemStack(var1, 1, var7.method_8786()));
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(this.getFlowerProperties(), class_2185.method_8785(this.method_8780(), var1));
    }

    public abstract class_2186 method_8780();

    public Property getFlowerProperties() {
        if (this.flowerProperties == null) {
            this.flowerProperties = EnumProperty.of("type", class_2185.class, new class_4630(this));
        }

        return this.flowerProperties;
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2185)var1.get(this.getFlowerProperties())).method_8786();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, this.getFlowerProperties());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public class_2177 method_8634() {
        return class_2177.XZ;
    }
}

