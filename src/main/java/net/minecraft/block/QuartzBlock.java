package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

public class QuartzBlock extends Block {
    public static final String[] VARIANTS = new String[]{"default", "chiseled", "lines"};
    private static final String[] SPRITE_NAMES = new String[]{"quartzblock_side", "quartzblock_chiseled", "quartzblock_lines"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sideSprites;
    @Environment(EnvType.CLIENT)
    private Sprite chiseledTopSprite;
    @Environment(EnvType.CLIENT)
    private Sprite linesTopSprite;
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite bottomSprite;

    public QuartzBlock(int var1) {
        super(var1, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 != 1 && (var1 != 0 || var2 != 1 && var2 != 2)) {
            if (var1 == 0) {
                return this.bottomSprite;
            }

            if (var2 < 0 || var2 >= this.sideSprites.length) {
                var2 = 0;
            }

            return this.sideSprites[var2];
        } else if (var2 == 1) {
            return this.chiseledTopSprite;
        } else {
            return var2 == 2 ? this.linesTopSprite : this.topSprite;
        }
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sideSprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.sideSprites.length; var2++) {
            this.sideSprites[var2] = var1.registerSprite(SPRITE_NAMES[var2]);
        }

        this.topSprite = var1.registerSprite("quartzblock_top");
        this.chiseledTopSprite = var1.registerSprite("quartzblock_chiseled_top");
        this.linesTopSprite = var1.registerSprite("quartzblock_lines_top");
        this.bottomSprite = var1.registerSprite("quartzblock_bottom");
    }
}

