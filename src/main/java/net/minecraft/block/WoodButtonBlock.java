package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;

public class WoodButtonBlock extends AbstractButtonBlock {
    protected WoodButtonBlock() {
        super(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Blocks.PLANKS.getSideTexture(1);
    }
}

