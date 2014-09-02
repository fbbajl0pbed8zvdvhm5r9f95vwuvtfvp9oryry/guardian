package net.minecraft.inventory;

import net.minecraft.block.entity.LockableScreenHandlerFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class DoubleInventory implements LockableScreenHandlerFactory {
    private String translationKey;
    private LockableScreenHandlerFactory mainInventory;
    private LockableScreenHandlerFactory secondaryInventory;

    public DoubleInventory(String var1, LockableScreenHandlerFactory var2, LockableScreenHandlerFactory var3) {
        this.translationKey = var1;
        if (var2 == null) {
            var2 = var3;
        }

        if (var3 == null) {
            var3 = var2;
        }

        this.mainInventory = var2;
        this.secondaryInventory = var3;
        if (var2.hasLock()) {
            var3.setLock(var2.getLock());
        } else if (var3.hasLock()) {
            var2.setLock(var3.getLock());
        }
    }

    @Override
    public int getInvSize() {
        return this.mainInventory.getInvSize() + this.secondaryInventory.getInvSize();
    }

    public boolean isPart(Inventory var1) {
        return this.mainInventory == var1 || this.secondaryInventory == var1;
    }

    @Override
    public String getTranslationKey() {
        if (this.mainInventory.hasCustomName()) {
            return this.mainInventory.getTranslationKey();
        } else {
            return this.secondaryInventory.hasCustomName() ? this.secondaryInventory.getTranslationKey() : this.translationKey;
        }
    }

    @Override
    public boolean hasCustomName() {
        return this.mainInventory.hasCustomName() || this.secondaryInventory.hasCustomName();
    }

    @Override
    public Text getName() {
        return this.hasCustomName() ? new LiteralText(this.getTranslationKey()) : new TranslatableText(this.getTranslationKey());
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 >= this.mainInventory.getInvSize()
            ? this.secondaryInventory.getInvStack(var1 - this.mainInventory.getInvSize())
            : this.mainInventory.getInvStack(var1);
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        return var1 >= this.mainInventory.getInvSize()
            ? this.secondaryInventory.takeInvStack(var1 - this.mainInventory.getInvSize(), var2)
            : this.mainInventory.takeInvStack(var1, var2);
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        return var1 >= this.mainInventory.getInvSize()
            ? this.secondaryInventory.removeInvStack(var1 - this.mainInventory.getInvSize())
            : this.mainInventory.removeInvStack(var1);
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        if (var1 >= this.mainInventory.getInvSize()) {
            this.secondaryInventory.setInvStack(var1 - this.mainInventory.getInvSize(), var2);
        } else {
            this.mainInventory.setInvStack(var1, var2);
        }
    }

    @Override
    public int getInvMaxStackAmount() {
        return this.mainInventory.getInvMaxStackAmount();
    }

    @Override
    public void markDirty() {
        this.mainInventory.markDirty();
        this.secondaryInventory.markDirty();
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.mainInventory.canPlayerUseInv(var1) && this.secondaryInventory.canPlayerUseInv(var1);
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
        this.mainInventory.onInvOpen(var1);
        this.secondaryInventory.onInvOpen(var1);
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
        this.mainInventory.onInvClose(var1);
        this.secondaryInventory.onInvClose(var1);
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public int getProperty(int var1) {
        return 0;
    }

    @Override
    public void setProperty(int var1, int var2) {
    }

    @Override
    public int getProperties() {
        return 0;
    }

    @Override
    public boolean hasLock() {
        return this.mainInventory.hasLock() || this.secondaryInventory.hasLock();
    }

    @Override
    public void setLock(ScreenHandlerLock var1) {
        this.mainInventory.setLock(var1);
        this.secondaryInventory.setLock(var1);
    }

    @Override
    public ScreenHandlerLock getLock() {
        return this.mainInventory.getLock();
    }

    @Override
    public String getId() {
        return this.mainInventory.getId();
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new ChestScreenHandler(var1, this, var2);
    }

    @Override
    public void clear() {
        this.mainInventory.clear();
        this.secondaryInventory.clear();
    }
}

