package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.world.World;

public class RailBlock extends AbstractRailBlock {
    @Environment(EnvType.CLIENT)
    private Texture turnedTexture;

    protected RailBlock(int var1) {
        super(var1, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return var2 >= 6 ? this.turnedTexture : this.side;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.turnedTexture = var1.registerTexture(this.getTextureName() + "_turned");
    }

    @Override
    protected void method_4737(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var7 > 0 && Block.BLOCKS[var7].emitsRedstonePower() && new class_174(this, var1, var2, var3, var4).method_363() == 3) {
            this.method_4738(var1, var2, var3, var4, false);
        }
    }
}

