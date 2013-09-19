package net.minecraft.inventory.menu;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class EnchantingTableMenu extends InventoryMenu {
    public Inventory inventory = new EnchantingTableMenu__23613728(this, "Enchant", true, 1);
    private World world;
    private int x;
    private int y;
    private int z;
    private Random random = new Random();
    public long seed;
    public int[] enchantingCosts = new int[3];

    public EnchantingTableMenu(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        this.world = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.addSlot(new EnchantingTableMenu__49707295(this, this.inventory, 0, 25, 47));

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var7 = 0; var7 < 9; var7++) {
                this.addSlot(new InventorySlot(var1, var7 + var6 * 9 + 9, 8 + var7 * 18, 84 + var6 * 18));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.addSlot(new InventorySlot(var1, var8, 8 + var8 * 18, 142));
        }
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
        var1.onDataChanged(this, 0, this.enchantingCosts[0]);
        var1.onDataChanged(this, 1, this.enchantingCosts[1]);
        var1.onDataChanged(this, 2, this.enchantingCosts[2]);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            InventoryMenuListener var2 = (InventoryMenuListener)this.listeners.get(var1);
            var2.onDataChanged(this, 0, this.enchantingCosts[0]);
            var2.onDataChanged(this, 1, this.enchantingCosts[1]);
            var2.onDataChanged(this, 2, this.enchantingCosts[2]);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        if (var1 >= 0 && var1 <= 2) {
            this.enchantingCosts[var1] = var2;
        } else {
            super.setData(var1, var2);
        }
    }

    @Override
    public void onContentsChanged(Inventory var1) {
        if (var1 == this.inventory) {
            ItemStack var2 = var1.getItem(0);
            if (var2 != null && var2.isEnchantable()) {
                this.seed = this.random.nextLong();
                if (!this.world.isMultiplayer) {
                    int var6 = 0;

                    for (int var4 = -1; var4 <= 1; var4++) {
                        for (int var5 = -1; var5 <= 1; var5++) {
                            if ((var4 != 0 || var5 != 0)
                                && this.world.isAir(this.x + var5, this.y, this.z + var4)
                                && this.world.isAir(this.x + var5, this.y + 1, this.z + var4)) {
                                if (this.world.getBlock(this.x + var5 * 2, this.y, this.z + var4 * 2) == Blocks.BOOKSHELF) {
                                    var6++;
                                }

                                if (this.world.getBlock(this.x + var5 * 2, this.y + 1, this.z + var4 * 2) == Blocks.BOOKSHELF) {
                                    var6++;
                                }

                                if (var5 != 0 && var4 != 0) {
                                    if (this.world.getBlock(this.x + var5 * 2, this.y, this.z + var4) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }

                                    if (this.world.getBlock(this.x + var5 * 2, this.y + 1, this.z + var4) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }

                                    if (this.world.getBlock(this.x + var5, this.y, this.z + var4 * 2) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }

                                    if (this.world.getBlock(this.x + var5, this.y + 1, this.z + var4 * 2) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }
                                }
                            }
                        }
                    }

                    for (int var7 = 0; var7 < 3; var7++) {
                        this.enchantingCosts[var7] = EnchantmentHelper.getRequiredXpLevel(this.random, var7, var6, var2);
                    }

                    this.updateListeners();
                }
            } else {
                for (int var3 = 0; var3 < 3; var3++) {
                    this.enchantingCosts[var3] = 0;
                }
            }
        }
    }

    @Override
    public boolean onButtonClick(PlayerEntity var1, int var2) {
        ItemStack var3 = this.inventory.getItem(0);
        if (this.enchantingCosts[var2] > 0 && var3 != null && (var1.xpLevel >= this.enchantingCosts[var2] || var1.abilities.creativeMode)) {
            if (!this.world.isMultiplayer) {
                List var4 = EnchantmentHelper.getEnchantmentEntries(this.random, var3, this.enchantingCosts[var2]);
                boolean var5 = var3.getItem() == Items.BOOK;
                if (var4 != null) {
                    var1.addXp(-this.enchantingCosts[var2]);
                    if (var5) {
                        var3.setItem(Items.ENCHANTED_BOOK);
                    }

                    int var6 = var5 && var4.size() > 1 ? this.random.nextInt(var4.size()) : -1;

                    for (int var7 = 0; var7 < var4.size(); var7++) {
                        EnchantmentEntry var8 = (EnchantmentEntry)var4.get(var7);
                        if (!var5 || var7 != var6) {
                            if (var5) {
                                Items.ENCHANTED_BOOK.addEnchantment(var3, var8);
                            } else {
                                var3.addEnchantment(var8.enchantment, var8.level);
                            }
                        }
                    }

                    this.onContentsChanged(this.inventory);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        if (!this.world.isMultiplayer) {
            ItemStack var2 = this.inventory.removeItemQuietly(0);
            if (var2 != null) {
                var1.dropItem(var2, false);
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlock(this.x, this.y, this.z) != Blocks.ENCHANTING_TABLE
            ? false
            : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.moveItem(var5, 1, 37, true)) {
                    return null;
                }
            } else {
                if (((InventorySlot)this.slots.get(0)).hasItem() || !((InventorySlot)this.slots.get(0)).isItemAllowed(var5)) {
                    return null;
                }

                if (var5.hasNbt() && var5.size == 1) {
                    ((InventorySlot)this.slots.get(0)).setItem(var5.copy());
                    var5.size = 0;
                } else if (var5.size >= 1) {
                    ((InventorySlot)this.slots.get(0)).setItem(new ItemStack(var5.getItem(), 1, var5.getMetadata()));
                    var5.size--;
                }
            }

            if (var5.size == 0) {
                var4.setItem(null);
            } else {
                var4.markDirty();
            }

            if (var5.size == var3.size) {
                return null;
            }

            var4.onItemRemoved(var1, var5);
        }

        return var3;
    }
}

