package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;

public class StoneButtonBlock extends ButtonBlock {
    protected StoneButtonBlock() {
        super(false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return Blocks.STONE.getSprite(1);
    }
}

