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
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EnchantingTableMenu extends InventoryMenu {
    public Inventory inventory = new EnchantingTableMenu__23613728(this, "Enchant", true, 2);
    private World world;
    private BlockPos pos;
    private Random random = new Random();
    public int seed;
    public int[] enchantingCosts = new int[3];
    public int[] enchantmentClues = new int[]{-1, -1, -1};

    @Environment(EnvType.CLIENT)
    public EnchantingTableMenu(PlayerInventory var1, World var2) {
        this(var1, var2, BlockPos.ORIGIN);
    }

    public EnchantingTableMenu(PlayerInventory var1, World var2, BlockPos var3) {
        this.world = var2;
        this.pos = var3;
        this.seed = var1.player.getEnchantingSeed();
        this.addSlot(new EnchantingTableMenu__49707295(this, this.inventory, 0, 15, 47));
        this.addSlot(new EnchantingTableMenu__11255427(this, this.inventory, 1, 35, 47));

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.addSlot(new InventorySlot(var1, var5 + var4 * 9 + 9, 8 + var5 * 18, 84 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new InventorySlot(var1, var6, 8 + var6 * 18, 142));
        }
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
        var1.onDataChanged(this, 0, this.enchantingCosts[0]);
        var1.onDataChanged(this, 1, this.enchantingCosts[1]);
        var1.onDataChanged(this, 2, this.enchantingCosts[2]);
        var1.onDataChanged(this, 3, this.seed & -16);
        var1.onDataChanged(this, 4, this.enchantmentClues[0]);
        var1.onDataChanged(this, 5, this.enchantmentClues[1]);
        var1.onDataChanged(this, 6, this.enchantmentClues[2]);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            InventoryMenuListener var2 = (InventoryMenuListener)this.listeners.get(var1);
            var2.onDataChanged(this, 0, this.enchantingCosts[0]);
            var2.onDataChanged(this, 1, this.enchantingCosts[1]);
            var2.onDataChanged(this, 2, this.enchantingCosts[2]);
            var2.onDataChanged(this, 3, this.seed & -16);
            var2.onDataChanged(this, 4, this.enchantmentClues[0]);
            var2.onDataChanged(this, 5, this.enchantmentClues[1]);
            var2.onDataChanged(this, 6, this.enchantmentClues[2]);
        }
    }

    @Override
    public void onContentsChanged(Inventory var1) {
        if (var1 == this.inventory) {
            ItemStack var2 = var1.getItem(0);
            if (var2 != null && var2.isEnchantable()) {
                if (!this.world.isClient) {
                    int var7 = 0;

                    for (int var4 = -1; var4 <= 1; var4++) {
                        for (int var5 = -1; var5 <= 1; var5++) {
                            if ((var4 != 0 || var5 != 0) && this.world.isAir(this.pos.add(var5, 0, var4)) && this.world.isAir(this.pos.add(var5, 1, var4))) {
                                if (this.world.getBlockState(this.pos.add(var5 * 2, 0, var4 * 2)).getBlock() == Blocks.BOOKSHELF) {
                                    var7++;
                                }

                                if (this.world.getBlockState(this.pos.add(var5 * 2, 1, var4 * 2)).getBlock() == Blocks.BOOKSHELF) {
                                    var7++;
                                }

                                if (var5 != 0 && var4 != 0) {
                                    if (this.world.getBlockState(this.pos.add(var5 * 2, 0, var4)).getBlock() == Blocks.BOOKSHELF) {
                                        var7++;
                                    }

                                    if (this.world.getBlockState(this.pos.add(var5 * 2, 1, var4)).getBlock() == Blocks.BOOKSHELF) {
                                        var7++;
                                    }

                                    if (this.world.getBlockState(this.pos.add(var5, 0, var4 * 2)).getBlock() == Blocks.BOOKSHELF) {
                                        var7++;
                                    }

                                    if (this.world.getBlockState(this.pos.add(var5, 1, var4 * 2)).getBlock() == Blocks.BOOKSHELF) {
                                        var7++;
                                    }
                                }
                            }
                        }
                    }

                    this.random.setSeed(this.seed);

                    for (int var8 = 0; var8 < 3; var8++) {
                        this.enchantingCosts[var8] = EnchantmentHelper.getRequiredXpLevel(this.random, var8, var7, var2);
                        this.enchantmentClues[var8] = -1;
                        if (this.enchantingCosts[var8] < var8 + 1) {
                            this.enchantingCosts[var8] = 0;
                        }
                    }

                    for (int var9 = 0; var9 < 3; var9++) {
                        if (this.enchantingCosts[var9] > 0) {
                            List var10 = this.getEnchantments(var2, var9, this.enchantingCosts[var9]);
                            if (var10 != null && !var10.isEmpty()) {
                                EnchantmentEntry var6 = (EnchantmentEntry)var10.get(this.random.nextInt(var10.size()));
                                this.enchantmentClues[var9] = var6.enchantment.id | var6.level << 8;
                            }
                        }
                    }

                    this.updateListeners();
                }
            } else {
                for (int var3 = 0; var3 < 3; var3++) {
                    this.enchantingCosts[var3] = 0;
                    this.enchantmentClues[var3] = -1;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        if (var1 >= 0 && var1 <= 2) {
            this.enchantingCosts[var1] = var2;
        } else if (var1 == 3) {
            this.seed = var2;
        } else if (var1 >= 4 && var1 <= 6) {
            this.enchantmentClues[var1 - 4] = var2;
        } else {
            super.setData(var1, var2);
        }
    }

    @Override
    public boolean onButtonClick(PlayerEntity var1, int var2) {
        ItemStack var3 = this.inventory.getItem(0);
        ItemStack var4 = this.inventory.getItem(1);
        int var5 = var2 + 1;
        if ((var4 == null || var4.size < var5) && !var1.abilities.creativeMode) {
            return false;
        }

        if (this.enchantingCosts[var2] > 0
            && var3 != null
            && (var1.xpLevel >= var5 && var1.xpLevel >= this.enchantingCosts[var2] || var1.abilities.creativeMode)) {
            if (!this.world.isClient) {
                List var6 = this.getEnchantments(var3, var2, this.enchantingCosts[var2]);
                boolean var7 = var3.getItem() == Items.BOOK;
                if (var6 != null) {
                    var1.applyEnchantmentCosts(var5);
                    if (var7) {
                        var3.setItem(Items.ENCHANTED_BOOK);
                    }

                    for (int var8 = 0; var8 < var6.size(); var8++) {
                        EnchantmentEntry var9 = (EnchantmentEntry)var6.get(var8);
                        if (var7) {
                            Items.ENCHANTED_BOOK.addEnchantment(var3, var9);
                        } else {
                            var3.addEnchantment(var9.enchantment, var9.level);
                        }
                    }

                    if (!var1.abilities.creativeMode) {
                        var4.size -= var5;
                        if (var4.size <= 0) {
                            this.inventory.setItem(1, null);
                        }
                    }

                    var1.incrementStat(Stats.ITEMS_ENCHANTED);
                    this.inventory.markDirty();
                    this.seed = var1.getEnchantingSeed();
                    this.onContentsChanged(this.inventory);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private List getEnchantments(ItemStack var1, int var2, int var3) {
        this.random.setSeed(this.seed + var2);
        List var4 = EnchantmentHelper.getEnchantmentEntries(this.random, var1, var3);
        if (var1.getItem() == Items.BOOK && var4 != null && var4.size() > 1) {
            var4.remove(this.random.nextInt(var4.size()));
        }

        return var4;
    }

    @Environment(EnvType.CLIENT)
    public int getLapisCount() {
        ItemStack var1 = this.inventory.getItem(1);
        return var1 == null ? 0 : var1.size;
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        if (!this.world.isClient) {
            for (int var2 = 0; var2 < this.inventory.getSize(); var2++) {
                ItemStack var3 = this.inventory.removeItemQuietly(var2);
                if (var3 != null) {
                    var1.dropItem(var3, false);
                }
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockState(this.pos).getBlock() != Blocks.ENCHANTING_TABLE
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.moveItem(var5, 2, 38, true)) {
                    return null;
                }
            } else if (var2 == 1) {
                if (!this.moveItem(var5, 2, 38, true)) {
                    return null;
                }
            } else if (var5.getItem() == Items.DYE && DyeColor.byMetadata(var5.getMetadata()) == DyeColor.BLUE) {
                if (!this.moveItem(var5, 1, 2, true)) {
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

