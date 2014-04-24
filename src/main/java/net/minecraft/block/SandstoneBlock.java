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

public class SandstoneBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("normal", "chiseled", "smooth");
    private static final EnumProperty TYPE = EnumProperty.of("type", SandstoneBlock__Type.class);
    @Environment(EnvType.CLIENT)
    private Sprite[] sideSprites;
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite bottomSprite;

    public SandstoneBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        SandstoneBlock__Type var3 = SandstoneBlock__Type.byId(var2);
        if (var1 != Direction.UP && (var1 != Direction.DOWN || var3 != SandstoneBlock__Type.CHISELED && var3 != SandstoneBlock__Type.SMOOTH)) {
            if (var1 == Direction.DOWN) {
                return this.bottomSprite;
            }

            if (var2 < 0 || var2 >= this.sideSprites.length) {
                var2 = 0;
            }

            return this.sideSprites[var2];
        } else {
            return this.topSprite;
        }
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
        for (SandstoneBlock__Type var7 : SandstoneBlock__Type.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sideSprites = new Sprite[SandstoneBlock__Type.values().length];

        for (int var2 = 0; var2 < this.sideSprites.length; var2++) {
            this.sideSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + SandstoneBlock__Type.byId(var2).getKey());
        }

        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.bottomSprite = var1.registerSprite(this.getSpriteName() + "_bottom");
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TYPE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(TYPE, SandstoneBlock__Type.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((SandstoneBlock__Type)var1.get(TYPE)).getId();
    }
}

