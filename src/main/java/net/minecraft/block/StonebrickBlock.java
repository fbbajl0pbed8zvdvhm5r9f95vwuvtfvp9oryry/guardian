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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class StonebrickBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("normal", "mossy", "cracked", "chiseled");
    private static final EnumProperty VARIANT = EnumProperty.of("variant", StonebrickBlock__Variant.class);
    public static final int DEFAULT_ID = StonebrickBlock__Variant.DEFAULT.getId();
    public static final int MOSSY_ID = StonebrickBlock__Variant.MOSSY.getId();
    public static final int CRACKED_ID = StonebrickBlock__Variant.CRACKED.getId();
    public static final int CHISELED_ID = StonebrickBlock__Variant.CHISELED.getId();
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    public StonebrickBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 < 0 || var2 >= this.sprites.length) {
            var2 = 0;
        }

        return this.sprites[var2];
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (StonebrickBlock__Variant var7 : StonebrickBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[StonebrickBlock__Variant.values().length];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            String var3 = this.getSpriteName();
            String var4 = StonebrickBlock__Variant.byId(var2).getKey();
            if (var4 != null) {
                var3 = var3 + "_" + var4;
            }

            this.sprites[var2] = var1.registerSprite(var3);
        }
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(VARIANT, StonebrickBlock__Variant.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((StonebrickBlock__Variant)var1.get(VARIANT)).getId();
    }
}

