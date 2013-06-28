package net.minecraft.village;

import net.minecraft.entity.data.Trader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public class TraderInventory implements Inventory {
    private final Trader trader;
    private ItemStack[] inventory = new ItemStack[3];
    private final PlayerEntity player;
    private TradeOffer tradeOffer;
    private int field_4137;

    public TraderInventory(PlayerEntity var1, Trader var2) {
        this.player = var1;
        this.trader = var2;
    }

    @Override
    public int getInvSize() {
        return this.inventory.length;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.inventory[var1];
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (var1 == 2) {
                ItemStack var5 = this.inventory[var1];
                this.inventory[var1] = null;
                return var5;
            }

            if (this.inventory[var1].count <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                if (this.method_3282(var1)) {
                    this.updateRecipes();
                }

                return var4;
            } else {
                ItemStack var3 = this.inventory[var1].split(var2);
                if (this.inventory[var1].count == 0) {
                    this.inventory[var1] = null;
                }

                if (this.method_3282(var1)) {
                    this.updateRecipes();
                }

                return var3;
            }
        } else {
            return null;
        }
    }

    private boolean method_3282(int var1) {
        return var1 == 0 || var1 == 1;
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.inventory[var1] != null) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.inventory[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }

        if (this.method_3282(var1)) {
            this.updateRecipes();
        }
    }

    @Override
    public String getInvName() {
        return "mob.villager";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.trader.getCurrentCustomer() == var1;
    }

    @Override
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void markDirty() {
        this.updateRecipes();
    }

    public void updateRecipes() {
        this.tradeOffer = null;
        ItemStack var1 = this.inventory[0];
        ItemStack var2 = this.inventory[1];
        if (var1 == null) {
            var1 = var2;
            var2 = null;
        }

        if (var1 == null) {
            this.setInvStack(2, null);
        } else {
            TraderOfferList var3 = this.trader.getOffers(this.player);
            if (var3 != null) {
                TradeOffer var4 = var3.getValidRecipe(var1, var2, this.field_4137);
                if (var4 != null && !var4.isDisabled()) {
                    this.tradeOffer = var4;
                    this.setInvStack(2, var4.getResult().copy());
                } else if (var2 != null) {
                    var4 = var3.getValidRecipe(var2, var1, this.field_4137);
                    if (var4 != null && !var4.isDisabled()) {
                        this.tradeOffer = var4;
                        this.setInvStack(2, var4.getResult().copy());
                    } else {
                        this.setInvStack(2, null);
                    }
                } else {
                    this.setInvStack(2, null);
                }
            }
        }

        this.trader.method_5501(this.getInvStack(2));
    }

    public TradeOffer getTradeOffer() {
        return this.tradeOffer;
    }

    public void setRecipeIndex(int var1) {
        this.field_4137 = var1;
        this.updateRecipes();
    }
}

