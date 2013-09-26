package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GrassBlock extends Block implements Fertilizable {
    private static final Logger LOGGER = LogManager.getLogger();
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite sideSnowedSprite;
    @Environment(EnvType.CLIENT)
    private Sprite sideOverlaySprite;

    protected GrassBlock() {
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
        this.sideSnowedSprite = var1.registerSprite(this.getSpriteName() + "_side_snowed");
        this.sideOverlaySprite = var1.registerSprite(this.getSpriteName() + "_side_overlay");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return GrassColors.getColor(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return this.getColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        int var5 = 0;
        int var6 = 0;
        int var7 = 0;

        for (int var8 = -1; var8 <= 1; var8++) {
            for (int var9 = -1; var9 <= 1; var9++) {
                int var10 = var1.getBiome(var2 + var9, var4 + var8).getGrassColor(var2 + var9, var3, var4 + var8);
                var5 += (var10 & 0xFF0000) >> 16;
                var6 += (var10 & 0xFF00) >> 8;
                var7 += var10 & 0xFF;
            }
        }

        return (var5 / 9 & 0xFF) << 16 | (var6 / 9 & 0xFF) << 8 | var7 / 9 & 0xFF;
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
                        var1.setBlock(var7, var8, var9, Blocks.GRASS);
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
    public static Sprite getSideOverlaySprite() {
        return Blocks.GRASS.sideOverlaySprite;
    }

    @Override
    public boolean canGrow(World var1, int var2, int var3, int var4, boolean var5) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, int var3, int var4, int var5) {
        label38:
        for (int var6 = 0; var6 < 128; var6++) {
            int var7 = var3;
            int var8 = var4 + 1;
            int var9 = var5;

            for (int var10 = 0; var10 < var6 / 16; var10++) {
                var7 += var2.nextInt(3) - 1;
                var8 += (var2.nextInt(3) - 1) * var2.nextInt(3) / 2;
                var9 += var2.nextInt(3) - 1;
                if (var1.getBlock(var7, var8 - 1, var9) != Blocks.GRASS || var1.getBlock(var7, var8, var9).isSolid()) {
                    continue label38;
                }
            }

            if (var1.getBlock(var7, var8, var9).material == Material.AIR) {
                if (var2.nextInt(8) != 0) {
                    if (Blocks.TALLGRASS.canSurvive(var1, var7, var8, var9)) {
                        var1.setBlockWithMetadata(var7, var8, var9, Blocks.TALLGRASS, 1, 3);
                    }
                } else {
                    String var13 = var1.getBiome(var7, var9).getRandomFlower(var2, var7, var8, var9);
                    LOGGER.debug("Flower in " + var1.getBiome(var7, var9).name + ": " + var13);
                    FlowerBlock var11 = FlowerBlock.getFlower(var13);
                    if (var11 != null && var11.canSurvive(var1, var7, var8, var9)) {
                        int var12 = FlowerBlock.getFlowerVariant(var13);
                        var1.setBlockWithMetadata(var7, var8, var9, var11, var12, 3);
                    }
                }
            }
        }
    }
}

