package net.minecraft.world.inventory;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionSpecialEffects;
import net.minecraft.world.level.dimension.DimensionType;

public class DimensionControlMenu extends AbstractContainerMenu {
    public static final int SKY_SLOT = 0;
    private static final int INV_SLOT_START = 1;
    private static final int INV_SLOT_END = 28;
    private static final int USE_ROW_SLOT_START = 28;
    private static final int USE_ROW_SLOT_END = 37;
    private final Container funkySlots = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            DimensionControlMenu.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;

    public DimensionControlMenu(int i, Inventory inventory, List<Integer> list) {
        this(i, inventory, ContainerLevelAccess.NULL);
    }

    public DimensionControlMenu(int i, Inventory inventory, ContainerLevelAccess containerLevelAccess) {
        super(MenuType.DIMENSION_CONTROL, i);
        this.access = containerLevelAccess;
        this.addSlot(new Slot(this.funkySlots, 0, 129, 34) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return itemStack.has(DataComponents.SKY);
            }
        });
        this.addStandardInventorySlots(inventory, 8, 84);
        containerLevelAccess.execute((level, blockPos) -> level.dimensionType().dimensionSpecialEffects().sky().ifPresent(sky -> {
            ItemStack itemStack = new ItemStack(Items.SKY_BOX);
            itemStack.set(DataComponents.SKY, sky);
            this.funkySlots.setItem(0, itemStack);
        }));
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == this.funkySlots) {
            this.updateSky();
        }
    }

    private void updateSky() {
        ItemStack itemStack = this.funkySlots.getItem(0);
        DimensionSpecialEffects.Sky sky = itemStack.get(DataComponents.SKY);
        this.access
            .execute(
                (level, blockPos) -> {
                    Holder<DimensionType> holder = level.dimensionTypeRegistration();
                    DimensionType dimensionType = holder.value()
                        .withSpecialEffects(dimensionSpecialEffects -> dimensionSpecialEffects.withSkyType(Optional.ofNullable(sky)));
                    level.setDimensionType(Holder.direct(dimensionType));
                }
            );
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, Blocks.DIMENSION_CONTROL);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(i);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (i == 0) {
                if (!this.moveItemStackTo(itemStack2, 1, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(itemStack2, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }

                if (i >= 1 && i < 28) {
                    if (!this.moveItemStackTo(itemStack2, 28, 37, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 28 && i < 37 && !this.moveItemStackTo(itemStack2, 1, 28, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemStack2);
        }

        return itemStack;
    }
}

