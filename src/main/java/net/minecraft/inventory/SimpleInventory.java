package net.minecraft.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class SimpleInventory implements Inventory {
    private String name;
    private int size;
    private ItemStack[] inventory;
    private List listeners;
    private boolean hasCustomName;

    public SimpleInventory(String var1, boolean var2, int var3) {
        this.name = var1;
        this.hasCustomName = var2;
        this.size = var3;
        this.inventory = new ItemStack[var3];
    }

    @Environment(EnvType.CLIENT)
    public SimpleInventory(Text var1, int var2) {
        this(var1.asUnformattedString(), true, var2);
    }

    public void addListener(SimpleInventoryListener var1) {
        if (this.listeners == null) {
            this.listeners = Lists.newArrayList();
        }

        this.listeners.add(var1);
    }

    public void removeListener(SimpleInventoryListener var1) {
        this.listeners.remove(var1);
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 >= 0 && var1 < this.inventory.length ? this.inventory[var1] : null;
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (this.inventory[var1].count <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                this.markDirty();
                return var4;
            }

            ItemStack var3 = this.inventory[var1].split(var2);
            if (this.inventory[var1].count == 0) {
                this.inventory[var1] = null;
            }

            this.markDirty();
            return var3;
        } else {
            return null;
        }
    }

    public ItemStack fillInventoryWith(ItemStack var1) {
        ItemStack var2 = var1.copy();

        for (int var3 = 0; var3 < this.size; var3++) {
            ItemStack var4 = this.getInvStack(var3);
            if (var4 == null) {
                this.setInvStack(var3, var2);
                this.markDirty();
                return null;
            }

            if (ItemStack.equalsIgnoreNbt(var4, var2)) {
                int var5 = Math.min(this.getInvMaxStackAmount(), var4.getMaxCount());
                int var6 = Math.min(var2.count, var5 - var4.count);
                if (var6 > 0) {
                    var4.count += var6;
                    var2.count -= var6;
                    if (var2.count <= 0) {
                        this.markDirty();
                        return null;
                    }
                }
            }
        }

        if (var2.count != var1.count) {
            this.markDirty();
        }

        return var2;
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

        this.markDirty();
    }

    @Override
    public int getInvSize() {
        return this.size;
    }

    @Override
    public String getTranslationKey() {
        return this.name;
    }

    @Override
    public boolean hasCustomName() {
        return this.hasCustomName;
    }

    public void setName(String var1) {
        this.hasCustomName = true;
        this.name = var1;
    }

    @Override
    public Text getName() {
        return this.hasCustomName() ? new LiteralText(this.getTranslationKey()) : new TranslatableText(this.getTranslationKey());
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public void markDirty() {
        if (this.listeners != null) {
            for (int var1 = 0; var1 < this.listeners.size(); var1++) {
                ((SimpleInventoryListener)this.listeners.get(var1)).onChanged(this);
            }
        }
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return true;
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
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
    public void clear() {
        for (int var1 = 0; var1 < this.inventory.length; var1++) {
            this.inventory[var1] = null;
        }
    }
}

