package net.minecraft.inventory.menu;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class AnvilMenu extends InventoryMenu {
    private Inventory resultInventory = new ResultInventory();
    private Inventory repairInventory = new AnvilMenu__50220959(this, "Repair", 2);
    private World world;
    private int x;
    private int y;
    private int z;
    public int repairCost = 0;
    private String itemName;

    public AnvilMenu(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        this.world = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.addSlot(new InventorySlot(this.repairInventory, 0, 25, 47));
        this.addSlot(new InventorySlot(this.repairInventory, 1, 80, 47));
        this.addSlot(new AnvilMenu__79481498(this, this.resultInventory, 0, 152, 47, var2, var3, var4, var5));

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
    public void onContentsChanged(Inventory var1) {
        super.onContentsChanged(var1);
        if (var1 == this.repairInventory) {
            this.updateResult();
        }
    }

    public void updateResult() {
        ItemStack var1 = this.repairInventory.getItem(0);
        this.repairCost = 0;
        int var2 = 0;
        int var3 = 0;
        if (var1 == null) {
            this.resultInventory.setItem(0, null);
            this.repairCost = 0;
        } else {
            ItemStack var4 = var1.copy();
            ItemStack var5 = this.repairInventory.getItem(1);
            Map var6 = EnchantmentHelper.getEnchantments(var4);
            var3 += var1.getRepairCost();
            if (var5 != null) {
                if (var4.id != var5.id) {
                    this.resultInventory.setItem(0, null);
                    this.repairCost = 0;
                    return;
                }

                if (var4.isDamageable()) {
                    int var7 = var1.getMaxDamage() - var1.getDamage();
                    int var8 = var5.getMaxDamage() - var5.getDamage();
                    int var9 = var8 + var4.getMaxDamage() * 10 / 100;
                    int var10 = var7 + var9;
                    int var11 = var4.getMaxDamage() - var10;
                    if (var11 < 0) {
                        var11 = 0;
                    }

                    if (var11 < var4.getMetadata()) {
                        var4.setDamage(var11);
                        var2 += Math.max(1, var9 / 100);
                    }
                }

                Map var18 = EnchantmentHelper.getEnchantments(var5);

                for (int var23 : var18.keySet()) {
                    Enchantment var25 = Enchantment.BY_ID[var23];
                    int var27 = var6.containsKey(var23) ? (Integer)var6.get(var23) : 0;
                    int var12 = (Integer)var18.get(var23);
                    var12 = var27 == var12 ? ++var12 : Math.max(var12, var27);
                    int var13 = var12 - var27;
                    boolean var14 = true;

                    for (int var16 : var6.keySet()) {
                        if (var16 != var23 && !var25.isCompatible(Enchantment.BY_ID[var16])) {
                            var14 = false;
                            var2 += var13;
                        }
                    }

                    if (var14) {
                        if (var12 > var25.getMaxLevel()) {
                            var12 = var25.getMaxLevel();
                        }

                        var6.put(var23, var12);
                        byte var32 = 0;
                        switch (var25.getType()) {
                            case 1:
                                var32 = 8;
                                break;
                            case 2:
                                var32 = 4;
                            case 3:
                            case 4:
                            case 6:
                            case 7:
                            case 8:
                            case 9:
                            default:
                                break;
                            case 5:
                                var32 = 2;
                                break;
                            case 10:
                                var32 = 1;
                        }

                        var2 += var32 * var13;
                    }
                }
            }

            if (this.itemName != null && !this.itemName.equalsIgnoreCase(var1.getHoverName())) {
                int var19 = var1.isDamageable() ? 15 : var1.size * 5;
                var2 += var19;
                if (var1.hasCustomHoverName()) {
                    var3 += var19 / 2;
                }

                var4.setName(this.itemName);
            }

            int var20 = 0;

            for (int var24 : var6.keySet()) {
                Enchantment var26 = Enchantment.BY_ID[var24];
                int var28 = (Integer)var6.get(var24);
                byte var31 = 0;
                var20++;
                switch (var26.getType()) {
                    case 1:
                        var31 = 8;
                        break;
                    case 2:
                        var31 = 4;
                    case 3:
                    case 4:
                    case 6:
                    case 7:
                    case 8:
                    case 9:
                    default:
                        break;
                    case 5:
                        var31 = 2;
                        break;
                    case 10:
                        var31 = 1;
                }

                var3 += var20 + var28 * var31;
            }

            this.repairCost = var3 + var2;
            if (var2 <= 0) {
                var4 = null;
            }

            if (this.repairCost >= 40) {
                var4 = null;
            }

            if (var4 != null) {
                var4.setRepairCost(var4.getRepairCost() + 2 + (var5 == null ? 0 : var5.getRepairCost() / 2));
                EnchantmentHelper.setEnchantments(var6, var4);
            }

            this.resultInventory.setItem(0, var4);
            this.updateListeners();
        }
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
        var1.onDataChanged(this, 0, this.repairCost);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        if (var1 == 0) {
            this.repairCost = var2;
        }
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        if (!this.world.isMultiplayer) {
            for (int var2 = 0; var2 < this.repairInventory.getSize(); var2++) {
                ItemStack var3 = this.repairInventory.removeItemQuietly(var2);
                if (var3 != null) {
                    var1.dropItem(var3);
                }
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlock(this.x, this.y, this.z) != Block.ANVIL.id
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
                    ((InventorySlot)this.slots.get(0)).setItem(new ItemStack(var5.id, 1, var5.getMetadata()));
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

    public void setItemName(String var1) {
        this.itemName = var1;
        this.updateResult();
    }
}

