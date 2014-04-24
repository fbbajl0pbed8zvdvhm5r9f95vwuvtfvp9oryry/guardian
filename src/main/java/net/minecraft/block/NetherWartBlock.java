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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class NetherWartBlock extends PlantBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("growth_stage0", "growth_stage1", "growth_stage2", "grown");
    protected static final IntegerProperty AGE = IntegerProperty.of("age", 0, 3);
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    protected NetherWartBlock() {
        this.setTicksRandomly(true);
        float var1 = 0.5F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setCreativeModeTab(null);
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.SOUL_SAND;
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2) {
        return this.canBePlacedOn(var1.getBlock(var2.down()));
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (var4 < 3 && var3.nextInt(10) == 0) {
            var1.setBlockMetadata(var2, ++var4, 2);
        }

        super.tick(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 >= 3) {
            return this.sprites[2];
        } else {
            return var2 > 0 ? this.sprites[1] : this.sprites[0];
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        if (!var1.isClient) {
            int var6 = 1;
            if (var3 >= 3) {
                var6 = 2 + var1.random.nextInt(3);
                if (var5 > 0) {
                    var6 += var1.random.nextInt(var5 + 1);
                }
            }

            for (int var7 = 0; var7 < var6; var7++) {
                this.dropItem(var1, var2, new ItemStack(Items.NETHER_WART));
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.NETHER_WART;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[3];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            this.sprites[var2] = var1.registerSprite(this.getSpriteName() + "_stage_" + var2);
        }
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
}

