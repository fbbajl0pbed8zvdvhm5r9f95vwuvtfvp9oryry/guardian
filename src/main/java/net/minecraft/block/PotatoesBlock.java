package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class PotatoesBlock extends WheatBlock {
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    public PotatoesBlock(int var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var2 < 7) {
            if (var2 == 6) {
                var2 = 5;
            }

            return this.sprites[var2 >> 1];
        } else {
            return this.sprites[3];
        }
    }

    @Override
    protected int getSeedItem() {
        return Item.POTATO.id;
    }

    @Override
    protected int getPlantItem() {
        return Item.POTATO.id;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.dropItems(var1, var2, var3, var4, var5, var6, var7);
        if (!var1.isMultiplayer) {
            if (var5 >= 7 && var1.random.nextInt(50) == 0) {
                this.dropItem(var1, var2, var3, var4, new ItemStack(Item.POISONOUS_POTATO));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[4];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            this.sprites[var2] = var1.registerSprite(this.getSpriteName() + "_stage_" + var2);
        }
    }
}

