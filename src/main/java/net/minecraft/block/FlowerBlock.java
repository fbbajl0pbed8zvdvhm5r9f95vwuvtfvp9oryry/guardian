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

public class FlowerBlock extends PlantBlock {
    private static final List RED_MODEL_VARIANTS = Lists.newArrayList(
        "rose", "orchid", "allium", "houstonia", "tulip_red", "tulip_orange", "tulip_white", "tulip_pink", "daisy"
    );
    private static final List YELLOW_MODEL_VARIANTS = Lists.newArrayList("dandelion");
    private static final String[][] SPRITES = new String[][]{
        {"flower_dandelion"},
        {
                "flower_rose",
                "flower_blue_orchid",
                "flower_allium",
                "flower_houstonia",
                "flower_tulip_red",
                "flower_tulip_orange",
                "flower_tulip_white",
                "flower_tulip_pink",
                "flower_oxeye_daisy"
        }
    };
    public static final String[] RED_TYPES = new String[]{
        "poppy", "blueOrchid", "allium", "houstonia", "tulipRed", "tulipOrange", "tulipWhite", "tulipPink", "oxeyeDaisy"
    };
    public static final String[] YELLOW_TYPES = new String[]{"dandelion"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;
    private int group;

    protected FlowerBlock(int var1) {
        super(Material.PLANT);
        this.group = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 >= this.sprites.length) {
            var2 = 0;
        }

        return this.sprites[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return this.group == 1 ? RED_MODEL_VARIANTS : YELLOW_MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[SPRITES[this.group].length];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            this.sprites[var2] = var1.registerSprite(SPRITES[this.group][var2]);
        }
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    public static FlowerBlock getFlower(String var0) {
        for (String var4 : YELLOW_TYPES) {
            if (var4.equals(var0)) {
                return Blocks.YELLOW_FLOWER;
            }
        }

        for (String var8 : RED_TYPES) {
            if (var8.equals(var0)) {
                return Blocks.RED_FLOWER;
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < this.sprites.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    public static int getFlowerVariant(String var0) {
        for (int var1 = 0; var1 < YELLOW_TYPES.length; var1++) {
            if (YELLOW_TYPES[var1].equals(var0)) {
                return var1;
            }
        }

        for (int var2 = 0; var2 < RED_TYPES.length; var2++) {
            if (RED_TYPES[var2].equals(var0)) {
                return var2;
            }
        }

        return 0;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

