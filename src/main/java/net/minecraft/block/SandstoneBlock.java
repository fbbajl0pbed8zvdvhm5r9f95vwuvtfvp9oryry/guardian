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

public class SandstoneBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("normal", "chiseled", "smooth");
    public static final String[] VARIANTS = new String[]{"default", "chiseled", "smooth"};
    private static final String[] SPRITE_NAMES = new String[]{"normal", "carved", "smooth"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sideSprites;
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite bottomSprite;

    public SandstoneBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 != Direction.UP && (var1 != Direction.DOWN || var2 != 1 && var2 != 2)) {
            if (var1 == Direction.DOWN) {
                return this.bottomSprite;
            }

            if (var2 < 0 || var2 >= this.sideSprites.length) {
                var2 = 0;
            }

            return this.sideSprites[var2];
        } else {
            return this.topSprite;
        }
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
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sideSprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.sideSprites.length; var2++) {
            this.sideSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + SPRITE_NAMES[var2]);
        }

        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.bottomSprite = var1.registerSprite(this.getSpriteName() + "_bottom");
    }
}

