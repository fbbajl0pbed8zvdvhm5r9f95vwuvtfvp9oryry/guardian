package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.WorldView;

public class HayBlock extends AxisBlock {
    public HayBlock() {
        super(Material.GRASS);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Sprite getSideSprite(int var1) {
        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(AXIS, getAxis(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return getMetadata((Direction__Axis)var1.get(AXIS));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AXIS);
    }
}

