package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public abstract class FlowerBlock extends PlantBlock {
    private static final List RED_MODEL_VARIANTS = Lists.newArrayList(
        "poppy", "orchid", "allium", "houstonia", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "daisy"
    );
    private static final List YELLOW_MODEL_VARIANTS = Lists.newArrayList("dandelion");
    protected EnumProperty type;

    protected FlowerBlock() {
        super(Material.PLANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        ArrayList var2 = Lists.newArrayList();
        if (this == Blocks.RED_FLOWER) {
            for (String var4 : RED_MODEL_VARIANTS) {
                var2.add(var4);
            }
        }

        if (this == Blocks.YELLOW_FLOWER) {
            for (String var6 : YELLOW_MODEL_VARIANTS) {
                var2.add(var6);
            }
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return this.getFlowerGroup() == FlowerBlock__Group.RED ? RED_MODEL_VARIANTS : YELLOW_MODEL_VARIANTS;
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((FlowerBlock__Type)var1.get(this.getTypeProperty())).getId();
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(this.getTypeProperty(), FlowerBlock__Type.byId(this.getFlowerGroup(), var3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (FlowerBlock__Type var7 : FlowerBlock__Type.byGroup(this.getFlowerGroup())) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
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

