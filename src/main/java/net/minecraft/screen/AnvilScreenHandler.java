package net.minecraft.screen;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.AnvilInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.inventory.slot.class_1423;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilScreenHandler extends ScreenHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private Inventory resultInventory = new CraftingResultInventory();
    private Inventory inventory = new AnvilInventory(this, "Repair", true, 2);
    private World world;
    private int field_5417;
    private int field_5418;
    private int field_5419;
    public int repairCost;
    private int field_5420;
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
            boolean var8 = false;
            var3 += var1.getRepairCost() + (var6 == null ? 0 : var6.getRepairCost());
            this.field_5420 = 0;
            if (var6 != null) {
                var8 = var6.getItem() == Items.ENCHANTED_BOOK && Items.ENCHANTED_BOOK.getEnchantmentNbt(var6).size() > 0;
                if (var5.isDamageable() && var5.getItem().canRepair(var1, var6)) {
                    int var21 = Math.min(var5.getDamage(), var5.getMaxDamage() / 4);
                    if (var21 <= 0) {
                        this.resultInventory.setInvStack(0, null);
                        this.repairCost = 0;
                        return;
                    }

                    int var24;
                    for (var24 = 0; var21 > 0 && var24 < var6.count; var24++) {
                        int var29 = var5.getDamage() - var21;
                        var5.setDamage(var29);
                        var2 += Math.max(1, var21 / 100) + var7.size();
                        var21 = Math.min(var5.getDamage(), var5.getMaxDamage() / 4);
                    }

                    this.field_5420 = var24;
                } else {
                    if (!var8 && (var5.getItem() != var6.getItem() || !var5.isDamageable())) {
                        this.resultInventory.setInvStack(0, null);
                        this.repairCost = 0;
                        return;
                    }

                    if (var5.isDamageable() && !var8) {
                        int var9 = var1.getMaxDamage() - var1.getDamage();
                        int var10 = var6.getMaxDamage() - var6.getDamage();
                        int var11 = var10 + var5.getMaxDamage() * 12 / 100;
                        int var12 = var9 + var11;
                        int var13 = var5.getMaxDamage() - var12;
                        if (var13 < 0) {
                            var13 = 0;
                        }

                        if (var13 < var5.getData()) {
                            var5.setDamage(var13);
                            var2 += Math.max(1, var11 / 100);
                        }
                    }

                    Map var20 = EnchantmentHelper.get(var6);

                    for (int var28 : var20.keySet()) {
                        Enchantment var31 = Enchantment.ALL_ENCHANTMENTS[var28];
                        int var33 = var7.containsKey(var28) ? (Integer)var7.get(var28) : 0;
                        int var14 = (Integer)var20.get(var28);
                        var14 = var33 == var14 ? ++var14 : Math.max(var14, var33);
                        int var15 = var14 - var33;
                        boolean var16 = var31.isAcceptableItem(var1);
                        if (this.player.abilities.creativeMode || var1.getItem() == Items.ENCHANTED_BOOK) {
                            var16 = true;
                        }

                        for (int var18 : var7.keySet()) {
                            if (var18 != var28 && !var31.differs(Enchantment.ALL_ENCHANTMENTS[var18])) {
                                var16 = false;
                                var2 += var15;
                            }
                        }

                        if (var16) {
                            if (var14 > var31.getMaximumLevel()) {
                                var14 = var31.getMaximumLevel();
                            }

                            var7.put(var28, var14);
                            int var38 = 0;
                            switch (var31.getEnchantmentType()) {
                                case 1:
                                    var38 = 8;
                                    break;
                                case 2:
                                    var38 = 4;
                                case 3:
                                case 4:
                                case 6:
                                case 7:
                                case 8:
                                case 9:
                                default:
                                    break;
                                case 5:
                                    var38 = 2;
                                    break;
                                case 10:
                                    var38 = 1;
                            }

                            if (var8) {
                                var38 = Math.max(1, var38 / 2);
                            }

                            var2 += var38 * var15;
                        }
                    }
                }
            }

            if (StringUtils.isBlank(this.field_5421)) {
                if (var1.hasCustomName()) {
                    var4 = (byte)(var1.isDamageable() ? 7 : var1.count * 5);
                    var2 += var4;
                    var5.removeCustomName();
                }
            } else if (!this.field_5421.equals(var1.getCustomName())) {
                var4 = (byte)(var1.isDamageable() ? 7 : var1.count * 5);
                var2 += var4;
                if (var1.hasCustomName()) {
                    var3 += var4 / 2;
                }

                var5.setCustomName(this.field_5421);
            }

            int var22 = 0;

            for (int var30 : var7.keySet()) {
                Enchantment var32 = Enchantment.ALL_ENCHANTMENTS[var30];
                int var34 = (Integer)var7.get(var30);
                int var37 = 0;
                var22++;
                switch (var32.getEnchantmentType()) {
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

                if (var8) {
                    var37 = Math.max(1, var37 / 2);
                }

                var3 += var22 + var34 * var37;
            }

            if (var8) {
                var3 = Math.max(1, var3 / 2);
            }

            this.repairCost = var3 + var2;
            if (var2 <= 0) {
                var5 = null;
            }

            if (var4 == var2 && var4 > 0 && this.repairCost >= 40) {
                this.repairCost = 39;
            }

            if (this.repairCost >= 40 && !this.player.abilities.creativeMode) {
                var5 = null;
            }

            if (var5 != null) {
                int var26 = var5.getRepairCost();
                if (var6 != null && var26 < var6.getRepairCost()) {
                    var26 = var6.getRepairCost();
                }

                if (var5.hasCustomName()) {
                    var26 -= 9;
                }

                if (var26 < 0) {
                    var26 = 0;
                }

                var26 += 2;
                var5.setRepairCost(var26);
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
                    var1.dropItem(var3, false);
                }
            }
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.world.getBlock(this.field_5417, this.field_5418, this.field_5419) != Blocks.ANVIL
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
            ItemStack var2 = this.getSlot(2).getStack();
            if (StringUtils.isBlank(var1)) {
                var2.removeCustomName();
            } else {
                var2.setCustomName(this.field_5421);
            }
        }

        this.updateResult();
    }
}

