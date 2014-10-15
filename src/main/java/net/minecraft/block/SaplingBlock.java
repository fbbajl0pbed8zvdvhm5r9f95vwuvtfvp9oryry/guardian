package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2202;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;
import net.minecraft.world.gen.feature.BigTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.JungleTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class SaplingBlock extends PlantBlock implements Growable {
    public static final EnumProperty TYPE = EnumProperty.of("type", class_2202.class);
    public static final IntProperty STAGE = IntProperty.of("stage", 0, 1);

    protected SaplingBlock() {
        this.setDefaultState(this.stateManager.getDefaultState().with(TYPE, class_2202.OAK).with(STAGE, 0));
        float var1 = 0.4F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate(this.getTranslationKey() + "." + class_2202.OAK.method_8845() + ".name");
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            super.onScheduledTick(var1, var2, var3, var4);
            if (var1.getLightLevelWithNeighbours(var2.up()) >= 9 && var4.nextInt(7) == 0) {
                this.grow(var1, var2, var3, var4);
            }
        }
    }

    public void grow(World var1, BlockPos var2, BlockState var3, Random var4) {
        if ((Integer)var3.get(STAGE) == 0) {
            var1.setBlockState(var2, var3.withDefaultValue(STAGE), 4);
        } else {
            this.generateTree(var1, var2, var3, var4);
        }
    }

    public void generateTree(World var1, BlockPos var2, BlockState var3, Random var4) {
        FoliageFeature var5 = var4.nextInt(10) == 0 ? new BigTreeFeature(true) : new JungleTreeFeature(true);
        int var6 = 0;
        int var7 = 0;
        boolean var8 = false;
        switch ((class_2202)var3.get(TYPE)) {
            case SPRUCE:
                label80:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.method_8896(var1, var2.add(var6, 0, var7), class_2202.SPRUCE)
                            && this.method_8896(var1, var2.add(var6 + 1, 0, var7), class_2202.SPRUCE)
                            && this.method_8896(var1, var2.add(var6, 0, var7 + 1), class_2202.SPRUCE)
                            && this.method_8896(var1, var2.add(var6 + 1, 0, var7 + 1), class_2202.SPRUCE)) {
                            var5 = new GiantSpruceTreeFeature(false, var4.nextBoolean());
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
                        if (this.method_8896(var1, var2.add(var6, 0, var7), class_2202.JUNGLE)
                            && this.method_8896(var1, var2.add(var6 + 1, 0, var7), class_2202.JUNGLE)
                            && this.method_8896(var1, var2.add(var6, 0, var7 + 1), class_2202.JUNGLE)
                            && this.method_8896(var1, var2.add(var6 + 1, 0, var7 + 1), class_2202.JUNGLE)) {
                            var5 = new GiantJungleTreeFeature(true, 10, 20, class_2202.JUNGLE.method_8842(), class_2202.JUNGLE.method_8842());
                            var8 = true;
                            break label97;
                        }
                    }
                }

                if (!var8) {
                    var7 = 0;
                    var6 = 0;
                    var5 = new JungleTreeFeature(true, 4 + var4.nextInt(7), class_2202.JUNGLE.method_8842(), class_2202.JUNGLE.method_8842(), false);
                }
                break;
            case ACACIA:
                var5 = new AcaciaTreeFeature(true);
                break;
            case DARK_OAK:
                label114:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.method_8896(var1, var2.add(var6, 0, var7), class_2202.DARK_OAK)
                            && this.method_8896(var1, var2.add(var6 + 1, 0, var7), class_2202.DARK_OAK)
                            && this.method_8896(var1, var2.add(var6, 0, var7 + 1), class_2202.DARK_OAK)
                            && this.method_8896(var1, var2.add(var6 + 1, 0, var7 + 1), class_2202.DARK_OAK)) {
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

        BlockState var9 = Blocks.AIR.getDefaultState();
        if (var8) {
            var1.setBlockState(var2.add(var6, 0, var7), var9, 4);
            var1.setBlockState(var2.add(var6 + 1, 0, var7), var9, 4);
            var1.setBlockState(var2.add(var6, 0, var7 + 1), var9, 4);
            var1.setBlockState(var2.add(var6 + 1, 0, var7 + 1), var9, 4);
        } else {
            var1.setBlockState(var2, var9, 4);
        }

        if (!var5.generate(var1, var4, var2.add(var6, 0, var7))) {
            if (var8) {
                var1.setBlockState(var2.add(var6, 0, var7), var3, 4);
                var1.setBlockState(var2.add(var6 + 1, 0, var7), var3, 4);
                var1.setBlockState(var2.add(var6, 0, var7 + 1), var3, 4);
                var1.setBlockState(var2.add(var6 + 1, 0, var7 + 1), var3, 4);
            } else {
                var1.setBlockState(var2, var3, 4);
            }
        }
    }

    public boolean method_8896(World var1, BlockPos var2, class_2202 var3) {
        BlockState var4 = var1.getBlockState(var2);
        return var4.getBlock() == this && var4.get(TYPE) == var3;
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2202)var1.get(TYPE)).method_8842();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2202 var7 : class_2202.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8842()));
        }
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return var1.random.nextFloat() < 0.45;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        this.grow(var1, var3, var4, var2);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(TYPE, class_2202.method_8843(var1 & 7)).with(STAGE, (var1 & 8) >> 3);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((class_2202)var1.get(TYPE)).method_8842();
        return var2 | (Integer)var1.get(STAGE) << 3;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, TYPE, STAGE);
    }
}

