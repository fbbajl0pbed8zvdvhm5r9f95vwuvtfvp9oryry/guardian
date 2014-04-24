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
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class SaplingBlock extends PlantBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "oak_stage0",
        "spruce_stage0",
        "birch_stage0",
        "jungle_stage0",
        "acacia_stage0",
        "dark_oak_stage0",
        "oak_stage1",
        "spruce_stage1",
        "birch_stage1",
        "jungle_stage1",
        "acacia_stage1",
        "dark_oak_stage1"
    );
    private static final EnumProperty TYPE = EnumProperty.of("type", PlanksBlock__Variant.class);
    private static final IntegerProperty STAGE = IntegerProperty.of("stage", 0, 1);
    private final Sprite[] SPRITES = new Sprite[PlanksBlock__Variant.values().length];

    protected SaplingBlock() {
        float var1 = 0.4F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            super.tick(var1, var2, var3);
            if (var1.getRawBrightness(var2.up()) >= 9 && var3.nextInt(7) == 0) {
                this.tryGrow(var1, var2, var3);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return this.SPRITES[var2 & 7];
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    public void tryGrow(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) == 0) {
            var1.setBlockMetadata(var2, var4 | 8, 4);
        } else {
            this.grow(var1, var2, var3);
        }
    }

    public void grow(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2) & 7;
        AbstractTreeFeature var5 = var3.nextInt(10) == 0 ? new LargeOakTreeFeature(true) : new TreeFeature(true);
        int var6 = 0;
        int var7 = 0;
        boolean var8 = false;
        switch (PlanksBlock__Variant.byId(var4)) {
            case SPRUCE:
                label80:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.isSapling(var1, var2.add(var6, 0, var7), PlanksBlock__Variant.SPRUCE)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7), PlanksBlock__Variant.SPRUCE)
                            && this.isSapling(var1, var2.add(var6, 0, var7 + 1), PlanksBlock__Variant.SPRUCE)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7 + 1), PlanksBlock__Variant.SPRUCE)) {
                            var5 = new GiantSpruceTreeFeature(false, var3.nextBoolean());
                            var8 = true;
                            break label80;
                        }
                    }
                }

                if (!var8) {
                    var7 = 0;
                    var6 = 0;
                    var5 = new SpruceTreeFeature(true);
                }
                break;
            case BIRCH:
                var5 = new BirchTreeFeature(true, false);
                break;
            case JUNGLE:
                label97:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.isSapling(var1, var2.add(var6, 0, var7), PlanksBlock__Variant.JUNGLE)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7), PlanksBlock__Variant.JUNGLE)
                            && this.isSapling(var1, var2.add(var6, 0, var7 + 1), PlanksBlock__Variant.JUNGLE)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7 + 1), PlanksBlock__Variant.JUNGLE)) {
                            var5 = new GiantJungleTreeFeature(true, 10, 20, PlanksBlock__Variant.JUNGLE.getId(), 3);
                            var8 = true;
                            break label97;
                        }
                    }
                }

                if (!var8) {
                    var7 = 0;
                    var6 = 0;
                    var5 = new TreeFeature(true, 4 + var3.nextInt(7), PlanksBlock__Variant.JUNGLE.getId(), 3, false);
                }
                break;
            case ACACIA:
                var5 = new AcaciaTreeFeature(true);
                break;
            case DARK_OAK:
                label114:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.isSapling(var1, var2.add(var6, 0, var7), PlanksBlock__Variant.DARK_OAK)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7), PlanksBlock__Variant.DARK_OAK)
                            && this.isSapling(var1, var2.add(var6, 0, var7 + 1), PlanksBlock__Variant.DARK_OAK)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7 + 1), PlanksBlock__Variant.DARK_OAK)) {
                            var5 = new DarkOakTreeFeature(true);
                            var8 = true;
                            break label114;
                        }
                    }
                }

                if (!var8) {
                    return;
                }
            case OAK:
        }

        Block var9 = Blocks.AIR;
        if (var8) {
            var1.setBlockWithMetadata(var2.add(var6, 0, var7), var9, 0, 4);
            var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7), var9, 0, 4);
            var1.setBlockWithMetadata(var2.add(var6, 0, var7 + 1), var9, 0, 4);
            var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7 + 1), var9, 0, 4);
        } else {
            var1.setBlockWithMetadata(var2, var9, 0, 4);
        }

        if (!var5.place(var1, var3, var2.add(var6, 0, var7))) {
            if (var8) {
                var1.setBlockWithMetadata(var2.add(var6, 0, var7), this, var4, 4);
                var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7), this, var4, 4);
                var1.setBlockWithMetadata(var2.add(var6, 0, var7 + 1), this, var4, 4);
                var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7 + 1), this, var4, 4);
            } else {
                var1.setBlockWithMetadata(var2, this, var4, 4);
            }
        }
    }

    public boolean isSapling(World var1, BlockPos var2, PlanksBlock__Variant var3) {
        return var1.getBlock(var2) == this && (var1.getBlockMetadata(var2) & 7) == var3.getId();
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 & 7;
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (PlanksBlock__Variant var7 : PlanksBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (int var2 = 0; var2 < this.SPRITES.length; var2++) {
            this.SPRITES[var2] = var1.registerSprite(this.getSpriteName() + "_" + PlanksBlock__Variant.byId(var2).getTreeType());
        }
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return var1.random.nextFloat() < 0.45;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        this.tryGrow(var1, var3, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(TYPE, PlanksBlock__Variant.byId(var3 & 7));
        var4.put(STAGE, (var3 & 8) >> 3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((PlanksBlock__Variant)var1.get(TYPE)).getId();
        return var2 | (Integer)var1.get(STAGE) << 3;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TYPE, STAGE);
    }
}

