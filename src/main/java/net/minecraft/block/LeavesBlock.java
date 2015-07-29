package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LeavesBlock extends AbstractLeavesBlock {
    public static final EnumProperty<PlanksBlock.Variant> VARIANT = EnumProperty.of(
        "variant", PlanksBlock.Variant.class, new Predicate<PlanksBlock.Variant>() {
            public boolean apply(PlanksBlock.Variant variant) {
                return variant.getId() < 4;
            }
        }
    );

    public LeavesBlock() {
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PlanksBlock.Variant.OAK).set(CHECK_DECAY, true).set(DECAYABLE, true));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState blockState) {
        if (blockState.getBlock() != this) {
            return super.getColor(blockState);
        } else {
            PlanksBlock.Variant variant = blockState.get(VARIANT);
            if (variant == PlanksBlock.Variant.SPRUCE) {
                return FoliageColors.getSpruceColor();
            } else {
                return variant == PlanksBlock.Variant.BIRCH ? FoliageColors.getBirchColor() : super.getColor(blockState);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        BlockState blockState = worldView.getBlockState(blockPos);
        if (blockState.getBlock() == this) {
            PlanksBlock.Variant variant = blockState.get(VARIANT);
            if (variant == PlanksBlock.Variant.SPRUCE) {
                return FoliageColors.getSpruceColor();
            }

            if (variant == PlanksBlock.Variant.BIRCH) {
                return FoliageColors.getBirchColor();
            }
        }

        return super.getColor(worldView, blockPos, i);
    }

    @Override
    protected void dropAppleWithChance(World world, BlockPos blockPos, BlockState blockState, int i) {
        if (blockState.get(VARIANT) == PlanksBlock.Variant.OAK && world.random.nextInt(i) == 0) {
            dropItem(world, blockPos, new ItemStack(Items.APPLE));
        }
    }

    @Override
    protected int getSaplingDropChance(BlockState blockState) {
        return blockState.get(VARIANT) == PlanksBlock.Variant.JUNGLE ? 40 : super.getSaplingDropChance(blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, PlanksBlock.Variant.OAK.getId()));
        list.add(new ItemStack(item, 1, PlanksBlock.Variant.SPRUCE.getId()));
        list.add(new ItemStack(item, 1, PlanksBlock.Variant.BIRCH.getId()));
        list.add(new ItemStack(item, 1, PlanksBlock.Variant.JUNGLE.getId()));
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return new ItemStack(Item.byBlock(this), 1, blockState.get(VARIANT).getId());
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, this.getVariant(i)).set(DECAYABLE, (i & 4) == 0).set(CHECK_DECAY, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(VARIANT).getId();
        if (!blockState.get(DECAYABLE)) {
            i |= 4;
        }

        if (blockState.get(CHECK_DECAY)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public PlanksBlock.Variant getVariant(int i) {
        return PlanksBlock.Variant.byId((i & 3) % 4);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, CHECK_DECAY, DECAYABLE);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack != null && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            dropItem(world, blockPos, new ItemStack(Item.byBlock(this), 1, blockState.get(VARIANT).getId()));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }
}

