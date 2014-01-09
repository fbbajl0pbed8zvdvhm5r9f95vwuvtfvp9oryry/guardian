package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        Block var4 = var1.getBlock(var2);
        if (this == Blocks.GLASS || this == Blocks.STAINED_GLASS) {
            if (var1.getBlockMetadata(var2) != var1.getBlockMetadata(var2.offset(var3.getOpposite()))) {
                return true;
            }

            if (var4 == this) {
                return false;
            }
        }

        return !this.culling && var4 == this ? false : super.shouldRenderFace(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.spriteName);
    }
}

