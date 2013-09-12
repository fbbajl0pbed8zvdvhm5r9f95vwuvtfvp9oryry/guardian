package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.world.WorldView;

public class TransparentBlock extends Block {
    private boolean culling;
    private String spriteName;

    protected TransparentBlock(String var1, Material var2, boolean var3) {
        super(var2);
        this.culling = var3;
        this.spriteName = var1;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return !this.culling && var1.getBlock(var2, var3, var4) == this ? false : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.spriteName);
    }
}

