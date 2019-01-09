package net.minecraft.inventory.menu;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_14823103;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_45135695;
import net.minecraft.unmapped.C_69568211;

public class BeaconMenu extends InventoryMenu {
    private final Inventory f_85099487 = new SimpleInventory(1) {
        @Override
        public boolean isItemAllowed(int i, ItemStack itemStack) {
            return itemStack.getItem() == Items.EMERALD
                || itemStack.getItem() == Items.DIAMOND
                || itemStack.getItem() == Items.GOLD_INGOT
                || itemStack.getItem() == Items.IRON_INGOT;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    };
    private final BeaconMenu.PaymentSlot f_07501967;
    private final C_69568211 f_86995625;
    private final C_45135695 f_01716484;

    public BeaconMenu(int i, Inventory inventory) {
        this(i, inventory, new C_14823103(3), C_69568211.f_60482895);
    }

    public BeaconMenu(int i, Inventory inventory, C_45135695 c_45135695, C_69568211 c_69568211) {
        super(i);
        m_82975971(c_45135695, 3);
        this.f_01716484 = c_45135695;
        this.f_86995625 = c_69568211;
        this.f_07501967 = new BeaconMenu.PaymentSlot(this.f_85099487, 0, 136, 110);
        this.addSlot(this.f_07501967);
        this.m_73887176(c_45135695);
        int j = 36;
        int k = 137;

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new InventorySlot(inventory, m + l * 9 + 9, 36 + m * 18, 137 + l * 18));
            }
        }

        for (int n = 0; n < 9; n++) {
            this.addSlot(new InventorySlot(inventory, n, 36 + n * 18, 195));
        }
    }

    @Override
    public C_43668050<BeaconMenu> m_20734866() {
        return C_43668050.f_41582328;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!playerEntity.world.isClient) {
            ItemStack itemStack = this.f_07501967.removeItem(this.f_07501967.getMaxStackSize());
            if (!itemStack.isEmpty()) {
                playerEntity.dropItem(itemStack, false);
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.f_86995625
            .m_16477879(
                (world, blockPos) -> world.getBlockState(blockPos).getBlock() != Blocks.BEACON
                    ? false
                    : playerEntity.squaredDistanceTo(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) <= 64.0,
                true
            );
    }

    @Override
    public void setData(int i, int j) {
        super.setData(i, j);
        this.updateListeners();
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 0) {
                if (!this.moveItem(itemStack2, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (!this.f_07501967.hasItem() && this.f_07501967.isItemAllowed(itemStack2) && itemStack2.getSize() == 1) {
                if (!this.moveItem(itemStack2, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 1 && i < 28) {
                if (!this.moveItem(itemStack2, 28, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 28 && i < 37) {
                if (!this.moveItem(itemStack2, 1, 28, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 1, 37, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }

    @Environment(EnvType.CLIENT)
    public int m_72984128() {
        return this.f_01716484.m_23397347(0);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public StatusEffect m_75052976() {
        return StatusEffect.byId(this.f_01716484.m_23397347(1));
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public StatusEffect m_07851094() {
        return StatusEffect.byId(this.f_01716484.m_23397347(2));
    }

    public void m_14237517(int i, int j) {
        if (this.f_07501967.hasItem()) {
            this.f_01716484.m_16345298(1, i);
            this.f_01716484.m_16345298(2, j);
            this.f_07501967.removeItem(1);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean m_78296968() {
        return !this.f_85099487.getItem(0).isEmpty();
    }

    class PaymentSlot extends InventorySlot {
        public PaymentSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        @Override
        public boolean isItemAllowed(ItemStack itemStack) {
            Item item = itemStack.getItem();
            return item == Items.EMERALD || item == Items.DIAMOND || item == Items.GOLD_INGOT || item == Items.IRON_INGOT;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}

