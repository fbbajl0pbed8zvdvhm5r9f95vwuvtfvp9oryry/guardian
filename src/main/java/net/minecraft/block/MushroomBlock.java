package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class MushroomBlock extends Block {
    private static final String[] field_5563 = new String[]{"skin_brown", "skin_red"};
    private final int field_285;
    @Environment(EnvType.CLIENT)
    private Texture[] field_5564;
    @Environment(EnvType.CLIENT)
    private Texture field_5565;
    @Environment(EnvType.CLIENT)
    private Texture field_5566;

    public MushroomBlock(Material var1, int var2) {
        super(var1);
        this.field_285 = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 == 10 && var1 > 1) {
            return this.field_5565;
        } else if (var2 >= 1 && var2 <= 9 && var1 == 1) {
            return this.field_5564[this.field_285];
        } else if (var2 >= 1 && var2 <= 3 && var1 == 2) {
            return this.field_5564[this.field_285];
        } else if (var2 >= 7 && var2 <= 9 && var1 == 3) {
            return this.field_5564[this.field_285];
        } else if ((var2 == 1 || var2 == 4 || var2 == 7) && var1 == 4) {
            return this.field_5564[this.field_285];
        } else if ((var2 == 3 || var2 == 6 || var2 == 9) && var1 == 5) {
            return this.field_5564[this.field_285];
        } else if (var2 == 14) {
            return this.field_5564[this.field_285];
        } else {
            return var2 == 15 ? this.field_5565 : this.field_5566;
        }
    }

    @Override
    public int getDropCount(Random var1) {
        int var2 = var1.nextInt(10) - 7;
        if (var2 < 0) {
            var2 = 0;
        }

        return var2;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Item.byRawId(Block.getIdByBlock(Blocks.BROWN_MUSHROOM) + this.field_285);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.byRawId(Block.getIdByBlock(Blocks.BROWN_MUSHROOM) + this.field_285);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5564 = new Texture[field_5563.length];

        for (int var2 = 0; var2 < this.field_5564.length; var2++) {
            this.field_5564[var2] = var1.registerTexture(this.getTextureName() + "_" + field_5563[var2]);
        }

        this.field_5566 = var1.registerTexture(this.getTextureName() + "_" + "inside");
        this.field_5565 = var1.registerTexture(this.getTextureName() + "_" + "skin_stem");
    }
}

