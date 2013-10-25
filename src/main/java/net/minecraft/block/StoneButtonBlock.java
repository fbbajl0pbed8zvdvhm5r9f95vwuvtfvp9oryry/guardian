package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;

public class StoneButtonBlock extends AbstractButtonBlock {
    protected StoneButtonBlock() {
        super(false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Blocks.STONE.getSideTexture(1);
    }
}

