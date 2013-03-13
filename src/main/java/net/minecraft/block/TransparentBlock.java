package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.world.BlockView;

public class TransparentBlock extends Block {
    private boolean ignoreSimilar;
    private String field_5558;

    protected TransparentBlock(int var1, String var2, Material var3, boolean var4) {
        super(var1, var3);
        this.ignoreSimilar = var4;
        this.field_5558 = var2;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlock(var2, var3, var4);
        return !this.ignoreSimilar && var6 == this.id ? false : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.field_5558);
    }
}

