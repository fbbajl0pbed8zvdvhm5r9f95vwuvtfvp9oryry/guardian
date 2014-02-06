package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MushroomBlock extends Block {
    private static final String[] SPRITE_NAMES = new String[]{"skin_brown", "skin_red"};
    private final int variant;
    @Environment(EnvType.CLIENT)
    private Sprite[] skinSprites;
    @Environment(EnvType.CLIENT)
    private Sprite skinStemSprite;
    @Environment(EnvType.CLIENT)
    private Sprite insideSprite;

    public MushroomBlock(Material var1, int var2) {
        super(var1);
        this.variant = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 == 10 && !var1.getAxis().isVertical()) {
            return this.skinStemSprite;
        } else if (var2 >= 1 && var2 <= 9 && var1 == Direction.UP) {
            return this.skinSprites[this.variant];
        } else if (var2 >= 1 && var2 <= 3 && var1 == Direction.NORTH) {
            return this.skinSprites[this.variant];
        } else if (var2 >= 7 && var2 <= 9 && var1 == Direction.SOUTH) {
            return this.skinSprites[this.variant];
        } else if ((var2 == 1 || var2 == 4 || var2 == 7) && var1 == Direction.WEST) {
            return this.skinSprites[this.variant];
        } else if ((var2 == 3 || var2 == 6 || var2 == 9) && var1 == Direction.EAST) {
            return this.skinSprites[this.variant];
        } else if (var2 == 14) {
            return this.skinSprites[this.variant];
        } else {
            return var2 == 15 ? this.skinStemSprite : this.insideSprite;
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        int var2 = var1.nextInt(10) - 7;
        if (var2 < 0) {
            var2 = 0;
        }

        return var2;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byId(Block.getId(Blocks.BROWN_MUSHROOM) + this.variant);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byId(Block.getId(Blocks.BROWN_MUSHROOM) + this.variant);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.skinSprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.skinSprites.length; var2++) {
            this.skinSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + SPRITE_NAMES[var2]);
        }

        this.insideSprite = var1.registerSprite(this.getSpriteName() + "_" + "inside");
        this.skinStemSprite = var1.registerSprite(this.getSpriteName() + "_" + "skin_stem");
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

