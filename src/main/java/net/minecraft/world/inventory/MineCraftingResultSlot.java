package net.minecraft.world.inventory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MineCraftingResultSlot extends Slot {
    private final MineCraftingMenu menu;

    public MineCraftingResultSlot(Container container, int i, int j, int k, MineCraftingMenu mineCraftingMenu) {
        super(container, i, j, k);
        this.menu = mineCraftingMenu;
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean mayPickup(Player player) {
        ItemStack itemStack = this.getItem();
        boolean bl = itemStack.has(DataComponents.MINE_ACTIVE);
        Boolean boolean_ = itemStack.get(DataComponents.MINE_COMPLETED);
        if (!bl && boolean_ == null) {
            if (player instanceof ServerPlayer serverPlayer) {
                this.menu.onOpenMine(serverPlayer, itemStack);
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public boolean shouldRotate() {
        return this.menu.isMineActive();
    }
}

