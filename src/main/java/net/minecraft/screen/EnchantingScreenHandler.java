package net.minecraft.screen;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.EnchantingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.inventory.slot.class_1015;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class EnchantingScreenHandler extends ScreenHandler {
    public Inventory inventory = new EnchantingInventory(this, "Enchant", true, 1);
    private World world;
    private int field_4116;
    private int field_4117;
    private int field_4118;
    private Random random = new Random();
    public long field_4113;
    public int[] enchantmentId = new int[3];

    public EnchantingScreenHandler(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        this.world = var2;
        this.field_4116 = var3;
        this.field_4117 = var4;
        this.field_4118 = var5;
        this.addSlot(new class_1015(this, this.inventory, 0, 25, 47));

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var7 = 0; var7 < 9; var7++) {
                this.addSlot(new Slot(var1, var7 + var6 * 9 + 9, 8 + var7 * 18, 84 + var6 * 18));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.addSlot(new Slot(var1, var8, 8 + var8 * 18, 142));
        }
    }

    @Override
    public void addListener(ScreenHandlerListener var1) {
        super.addListener(var1);
        var1.onScreenHandlerPropertyUpdate(this, 0, this.enchantmentId[0]);
        var1.onScreenHandlerPropertyUpdate(this, 1, this.enchantmentId[1]);
        var1.onScreenHandlerPropertyUpdate(this, 2, this.enchantmentId[2]);
    }

    @Override
    public void sendContentUpdates() {
        super.sendContentUpdates();

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            ScreenHandlerListener var2 = (ScreenHandlerListener)this.listeners.get(var1);
            var2.onScreenHandlerPropertyUpdate(this, 0, this.enchantmentId[0]);
            var2.onScreenHandlerPropertyUpdate(this, 1, this.enchantmentId[1]);
            var2.onScreenHandlerPropertyUpdate(this, 2, this.enchantmentId[2]);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setProperty(int var1, int var2) {
        if (var1 >= 0 && var1 <= 2) {
            this.enchantmentId[var1] = var2;
        } else {
            super.setProperty(var1, var2);
        }
    }

    @Override
    public void onContentChanged(Inventory var1) {
        if (var1 == this.inventory) {
            ItemStack var2 = var1.getInvStack(0);
            if (var2 != null && var2.isEnchantable()) {
                this.field_4113 = this.random.nextLong();
                if (!this.world.isClient) {
                    int var6 = 0;

                    for (int var4 = -1; var4 <= 1; var4++) {
                        for (int var5 = -1; var5 <= 1; var5++) {
                            if ((var4 != 0 || var5 != 0)
                                && this.world.isAir(this.field_4116 + var5, this.field_4117, this.field_4118 + var4)
                                && this.world.isAir(this.field_4116 + var5, this.field_4117 + 1, this.field_4118 + var4)) {
                                if (this.world.getBlock(this.field_4116 + var5 * 2, this.field_4117, this.field_4118 + var4 * 2) == Blocks.BOOKSHELF) {
                                    var6++;
                                }

                                if (this.world.getBlock(this.field_4116 + var5 * 2, this.field_4117 + 1, this.field_4118 + var4 * 2) == Blocks.BOOKSHELF) {
                                    var6++;
                                }

                                if (var5 != 0 && var4 != 0) {
                                    if (this.world.getBlock(this.field_4116 + var5 * 2, this.field_4117, this.field_4118 + var4) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }

                                    if (this.world.getBlock(this.field_4116 + var5 * 2, this.field_4117 + 1, this.field_4118 + var4) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }

                                    if (this.world.getBlock(this.field_4116 + var5, this.field_4117, this.field_4118 + var4 * 2) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }

                                    if (this.world.getBlock(this.field_4116 + var5, this.field_4117 + 1, this.field_4118 + var4 * 2) == Blocks.BOOKSHELF) {
                                        var6++;
                                    }
                                }
                            }
                        }
                    }

                    for (int var7 = 0; var7 < 3; var7++) {
                        this.enchantmentId[var7] = EnchantmentHelper.calculateRequiredExperienceLevel(this.random, var7, var6, var2);
                    }

                    this.sendContentUpdates();
                }
            } else {
                for (int var3 = 0; var3 < 3; var3++) {
                    this.enchantmentId[var3] = 0;
                }
            }
        }
    }

    @Override
    public boolean onButtonClick(PlayerEntity var1, int var2) {
        ItemStack var3 = this.inventory.getInvStack(0);
        if (this.enchantmentId[var2] > 0 && var3 != null && (var1.experienceLevel >= this.enchantmentId[var2] || var1.abilities.creativeMode)) {
            if (!this.world.isClient) {
                List var4 = EnchantmentHelper.getEnchantmentInfoEntries(this.random, var3, this.enchantmentId[var2]);
                boolean var5 = var3.getItem() == Items.BOOK;
                if (var4 != null) {
                    var1.incrementXp(-this.enchantmentId[var2]);
                    if (var5) {
                        var3.setItem(Items.ENCHANTED_BOOK);
                    }

                    int var6 = var5 && var4.size() > 1 ? this.random.nextInt(var4.size()) : -1;

                    for (int var7 = 0; var7 < var4.size(); var7++) {
                        EnchantmentLevelEntry var8 = (EnchantmentLevelEntry)var4.get(var7);
                        if (!var5 || var7 != var6) {
                            if (var5) {
                                Items.ENCHANTED_BOOK.addEnchantment(var3, var8);
                            } else {
                                var3.addEnchantment(var8.enchantment, var8.level);
                            }
                        }
                    }

                    this.onContentChanged(this.inventory);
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
        if (!this.world.isClient) {
            ItemStack var2 = this.inventory.removeInvStack(0);
            if (var2 != null) {
                var1.dropItem(var2, false);
            }
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.world.getBlock(this.field_4116, this.field_4117, this.field_4118) != Blocks.ENCHANTING_TABLE
            ? false
            : !(var1.squaredDistanceTo(this.field_4116 + 0.5, this.field_4117 + 0.5, this.field_4118 + 0.5) > 64.0);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.insertItem(var5, 1, 37, true)) {
                    return null;
                }
            } else {
                if (((Slot)this.slots.get(0)).hasStack() || !((Slot)this.slots.get(0)).canInsert(var5)) {
                    return null;
                }

                if (var5.hasNbt() && var5.count == 1) {
                    ((Slot)this.slots.get(0)).setStack(var5.copy());
                    var5.count = 0;
                } else if (var5.count >= 1) {
                    ((Slot)this.slots.get(0)).setStack(new ItemStack(var5.getItem(), 1, var5.getData()));
                    var5.count--;
                }
            }

            if (var5.count == 0) {
                var4.setStack(null);
            } else {
                var4.markDirty();
            }

            if (var5.count == var3.count) {
                return null;
            }

            var4.onTakeItem(var1, var5);
        }

        return var3;
    }
}

