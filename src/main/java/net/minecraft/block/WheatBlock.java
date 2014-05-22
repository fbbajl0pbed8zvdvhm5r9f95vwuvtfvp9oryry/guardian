package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WheatBlock extends PlantBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "growth_stage0", "growth_stage1", "growth_stage2", "growth_stage3", "growth_stage4", "growth_stage5", "growth_stage6", "grown"
    );
    protected static final IntegerProperty AGE = IntegerProperty.of("age", 0, 7);
    @Environment(EnvType.CLIENT)
    private Sprite[] blockSprite;

    protected WheatBlock() {
        this.setTicksRandomly(true);
        float var1 = 0.5F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setCreativeModeTab(null);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.disableStats();
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.FARMLAND;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        super.tick(var1, var2, var3);
        if (var1.getRawBrightness(var2.up()) >= 9) {
            int var4 = var1.getBlockMetadata(var2);
            if (var4 < 7) {
                float var5 = this.getGrowthSpeed(var1, var2);
                if (var3.nextInt((int)(25.0F / var5) + 1) == 0) {
                    var1.setBlockMetadata(var2, ++var4, 2);
                }
            }
        }
    }

    public void growFully(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) + MathHelper.nextInt(var1.random, 2, 5);
        if (var3 > 7) {
            var3 = 7;
        }

        var1.setBlockMetadata(var2, var3, 2);
    }

    private float getGrowthSpeed(World var1, BlockPos var2) {
        float var3 = 1.0F;
        Block var4 = var1.getBlock(var2.north());
        Block var5 = var1.getBlock(var2.south());
        Block var6 = var1.getBlock(var2.west());
        Block var7 = var1.getBlock(var2.east());
        Block var8 = var1.getBlock(var2.west().north());
        Block var9 = var1.getBlock(var2.east().north());
        Block var10 = var1.getBlock(var2.east().south());
        Block var11 = var1.getBlock(var2.west().south());
        boolean var12 = var6 == this || var7 == this;
        boolean var13 = var4 == this || var5 == this;
        boolean var14 = var8 == this || var9 == this || var10 == this || var11 == this;

        for (int var15 = -1; var15 <= 1; var15++) {
            for (int var16 = -1; var16 <= 1; var16++) {
                float var17 = 0.0F;
                BlockPos var18 = var2.add(var15, -1, var16);
                if (var1.getBlock(var18) == Blocks.FARMLAND) {
                    var17 = 1.0F;
                    if (var1.getBlockMetadata(var18) > 0) {
                        var17 = 3.0F;
                    }
                }

                if (var15 != 0 || var16 != 0) {
                    var17 /= 4.0F;
                }

                var3 += var17;
            }
        }

        if (var14 || var12 && var13) {
            var3 /= 2.0F;
        }

        return var3;
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2) {
        return (var1.getActualLight(var2) >= 8 || var1.hasSkyAccess(var2)) && this.canBePlacedOn(var1.getBlock(var2.down()));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 < 0 || var2 > 7) {
            var2 = 7;
        }

        return this.blockSprite[var2];
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    protected Item getSeedItem() {
        return Items.WHEAT_SEEDS;
    }

    protected Item getPlantItem() {
        return Items.WHEAT;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        super.dropItems(var1, var2, var3, var4, 0);
        if (!var1.isClient) {
            if (var3 >= 7) {
                int var6 = 3 + var5;

                for (int var7 = 0; var7 < var6; var7++) {
                    if (var1.random.nextInt(15) <= var3) {
                        this.dropItem(var1, var2, new ItemStack(this.getSeedItem(), 1, 0));
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return var1 == 7 ? this.getPlantItem() : this.getSeedItem();
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        return var1.getBlockMetadata(var2) != 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return this.getSeedItem();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.blockSprite = new Sprite[8];

        for (int var2 = 0; var2 < this.blockSprite.length; var2++) {
            this.blockSprite[var2] = var1.registerSprite(this.getSpriteName() + "_stage_" + var2);
        }
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        this.growFully(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(AGE, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}

