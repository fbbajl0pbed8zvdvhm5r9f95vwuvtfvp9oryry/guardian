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
import net.minecraft.unmapped.C_1533903;
import net.minecraft.unmapped.C_3432227;
import net.minecraft.unmapped.C_3672670;
import net.minecraft.unmapped.C_9609488;

public class BeaconMenu extends InventoryMenu {
    private final Inventory f_6824821 = new SimpleInventory(1) {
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
    private final BeaconMenu.PaymentSlot f_5966278;
    private final C_3672670 f_2736231;
    private final C_3432227 f_3458051;

    public BeaconMenu(int i, Inventory inventory) {
        this(i, inventory, new C_9609488(3), C_3672670.f_4435038);
    }

    public BeaconMenu(int i, Inventory inventory, C_3432227 c_3432227, C_3672670 c_3672670) {
        super(i);
        m_3168897(c_3432227, 3);
        this.f_3458051 = c_3432227;
        this.f_2736231 = c_3672670;
        this.f_5966278 = new BeaconMenu.PaymentSlot(this.f_6824821, 0, 136, 110);
        this.addSlot(this.f_5966278);
        this.m_0778704(c_3432227);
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
    public C_1533903<BeaconMenu> m_1934261() {
        return C_1533903.f_3810458;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!playerEntity.world.isClient) {
            ItemStack itemStack = this.f_5966278.removeItem(this.f_5966278.getMaxStackSize());
            if (!itemStack.isEmpty()) {
                playerEntity.dropItem(itemStack, false);
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.f_2736231
            .m_5677294(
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
            } else if (!this.f_5966278.hasItem() && this.f_5966278.isItemAllowed(itemStack2) && itemStack2.getSize() == 1) {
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
    public int m_3805071() {
        return this.f_3458051.m_9543627(0);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public StatusEffect m_4935054() {
        return StatusEffect.byId(this.f_3458051.m_9543627(1));
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public StatusEffect m_5300040() {
        return StatusEffect.byId(this.f_3458051.m_9543627(2));
    }

    public void m_4478406(int i, int j) {
        if (this.f_5966278.hasItem()) {
            this.f_3458051.m_4029398(1, i);
            this.f_3458051.m_4029398(2, j);
            this.f_5966278.removeItem(1);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean m_2191311() {
        return !this.f_6824821.getItem(0).isEmpty();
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

