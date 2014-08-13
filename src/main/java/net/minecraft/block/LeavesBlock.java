package net.minecraft.block;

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
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new LeavesBlock__02202833());

    public LeavesBlock() {
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PlanksBlock__Variant.OAK).set(CHECK_DECAY, true).set(DECAYABLE, true));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        if (var1.getBlock() != this) {
            return super.getColor(var1);
        } else {
            PlanksBlock__Variant var2 = (PlanksBlock__Variant)var1.get(VARIANT);
            if (var2 == PlanksBlock__Variant.SPRUCE) {
                return FoliageColors.getSpruceColor();
            } else {
                return var2 == PlanksBlock__Variant.BIRCH ? FoliageColors.getBirchColor() : super.getColor(var1);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        BlockState var4 = var1.getBlockState(var2);
        if (var4.getBlock() == this) {
            PlanksBlock__Variant var5 = (PlanksBlock__Variant)var4.get(VARIANT);
            if (var5 == PlanksBlock__Variant.SPRUCE) {
                return FoliageColors.getSpruceColor();
            }

            if (var5 == PlanksBlock__Variant.BIRCH) {
                return FoliageColors.getBirchColor();
            }
        }

        return super.getColor(var1, var2, var3);
    }

    @Override
    protected void dropAppleWithChance(World var1, BlockPos var2, BlockState var3, int var4) {
        if (var3.get(VARIANT) == PlanksBlock__Variant.OAK && var1.random.nextInt(var4) == 0) {
            dropItem(var1, var2, new ItemStack(Items.APPLE, 1, 0));
        }
    }

    @Override
    protected int getSaplingDropChance(BlockState var1) {
        return var1.get(VARIANT) == PlanksBlock__Variant.JUNGLE ? 40 : super.getSaplingDropChance(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.OAK.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.SPRUCE.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.BIRCH.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.JUNGLE.getId()));
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Item.byBlock(this), 1, ((PlanksBlock__Variant)var1.get(VARIANT)).getId());
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, this.getVariant(var1)).set(DECAYABLE, (var1 & 4) == 0).set(CHECK_DECAY, (var1 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
        if (!(Boolean)var1.get(DECAYABLE)) {
            var2 |= 4;
        }

        if ((Boolean)var1.get(CHECK_DECAY)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    public PlanksBlock__Variant getVariant(int var1) {
        return PlanksBlock__Variant.byId((var1 & 3) % 4);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, CHECK_DECAY, DECAYABLE);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            dropItem(var1, var3, new ItemStack(Item.byBlock(this), 1, ((PlanksBlock__Variant)var4.get(VARIANT)).getId()));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5);
        }
    }
}

