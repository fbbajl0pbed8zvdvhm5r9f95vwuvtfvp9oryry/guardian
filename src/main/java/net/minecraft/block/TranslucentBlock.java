package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.WorldView;

public class TranslucentBlock extends Block {
    protected boolean culling;

    protected TranslucentBlock(Material var1, boolean var2) {
        super(var1);
        this.culling = var2;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        Block var6 = var1.getBlock(var2, var3, var4);
        return !this.culling && var6 == this ? false : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }
}

