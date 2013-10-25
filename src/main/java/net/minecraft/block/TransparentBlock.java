package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.util.class_830;
import net.minecraft.world.BlockView;

public class TransparentBlock extends Block {
    private boolean ignoreSimilar;
    private String field_5558;

    protected TransparentBlock(String var1, Material var2, boolean var3) {
        super(var2);
        this.ignoreSimilar = var3;
        this.field_5558 = var1;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        Block var6 = var1.getBlock(var2, var3, var4);
        if (this == Blocks.GLASS || this == Blocks.STAINED_GLASS) {
            if (var1.getBlockData(var2, var3, var4)
                != var1.getBlockData(var2 - class_830.field_3062[var5], var3 - class_830.field_3063[var5], var4 - class_830.field_3064[var5])) {
                return true;
            }

            if (var6 == this) {
                return false;
            }
        }

        return !this.ignoreSimilar && var6 == this ? false : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.field_5558);
    }
}

