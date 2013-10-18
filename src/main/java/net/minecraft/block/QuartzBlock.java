package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class QuartzBlock extends Block {
    public static final String[] VARIANTS = new String[]{"default", "chiseled", "lines"};
    private static final String[] SPRITE_NAMES = new String[]{"side", "chiseled", "lines", null, null};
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

    public QuartzBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var2 != 2 && var2 != 3 && var2 != 4) {
            if (var1 != 1 && (var1 != 0 || var2 != 1)) {
                if (var1 == 0) {
                    return this.bottomSprite;
                }

                if (var2 < 0 || var2 >= this.sideSprites.length) {
                    var2 = 0;
                }

                return this.sideSprites[var2];
            } else {
                return var2 == 1 ? this.chiseledTopSprite : this.topSprite;
            }
        } else if (var2 != 2 || var1 != 1 && var1 != 0) {
            if (var2 != 3 || var1 != 5 && var1 != 4) {
                return var2 != 4 || var1 != 2 && var1 != 3 ? this.sideSprites[var2] : this.linesTopSprite;
            } else {
                return this.linesTopSprite;
            }
        } else {
            return this.linesTopSprite;
        }
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        if (var9 == 2) {
            switch (var5) {
                case 0:
                case 1:
                    var9 = 2;
                    break;
                case 2:
                case 3:
                    var9 = 4;
                    break;
                case 4:
                case 5:
                    var9 = 3;
            }
        }

        return var9;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 != 3 && var1 != 4 ? var1 : 2;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return var1 != 3 && var1 != 4 ? super.getSilkTouchDrop(var1) : new ItemStack(Item.byBlock(this), 1, 2);
    }

    @Override
    public int getRenderType() {
        return 39;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sideSprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.sideSprites.length; var2++) {
            if (SPRITE_NAMES[var2] == null) {
                this.sideSprites[var2] = this.sideSprites[var2 - 1];
            } else {
                this.sideSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + SPRITE_NAMES[var2]);
            }
        }

        this.topSprite = var1.registerSprite(this.getSpriteName() + "_" + "top");
        this.chiseledTopSprite = var1.registerSprite(this.getSpriteName() + "_" + "chiseled_top");
        this.linesTopSprite = var1.registerSprite(this.getSpriteName() + "_" + "lines_top");
        this.bottomSprite = var1.registerSprite(this.getSpriteName() + "_" + "bottom");
    }

    @Override
    public MapColor getMapColor(int var1) {
        return MapColor.QUARTZ;
    }
}

