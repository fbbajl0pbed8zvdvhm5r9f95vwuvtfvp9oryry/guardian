package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;

public class WoodButtonBlock extends AbstractButtonBlock {
    protected WoodButtonBlock(int var1) {
        super(var1, true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Block.PLANKS.getSideTexture(1);
    }
}

