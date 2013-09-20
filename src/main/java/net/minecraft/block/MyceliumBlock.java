package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MyceliumBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite sideSnowedSprite;

    protected MyceliumBlock() {
        super(Material.GRASS);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.topSprite;
        } else {
            return var1 == 0 ? Blocks.DIRT.getSprite(var1) : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.topSprite;
        }

        if (var5 == 0) {
            return Blocks.DIRT.getSprite(var5);
        }

        Material var6 = var1.getBlock(var2, var3 + 1, var4).getMaterial();
        return var6 != Material.SNOW_LAYER && var6 != Material.SNOW ? this.sprite : this.sideSnowedSprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.sideSnowedSprite = var1.registerSprite("grass_side_snowed");
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            if (var1.getRawBrightness(var2, var3 + 1, var4) < 4 && var1.getBlock(var2, var3 + 1, var4).getOpacity() > 2) {
                var1.setBlock(var2, var3, var4, Blocks.DIRT);
            } else if (var1.getRawBrightness(var2, var3 + 1, var4) >= 9) {
                for (int var6 = 0; var6 < 4; var6++) {
                    int var7 = var2 + var5.nextInt(3) - 1;
                    int var8 = var3 + var5.nextInt(5) - 3;
                    int var9 = var4 + var5.nextInt(3) - 1;
                    Block var10 = var1.getBlock(var7, var8 + 1, var9);
                    if (var1.getBlock(var7, var8, var9) == Blocks.DIRT
                        && var1.getBlockMetadata(var7, var8, var9) == 0
                        && var1.getRawBrightness(var7, var8 + 1, var9) >= 4
                        && var10.getOpacity() <= 2) {
                        var1.setBlock(var7, var8, var9, this);
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        super.randomDisplayTick(var1, var2, var3, var4, var5);
        if (var5.nextInt(10) == 0) {
            var1.addParticle("townaura", var2 + var5.nextFloat(), var3 + 1.1F, var4 + var5.nextFloat(), 0.0, 0.0, 0.0);
        }
    }
}

