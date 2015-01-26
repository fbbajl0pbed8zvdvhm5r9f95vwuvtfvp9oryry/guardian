package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class SaplingBlock extends PlantBlock implements Fertilizable {
    public static final EnumProperty<PlanksBlock.Variant> TYPE = EnumProperty.of("type", PlanksBlock.Variant.class);
    public static final IntegerProperty STAGE = IntegerProperty.of("stage", 0, 1);

    protected SaplingBlock() {
        this.setDefaultState(this.stateDefinition.any().set(TYPE, PlanksBlock.Variant.OAK).set(STAGE, 0));
        float f = 0.4F;
        this.setShape(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, f * 2.0F, 0.5F + f);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + "." + PlanksBlock.Variant.OAK.getName() + ".name");
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            super.tick(world, blockPos, blockState, random);
            if (world.getRawBrightness(blockPos.up()) >= 9 && random.nextInt(7) == 0) {
                this.tryGrow(world, blockPos, blockState, random);
            }
        }
    }

    public void tryGrow(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (blockState.get(STAGE) == 0) {
            world.setBlockState(blockPos, blockState.next(STAGE), 4);
        } else {
            this.grow(world, blockPos, blockState, random);
        }
    }

    public void grow(World world, BlockPos blockPos, BlockState blockState, Random random) {
        Feature feature = random.nextInt(10) == 0 ? new LargeOakTreeFeature(true) : new TreeFeature(true);
        int i = 0;
        int j = 0;
        boolean bl = false;
        switch ((PlanksBlock.Variant)blockState.get(TYPE)) {
            case SPRUCE:
                label68:
                for (i = 0; i >= -1; i--) {
                    for (j = 0; j >= -1; j--) {
                        if (this.isSapling(world, blockPos, i, j, PlanksBlock.Variant.SPRUCE)) {
                            feature = new GiantSpruceTreeFeature(false, random.nextBoolean());
                            bl = true;
                            break label68;
                        }
                    }
                }

                if (!bl) {
                    j = 0;
                    i = 0;
                    feature = new SpruceTreeFeature(true);
                }
                break;
            case BIRCH:
                feature = new BirchTreeFeature(true, false);
                break;
            case JUNGLE:
                label82:
                for (i = 0; i >= -1; i--) {
                    for (j = 0; j >= -1; j--) {
                        if (this.isSapling(world, blockPos, i, j, PlanksBlock.Variant.JUNGLE)) {
                            feature = new GiantJungleTreeFeature(
                                true,
                                10,
                                20,
                                Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock.Variant.JUNGLE),
                                Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock.Variant.JUNGLE)
                            );
                            bl = true;
                            break label82;
                        }
                    }
                }

                if (!bl) {
                    j = 0;
                    i = 0;
                    feature = new TreeFeature(
                        true,
                        4 + random.nextInt(7),
                        Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock.Variant.JUNGLE),
                        Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock.Variant.JUNGLE),
                        false
                    );
                }
                break;
            case ACACIA:
                feature = new AcaciaTreeFeature(true);
                break;
            case DARK_OAK:
                label96:
                for (i = 0; i >= -1; i--) {
                    for (j = 0; j >= -1; j--) {
                        if (this.isSapling(world, blockPos, i, j, PlanksBlock.Variant.DARK_OAK)) {
                            feature = new DarkOakTreeFeature(true);
                            bl = true;
                            break label96;
                        }
                    }
                }

                if (!bl) {
                    return;
                }
            case OAK:
        }

        BlockState blockState2 = Blocks.AIR.defaultState();
        if (bl) {
            world.setBlockState(blockPos.add(i, 0, j), blockState2, 4);
            world.setBlockState(blockPos.add(i + 1, 0, j), blockState2, 4);
            world.setBlockState(blockPos.add(i, 0, j + 1), blockState2, 4);
            world.setBlockState(blockPos.add(i + 1, 0, j + 1), blockState2, 4);
        } else {
            world.setBlockState(blockPos, blockState2, 4);
        }

        if (!feature.place(world, random, blockPos.add(i, 0, j))) {
            if (bl) {
                world.setBlockState(blockPos.add(i, 0, j), blockState, 4);
                world.setBlockState(blockPos.add(i + 1, 0, j), blockState, 4);
                world.setBlockState(blockPos.add(i, 0, j + 1), blockState, 4);
                world.setBlockState(blockPos.add(i + 1, 0, j + 1), blockState, 4);
            } else {
                world.setBlockState(blockPos, blockState, 4);
            }
        }
    }

    private boolean isSapling(World world, BlockPos blockPos, int i, int j, PlanksBlock.Variant variant) {
        return this.isSapling(world, blockPos.add(i, 0, j), variant)
            && this.isSapling(world, blockPos.add(i + 1, 0, j), variant)
            && this.isSapling(world, blockPos.add(i, 0, j + 1), variant)
            && this.isSapling(world, blockPos.add(i + 1, 0, j + 1), variant);
    }

    public boolean isSapling(World world, BlockPos blockPos, PlanksBlock.Variant variant) {
        BlockState blockState = world.getBlockState(blockPos);
        return blockState.getBlock() == this && blockState.get(TYPE) == variant;
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(TYPE).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (PlanksBlock.Variant variant : PlanksBlock.Variant.values()) {
            list.add(new ItemStack(item, 1, variant.getId()));
        }
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return world.random.nextFloat() < 0.45;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        this.tryGrow(world, blockPos, blockState, random);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(TYPE, PlanksBlock.Variant.byId(i & 7)).set(STAGE, (i & 8) >> 3);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(TYPE).getId();
        return i | blockState.get(STAGE) << 3;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TYPE, STAGE);
    }
}

