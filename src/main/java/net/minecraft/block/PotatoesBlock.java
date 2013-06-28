package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class PotatoesBlock extends CropBlock {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5577;

    public PotatoesBlock(int var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 < 7) {
            if (var2 == 6) {
                var2 = 5;
            }

            return this.field_5577[var2 >> 1];
        } else {
            return this.field_5577[3];
        }
    }

    @Override
    protected int method_4164() {
        return Item.POTATO.id;
    }

    @Override
    protected int method_4165() {
        return Item.POTATO.id;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, var7);
        if (!var1.isClient) {
            if (var5 >= 7 && var1.random.nextInt(50) == 0) {
                this.method_422(var1, var2, var3, var4, new ItemStack(Item.POISONOUS_POTATO));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5577 = new Texture[4];

        for (int var2 = 0; var2 < this.field_5577.length; var2++) {
            this.field_5577[var2] = var1.registerTexture(this.getTextureName() + "_stage_" + var2);
        }
    }
}

