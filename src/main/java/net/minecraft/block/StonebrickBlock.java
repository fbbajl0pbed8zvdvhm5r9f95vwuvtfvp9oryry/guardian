package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

public class StonebrickBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("normal", "mossy", "cracked", "chiseled");
    public static final String[] VARIANTS = new String[]{"default", "mossy", "cracked", "chiseled"};
    public static final String[] SPRITE_NAMES = new String[]{null, "mossy", "cracked", "carved"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    public StonebrickBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 < 0 || var2 >= SPRITE_NAMES.length) {
            var2 = 0;
        }

        return this.sprites[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            String var3 = this.getSpriteName();
            if (SPRITE_NAMES[var2] != null) {
                var3 = var3 + "_" + SPRITE_NAMES[var2];
            }

            this.sprites[var2] = var1.registerSprite(var3);
        }
    }
}

