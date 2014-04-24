package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GrassBlock extends Block implements Fertilizable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final BooleanProperty SNOWY = BooleanProperty.of("snowy");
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
    public boolean hasColor(Direction var1) {
        return var1 == Direction.UP;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.topSprite;
        } else {
            return var1 == Direction.DOWN ? Blocks.DIRT.getSprite(var1) : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, BlockPos var2, Direction var3) {
        if (var3 == Direction.UP) {
            return this.topSprite;
        }

        if (var3 == Direction.DOWN) {
            return Blocks.DIRT.getSprite(var3);
        }

        Material var4 = var1.getBlock(var2.up()).getMaterial();
        return var4 != Material.SNOW_LAYER && var4 != Material.SNOW ? this.sprite : this.sideSnowedSprite;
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
    public int getColor(WorldView var1, BlockPos var2) {
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
                int var8 = var1.getBiome(var2.add(var7, 0, var6)).getGrassColor(var2.add(var7, 0, var6));
                var3 += (var8 & 0xFF0000) >> 16;
                var4 += (var8 & 0xFF00) >> 8;
                var5 += var8 & 0xFF;
            }
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            if (var1.getRawBrightness(var2.up()) < 4 && var1.getBlock(var2.up()).getOpacity() > 2) {
                var1.setBlock(var2, Blocks.DIRT);
            } else if (var1.getRawBrightness(var2.up()) >= 9) {
                for (int var4 = 0; var4 < 4; var4++) {
                    BlockPos var5 = var2.add(var3.nextInt(3) - 1, var3.nextInt(5) - 3, var3.nextInt(3) - 1);
                    Block var6 = var1.getBlock(var5.up());
                    if (var1.getBlock(var5) == Blocks.DIRT
                        && var1.getBlockMetadata(var5) == 0
                        && var1.getRawBrightness(var5.up()) >= 4
                        && var6.getOpacity() <= 2) {
                        var1.setBlock(var5, Blocks.GRASS);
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
    public Sprite getModelSprite(WorldView var1, BlockPos var2, Direction var3) {
        if (var3.getAxis().isHorizontal()) {
            Material var4 = var1.getBlock(var2.up()).getMaterial();
            if (var4 != Material.SNOW_LAYER && var4 != Material.SNOW) {
                return this.sideOverlaySprite;
            }
        }

        return null;
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        label38:
        for (int var4 = 0; var4 < 128; var4++) {
            BlockPos var5 = var3.up();

            for (int var6 = 0; var6 < var4 / 16; var6++) {
                var5 = var5.add(var2.nextInt(3) - 1, (var2.nextInt(3) - 1) * var2.nextInt(3) / 2, var2.nextInt(3) - 1);
                if (var1.getBlock(var5.down()) != Blocks.GRASS || var1.getBlock(var5).isSolid()) {
                    continue label38;
                }
            }

            if (var1.getBlock(var5).material == Material.AIR) {
                if (var2.nextInt(8) != 0) {
                    if (Blocks.TALLGRASS.canSurvive(var1, var5)) {
                        var1.setBlockWithMetadata(var5, Blocks.TALLGRASS, TallPlantBlock__Type.GRASS.getId(), 3);
                    }
                } else {
                    FlowerBlock__Type var8 = var1.getBiome(var5).getRandomFlower(var2, var5);
                    LOGGER.debug("Flower in " + var1.getBiome(var5).name + ": " + var8);
                    FlowerBlock var7 = var8.getGroup().getBlock();
                    if (var7 != null && var7.canSurvive(var1, var5)) {
                        var1.setBlockWithMetadata(var5, var7, var8.getId(), 3);
                    }
                }
            }
        }
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        Material var5 = var1.getBlock(var2.up()).getMaterial();
        var4.put(SNOWY, var5 == Material.SNOW_LAYER || var5 == Material.SNOW);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SNOWY);
    }
}

