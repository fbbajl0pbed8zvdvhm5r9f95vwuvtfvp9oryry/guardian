package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;

public class WoodenButtonBlock extends ButtonBlock {
    protected WoodenButtonBlock(int var1) {
        super(var1, true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return Block.PLANKS.getSprite(1);
    }
}

