package net.minecraft.screen;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.AnvilInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.inventory.slot.class_1423;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class AnvilScreenHandler extends ScreenHandler {
    private Inventory resultInventory = new CraftingResultInventory();
    private Inventory inventory = new AnvilInventory(this, "Repair", 2);
    private World world;
    private int field_5417;
    private int field_5418;
    private int field_5419;
    public int repairCost = 0;
    private int field_5420 = 0;
    private String field_5421;
    private final PlayerEntity player;

    public AnvilScreenHandler(PlayerInventory var1, World var2, int var3, int var4, int var5, PlayerEntity var6) {
        this.world = var2;
        this.field_5417 = var3;
        this.field_5418 = var4;
        this.field_5419 = var5;
        this.player = var6;
        this.addSlot(new Slot(this.inventory, 0, 27, 47));
        this.addSlot(new Slot(this.inventory, 1, 76, 47));
        this.addSlot(new class_1423(this, this.resultInventory, 2, 134, 47, var2, var3, var4, var5));

        for (int var7 = 0; var7 < 3; var7++) {
            for (int var8 = 0; var8 < 9; var8++) {
                this.addSlot(new Slot(var1, var8 + var7 * 9 + 9, 8 + var8 * 18, 84 + var7 * 18));
            }
        }

        for (int var9 = 0; var9 < 9; var9++) {
            this.addSlot(new Slot(var1, var9, 8 + var9 * 18, 142));
        }
    }

    @Override
    public void onContentChanged(Inventory var1) {
        super.onContentChanged(var1);
        if (var1 == this.inventory) {
            this.updateResult();
        }
    }

    public void updateResult() {
        ItemStack var1 = this.inventory.getInvStack(0);
        this.repairCost = 0;
        int var2 = 0;
        int var3 = 0;
        byte var4 = 0;
        if (var1 == null) {
            this.resultInventory.setInvStack(0, null);
            this.repairCost = 0;
        } else {
            ItemStack var5 = var1.copy();
            ItemStack var6 = this.inventory.getInvStack(1);
            Map var7 = EnchantmentHelper.get(var5);
            var3 += var1.getRepairCost() + (var6 == null ? 0 : var6.getRepairCost());
            this.field_5420 = 0;
            if (var6 != null) {
                if (var5.isDamageable() && Item.ITEMS[var5.id].canRepair(var1, var6)) {
                    int var20 = Math.min(var5.getDamage(), var5.getMaxDamage() / 4);
                    if (var20 <= 0) {
                        this.resultInventory.setInvStack(0, null);
                        this.repairCost = 0;
                        return;
                    }

                    int var23;
                    for (var23 = 0; var20 > 0 && var23 < var6.count; var23++) {
                        int var28 = var5.getDamage() - var20;
                        var5.setDamage(var28);
                        var2 += Math.max(1, var20 / 100) + var7.size();
                        var20 = Math.min(var5.getDamage(), var5.getMaxDamage() / 4);
                    }

                    this.field_5420 = var23;
                } else {
                    if (var5.id != var6.id || !var5.isDamageable()) {
                        this.resultInventory.setInvStack(0, null);
                        this.repairCost = 0;
                        return;
                    }

                    if (var5.isDamageable()) {
                        int var8 = var1.getMaxDamage() - var1.getDamage();
                        int var9 = var6.getMaxDamage() - var6.getDamage();
                        int var10 = var9 + var5.getMaxDamage() * 12 / 100;
                        int var11 = var8 + var10;
                        int var12 = var5.getMaxDamage() - var11;
                        if (var12 < 0) {
                            var12 = 0;
                        }

                        if (var12 < var5.getData()) {
                            var5.setDamage(var12);
                            var2 += Math.max(1, var10 / 100);
                        }
                    }

                    Map var19 = EnchantmentHelper.get(var6);

                    for (int var27 : var19.keySet()) {
                        Enchantment var30 = Enchantment.ALL_ENCHANTMENTS[var27];
                        int var32 = var7.containsKey(var27) ? (Integer)var7.get(var27) : 0;
                        int var13 = (Integer)var19.get(var27);
                        var13 = var32 == var13 ? ++var13 : Math.max(var13, var32);
                        int var14 = var13 - var32;
                        boolean var15 = true;

                        for (int var17 : var7.keySet()) {
                            if (var17 != var27 && !var30.differs(Enchantment.ALL_ENCHANTMENTS[var17])) {
                                var15 = false;
                                var2 += var14;
                            }
                        }

                        if (var15) {
                            if (var13 > var30.getMaximumLevel()) {
                                var13 = var30.getMaximumLevel();
                            }

                            var7.put(var27, var13);
                            byte var37 = 0;
                            switch (var30.getEnchantmentType()) {
                                case 1:
                                    var37 = 8;
                                    break;
                                case 2:
                                    var37 = 4;
                                case 3:
                                case 4:
                                case 6:
                                case 7:
                                case 8:
                                case 9:
                                default:
                                    break;
                                case 5:
                                    var37 = 2;
                                    break;
                                case 10:
                                    var37 = 1;
                            }

                            var2 += var37 * var14;
                        }
                    }
                }
            }

            if (this.field_5421 != null && !this.field_5421.equalsIgnoreCase(var1.getCustomName()) && this.field_5421.length() > 0) {
                var4 = (byte)(var1.isDamageable() ? 7 : var1.count * 5);
                var2 += var4;
                if (var1.hasCustomName()) {
                    var3 += var4 / 2;
                }

                var5.method_4622(this.field_5421);
            }

            int var21 = 0;

            for (int var29 : var7.keySet()) {
                Enchantment var31 = Enchantment.ALL_ENCHANTMENTS[var29];
                int var33 = (Integer)var7.get(var29);
                byte var36 = 0;
                var21++;
                switch (var31.getEnchantmentType()) {
                    case 1:
                        var36 = 8;
                        break;
                    case 2:
                        var36 = 4;
                    case 3:
                    case 4:
                    case 6:
                    case 7:
                    case 8:
                    case 9:
                    default:
                        break;
                    case 5:
                        var36 = 2;
                        break;
                    case 10:
                        var36 = 1;
                }

                var3 += var21 + var33 * var36;
            }

            this.repairCost = var3 + var2;
            if (var2 <= 0) {
                var5 = null;
            }

            if (var4 == var2 && var4 > 0 && this.repairCost >= 40) {
                System.out.println("Naming an item only, cost too high; giving discount to cap cost to 39 levels");
                this.repairCost = 39;
            }

            if (this.repairCost >= 40 && !this.player.abilities.creativeMode) {
                var5 = null;
            }

            if (var5 != null) {
                int var25 = var5.getRepairCost();
                if (var6 != null && var25 < var6.getRepairCost()) {
                    var25 = var6.getRepairCost();
                }

                if (var5.hasCustomName()) {
                    var25 -= 5;
                }

                if (var25 < 0) {
                    var25 = 0;
                }

                var25 += 2;
                var5.setRepairCost(var25);
                EnchantmentHelper.set(var7, var5);
            }

            this.resultInventory.setInvStack(0, var5);
            this.sendContentUpdates();
        }
    }

    @Override
    public void addListener(ScreenHandlerListener var1) {
        super.addListener(var1);
        var1.onScreenHandlerPropertyUpdate(this, 0, this.repairCost);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setProperty(int var1, int var2) {
        if (var1 == 0) {
            this.repairCost = var2;
        }
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        if (!this.world.isClient) {
            for (int var2 = 0; var2 < this.inventory.getInvSize(); var2++) {
                ItemStack var3 = this.inventory.removeInvStack(var2);
                if (var3 != null) {
                    var1.dropStack(var3);
                }
            }
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.world.getBlock(this.field_5417, this.field_5418, this.field_5419) != Block.ANVIL_BLOCK.id
            ? false
            : !(var1.squaredDistanceTo(this.field_5417 + 0.5, this.field_5418 + 0.5, this.field_5419 + 0.5) > 64.0);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 2) {
                if (!this.insertItem(var5, 3, 39, true)) {
                    return null;
                }

                var4.onStackChanged(var5, var3);
            } else if (var2 != 0 && var2 != 1) {
                if (var2 >= 3 && var2 < 39 && !this.insertItem(var5, 0, 2, false)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 3, 39, false)) {
                return null;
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

    public void rename(String var1) {
        this.field_5421 = var1;
        if (this.getSlot(2).hasStack()) {
            this.getSlot(2).getStack().method_4622(this.field_5421);
        }

        this.updateResult();
    }
}

