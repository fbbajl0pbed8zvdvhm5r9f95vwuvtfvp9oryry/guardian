package net.minecraft.world.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EmptyMapItem extends ComplexItem {
    public EmptyMapItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Called to trigger the item's "innate" right click behavior. To handle when this item is used on a Block, see {@link #onItemUse}.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = MapItem.create(level, Mth.floor(player.getX()), Mth.floor(player.getZ()), (byte)0, true, false);
        ItemStack itemStack2 = player.getItemInHand(hand);
        if (!player.abilities.instabuild) {
            itemStack2.shrink(1);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        player.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0F, 1.0F);
        if (itemStack2.isEmpty()) {
            return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
        }

        if (!player.inventory.add(itemStack.copy())) {
            player.drop(itemStack, false);
        }

        return InteractionResultHolder.sidedSuccess(itemStack2, level.isClientSide());
    }
}

