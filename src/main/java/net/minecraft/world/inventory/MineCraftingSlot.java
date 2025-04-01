package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WorldModifiers;
import net.minecraft.world.level.mines.WorldEffect;

public class MineCraftingSlot extends Slot {
    public MineCraftingMenu menu;
    public boolean randomSlot;

    public MineCraftingSlot(Container container, int i, int j, int k, MineCraftingMenu mineCraftingMenu, boolean bl) {
        super(container, i, j, k);
        this.randomSlot = bl;
        this.menu = mineCraftingMenu;
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        if (this.menu.isMineActive() || this.menu.isMineCompleted() || this.menu.isBossMine() || this.randomSlot) {
            return false;
        }

        if (!itemStack.is(Items.MINE_INGREDIENT)) {
            return false;
        }

        WorldModifiers worldModifiers = itemStack.get(DataComponents.WORLD_MODIFIERS);
        if (worldModifiers == null) {
            return false;
        }

        List<WorldEffect> list = this.menu.getCraftingEffects().toList();
        return worldModifiers.effects().stream().allMatch(worldEffect -> worldEffect.isValidWith(list));
    }

    @Override
    public boolean mayPickup(Player player) {
        return !this.menu.isMineActive() && !this.menu.isMineCompleted() && !this.menu.isBossMine() && !this.randomSlot ? super.mayPickup(player) : false;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.menu.slotsChanged(this.container);
    }

    @Override
    public boolean shouldMove() {
        return this.menu.isMineActive();
    }

    @Override
    public boolean shouldRotate() {
        return this.menu.isMineActive();
    }

    @Override
    public boolean isActive() {
        return super.isActive() && !this.menu.isMineCompleted() && !this.menu.isBossMine();
    }
}

