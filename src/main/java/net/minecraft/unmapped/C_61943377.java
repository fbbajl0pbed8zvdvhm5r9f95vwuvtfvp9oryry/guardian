package net.minecraft.unmapped;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.InteractionHand;

public class C_61943377 extends Item {
    public C_61943377(Item.Properties properties) {
        super(properties);
    }

    protected ItemStack m_15595176(PlayerEntity playerEntity) {
        if (this.m_95555929(playerEntity.getItemInHand(InteractionHand.OFF_HAND))) {
            return playerEntity.getItemInHand(InteractionHand.OFF_HAND);
        }

        if (this.m_95555929(playerEntity.getItemInHand(InteractionHand.MAIN_HAND))) {
            return playerEntity.getItemInHand(InteractionHand.MAIN_HAND);
        }

        for (int i = 0; i < playerEntity.inventory.getSize(); i++) {
            ItemStack itemStack = playerEntity.inventory.getItem(i);
            if (this.m_95555929(itemStack)) {
                return itemStack;
            }
        }

        return ItemStack.EMPTY;
    }

    protected boolean m_95555929(ItemStack itemStack) {
        return itemStack.getItem() instanceof ArrowItem;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

