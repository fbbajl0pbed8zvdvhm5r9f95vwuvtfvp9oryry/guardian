package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.villager.trade.ClientTrader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.inventory.slot.TradeResultSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

public class TraderMenu extends InventoryMenu {
    private final Trader trader;
    private final TraderInventory inventory;
    @Environment(EnvType.CLIENT)
    private int f_40227868;
    @Environment(EnvType.CLIENT)
    private boolean f_06411848;
    @Environment(EnvType.CLIENT)
    private boolean f_80173283;

    public TraderMenu(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, new ClientTrader(playerInventory.player));
    }

    public TraderMenu(int i, PlayerInventory playerInventory, Trader trader) {
        super(C_43668050.f_36942143, i);
        this.trader = trader;
        this.inventory = new TraderInventory(trader);
        this.addSlot(new InventorySlot(this.inventory, 0, 136, 37));
        this.addSlot(new InventorySlot(this.inventory, 1, 162, 37));
        this.addSlot(new TradeResultSlot(playerInventory.player, trader, this.inventory, 2, 220, 37));

        for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 9; k++) {
                this.addSlot(new InventorySlot(playerInventory, k + j * 9 + 9, 108 + k * 18, 84 + j * 18));
            }
        }

        for (int l = 0; l < 9; l++) {
            this.addSlot(new InventorySlot(playerInventory, l, 108 + l * 18, 142));
        }
    }

    @Environment(EnvType.CLIENT)
    public void m_03592499(boolean bl) {
        this.f_06411848 = bl;
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        this.inventory.updateOffer();
        super.onContentsChanged(inventory);
    }

    public void setRecipeIndex(int i) {
        this.inventory.setOffer(i);
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.trader.getCustomer() == playerEntity;
    }

    @Override
    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public int m_93261412() {
        return this.trader.m_34899738();
    }

    @Environment(EnvType.CLIENT)
    public int m_63125192() {
        return this.inventory.m_80422717();
    }

    @Environment(EnvType.CLIENT)
    public void m_46505131(int i) {
        this.trader.m_02960218(i);
    }

    @Environment(EnvType.CLIENT)
    public int m_04129758() {
        return this.f_40227868;
    }

    @Environment(EnvType.CLIENT)
    public void m_41715457(int i) {
        this.f_40227868 = i;
    }

    @Environment(EnvType.CLIENT)
    public void m_86983831(boolean bl) {
        this.f_80173283 = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_24269552() {
        return this.f_80173283;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
                this.m_63660038();
            } else if (i != 0 && i != 1) {
                if (i >= 3 && i < 30) {
                    if (!this.moveItem(itemStack2, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 30 && i < 39 && !this.moveItem(itemStack2, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 3, 39, false)) {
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

    private void m_63660038() {
        if (!this.trader.getTradeWorld().isClient) {
            Entity entity = (Entity)this.trader;
            this.trader.getTradeWorld().playSound(entity.x, entity.y, entity.z, this.trader.m_77066963(), SoundCategory.ANIMALS, 1.0F, 1.0F, false);
        }
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.trader.setCustomer(null);
        if (!this.trader.getTradeWorld().isClient) {
            if (!playerEntity.isAlive() || playerEntity instanceof ServerPlayerEntity && ((ServerPlayerEntity)playerEntity).isDisconnected()) {
                ItemStack itemStack = this.inventory.removeItemQuietly(0);
                if (!itemStack.isEmpty()) {
                    playerEntity.dropItem(itemStack, false);
                }

                itemStack = this.inventory.removeItemQuietly(1);
                if (!itemStack.isEmpty()) {
                    playerEntity.dropItem(itemStack, false);
                }
            } else {
                playerEntity.inventory.offerItem(playerEntity.world, this.inventory.removeItemQuietly(0));
                playerEntity.inventory.offerItem(playerEntity.world, this.inventory.removeItemQuietly(1));
            }
        }
    }

    public void m_61979963(int i) {
        if (this.m_90245263().size() > i) {
            ItemStack itemStack = this.inventory.getItem(0);
            if (!itemStack.isEmpty()) {
                if (!this.moveItem(itemStack, 3, 39, true)) {
                    return;
                }

                this.inventory.setItem(0, itemStack);
            }

            ItemStack itemStack2 = this.inventory.getItem(1);
            if (!itemStack2.isEmpty()) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return;
                }

                this.inventory.setItem(1, itemStack2);
            }

            if (this.inventory.getItem(0).isEmpty() && this.inventory.getItem(1).isEmpty()) {
                ItemStack itemStack3 = this.m_90245263().get(i).m_41068099();
                this.m_75638977(0, itemStack3);
                ItemStack itemStack4 = this.m_90245263().get(i).getSecondaryPayment();
                this.m_75638977(1, itemStack4);
            }
        }
    }

    private void m_75638977(int i, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            for (int j = 3; j < 39; j++) {
                ItemStack itemStack2 = this.slots.get(j).getItem();
                if (!itemStack2.isEmpty() && this.m_68402380(itemStack, itemStack2)) {
                    ItemStack itemStack3 = this.inventory.getItem(i);
                    int k = itemStack3.isEmpty() ? 0 : itemStack3.getSize();
                    int l = Math.min(itemStack.getMaxSize() - k, itemStack2.getSize());
                    ItemStack itemStack4 = itemStack2.copy();
                    int m = k + l;
                    itemStack2.decrease(l);
                    itemStack4.setSize(m);
                    this.inventory.setItem(i, itemStack4);
                    if (m >= itemStack.getMaxSize()) {
                        break;
                    }
                }
            }
        }
    }

    private boolean m_68402380(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.getItem() == itemStack2.getItem() && ItemStack.matchesNbt(itemStack, itemStack2);
    }

    @Environment(EnvType.CLIENT)
    public void m_75479114(TradeOffers tradeOffers) {
        this.trader.setOffers(tradeOffers);
    }

    public TradeOffers m_90245263() {
        return this.trader.getOffers();
    }

    @Environment(EnvType.CLIENT)
    public boolean m_40457464() {
        return this.f_06411848;
    }
}

