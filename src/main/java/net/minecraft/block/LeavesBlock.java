package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    private static final List MODEL_DEFINITIONS = Lists.newArrayList("oak_leaves", "spruce_leaves", "birch_leaves", "jungle_leaves");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new LeavesBlock__02202833());

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        if ((var1 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var1 & 3) == 2 ? FoliageColors.getBirchColor() : super.getColor(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var4 & 3) == 2 ? FoliageColors.getBirchColor() : super.getColor(var1, var2, var3);
        }
    }

    @Override
    protected void dropAppleWithChance(World var1, BlockPos var2, BlockState var3, int var4) {
        if (var3.get(VARIANT) == PlanksBlock__Variant.OAK && var1.random.nextInt(var4) == 0) {
            this.dropItem(var1, var2, new ItemStack(Items.APPLE, 1, 0));
        }
    }

    @Override
    protected int getSaplingDropChance(BlockState var1) {
        return var1.get(VARIANT) == PlanksBlock__Variant.JUNGLE ? 40 : super.getSaplingDropChance(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Item.byBlock(this), 1, ((PlanksBlock__Variant)var1.get(VARIANT)).getId());
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(VARIANT, this.getVariant(var3)).set(DECAYABLE, (var3 & 4) == 0).set(CHECK_DECAY, (var3 & 8) > 0);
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
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            this.dropItem(var1, var3, new ItemStack(Item.byBlock(this), 1, ((PlanksBlock__Variant)var4.get(VARIANT)).getId()));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4);
        }
    }
}

