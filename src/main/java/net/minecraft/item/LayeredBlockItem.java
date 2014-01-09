package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.util.math.Direction;

public class LayeredBlockItem extends BlockItem {
    private Block spriteProvider;

    public LayeredBlockItem(Block var1, Block var2) {
        super(var1);
        this.spriteProvider = var2;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.spriteProvider.getSprite(Direction.NORTH, var1);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }
}

