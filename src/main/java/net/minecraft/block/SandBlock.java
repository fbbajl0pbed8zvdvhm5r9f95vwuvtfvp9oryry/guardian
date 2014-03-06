package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

public class SandBlock extends FallingBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("normal", "red");
    public static final String[] VARIANTS = new String[]{"default", "red"};
    @Environment(EnvType.CLIENT)
    private static Sprite sandSprite;
    @Environment(EnvType.CLIENT)
    private static Sprite redSandSprite;

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var2 == 1 ? redSandSprite : sandSprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        sandSprite = var1.registerSprite("sand");
        redSandSprite = var1.registerSprite("red_sand");
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Override
    public MapColor getMapColor(int var1) {
        return var1 == 1 ? MapColor.DIRT : MapColor.SAND;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

