package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public abstract class FlowerBlock extends PlantBlock {
    protected EnumProperty type;

    protected FlowerBlock() {
        super(Material.PLANT);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(this.getTypeProperty(), this.getFlowerGroup() == FlowerBlock__Group.RED ? FlowerBlock__Type.POPPY : FlowerBlock__Type.DANDELION);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((FlowerBlock__Type)var1.get(this.getTypeProperty())).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (FlowerBlock__Type var7 : FlowerBlock__Type.byGroup(this.getFlowerGroup())) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(this.getTypeProperty(), FlowerBlock__Type.byId(this.getFlowerGroup(), var1));
    }

    public abstract FlowerBlock__Group getFlowerGroup();

    public Property getTypeProperty() {
        if (this.type == null) {
            this.type = EnumProperty.of("type", FlowerBlock__Type.class, new FlowerBlock__13677730(this));
        }

        return this.type;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((FlowerBlock__Type)var1.get(this.getTypeProperty())).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, this.getTypeProperty());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Block__OffsetType getOffsetType() {
        return Block__OffsetType.XZ;
    }
}

