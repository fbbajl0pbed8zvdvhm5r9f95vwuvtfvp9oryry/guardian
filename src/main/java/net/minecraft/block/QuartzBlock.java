package net.minecraft.block;

import com.google.common.collect.Lists;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class QuartzBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("upright", "side_n", "side_e");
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
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 != 2 && var2 != 3 && var2 != 4) {
            if (var2 != 1 || var1 != Direction.UP && var1 != Direction.DOWN) {
                if (var1 == Direction.UP) {
                    return this.topSprite;
                }

                if (var1 == Direction.DOWN) {
                    return this.bottomSprite;
                }

                if (var2 < 0 || var2 >= this.sideSprites.length) {
                    var2 = 0;
                }

                return this.sideSprites[var2];
            } else {
                return this.chiseledTopSprite;
            }
        } else {
            return var1 != Direction.UP && var1 != Direction.DOWN ? this.sideSprites[var2] : this.linesTopSprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        if (var7 == 2) {
            switch (var3) {
                case NORTH:
                case SOUTH:
                    var7 = 4;
                    break;
                case EAST:
                case WEST:
                    var7 = 3;
                    break;
                case UP:
                case DOWN:
                    var7 = 2;
            }
        }

        return var7;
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

