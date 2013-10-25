package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Texture;

public class class_1584 extends BlockItem {
    private Block blockItem;

    public class_1584(Block var1, Block var2) {
        super(var1);
        this.blockItem = var2;
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return this.blockItem.getTexture(2, var1);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }
}

