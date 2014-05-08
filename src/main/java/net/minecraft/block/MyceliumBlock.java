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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MyceliumBlock extends Block {
    private static final BooleanProperty SNOWY = BooleanProperty.of("snowy");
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
        this.sideSnowedSprite = var1.registerSprite("grass_side_snowed");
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
                        var1.setBlock(var5, this);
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
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        super.randomDisplayTick(var1, var2, var3);
        if (var3.nextInt(10) == 0) {
            var1.addParticle(ParticleType.TOWN_AURA, var2.getX() + var3.nextFloat(), var2.getY() + 1.1F, var2.getZ() + var3.nextFloat(), 0.0, 0.0, 0.0);
        }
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

