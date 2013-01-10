package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class NetherWartBlock extends PlantBlock {
    private static final String[] SPRITE_NAMES = new String[]{"netherStalk_0", "netherStalk_1", "netherStalk_2"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    protected NetherWartBlock(int var1) {
        super(var1);
        this.setTicksRandomly(true);
        float var2 = 0.5F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.setCreativeModeTab(null);
    }

    @Override
    protected boolean canBePlacedOn(int var1) {
        return var1 == Block.SOUL_SAND.id;
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return this.canBePlacedOn(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if (var6 < 3 && var5.nextInt(10) == 0) {
            var1.setBlockMetadata(var2, var3, var4, ++var6, 2);
        }

        super.tick(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var2 >= 3) {
            return this.sprites[2];
        } else {
            return var2 > 0 ? this.sprites[1] : this.sprites[0];
        }
    }

    @Override
    public int getRenderType() {
        return 6;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isMultiplayer) {
            int var8 = 1;
            if (var5 >= 3) {
                var8 = 2 + var1.random.nextInt(3);
                if (var7 > 0) {
                    var8 += var1.random.nextInt(var7 + 1);
                }
            }

            for (int var9 = 0; var9 < var8; var9++) {
                this.dropItem(var1, var2, var3, var4, new ItemStack(Item.NETHER_WART));
            }
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return 0;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.NETHER_WART.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            this.sprites[var2] = var1.registerSprite(SPRITE_NAMES[var2]);
        }
    }
}

