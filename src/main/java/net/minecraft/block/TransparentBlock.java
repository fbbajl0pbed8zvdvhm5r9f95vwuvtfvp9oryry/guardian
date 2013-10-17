package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.util.math.Directions;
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
        Block var6 = var1.getBlock(var2, var3, var4);
        if (this == Blocks.GLASS || this == Blocks.STAINED_GLASS) {
            if (var1.getBlockMetadata(var2, var3, var4)
                != var1.getBlockMetadata(var2 - Directions.X_OFFSET[var5], var3 - Directions.Y_OFFSET[var5], var4 - Directions.Z_OFFSET[var5])) {
                return true;
            }

            if (var6 == this) {
                return false;
            }
        }

        return !this.culling && var6 == this ? false : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.spriteName);
    }
}

