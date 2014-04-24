package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public abstract class FlowerBlock extends PlantBlock {
    private static final List RED_MODEL_VARIANTS = Lists.newArrayList(
        "rose", "orchid", "allium", "houstonia", "tulip_red", "tulip_orange", "tulip_white", "tulip_pink", "daisy"
    );
    private static final List YELLOW_MODEL_VARIANTS = Lists.newArrayList("dandelion");
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;
    protected EnumProperty type;

    protected FlowerBlock() {
        super(Material.PLANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 >= this.sprites.length) {
            var2 = 0;
        }

        return this.sprites[var2];
    }

    @Override
    public List getModelVariants() {
        return this.getFlowerGroup() == FlowerBlock__Group.RED ? RED_MODEL_VARIANTS : YELLOW_MODEL_VARIANTS;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[FlowerBlock__Type.byGroup(this.getFlowerGroup()).length];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            this.sprites[var2] = var1.registerSprite(FlowerBlock__Type.byId(this.getFlowerGroup(), var2).getKey());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (FlowerBlock__Type var7 : FlowerBlock__Type.byGroup(this.getFlowerGroup())) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    public abstract FlowerBlock__Group getFlowerGroup();

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(this.getTypeProperty(), FlowerBlock__Type.byId(this.getFlowerGroup(), var3));
        return this.stateDefinition().get(var4);
    }

    public Property getTypeProperty() {
        if (this.type == null) {
            this.type = EnumProperty.of("type", FlowerBlock__Type.class, new FlowerBlock__13677730(this));
        }

        return this.type;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, this.getTypeProperty());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((FlowerBlock__Type)var1.get(this.getTypeProperty())).getId();
    }
}

