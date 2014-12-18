package net.minecraft.screen;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4552;
import net.minecraft.class_4553;
import net.minecraft.class_4554;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EnchantingScreenHandler extends ScreenHandler {
    public Inventory inventory = new class_4552(this, "Enchant", true, 2);
    private World world;
    private BlockPos pos;
    private Random random = new Random();
    public int enchantmentPower;
    public int[] enchantmentId = new int[3];
    public int[] enchantmentLevel = new int[]{-1, -1, -1};

    @Environment(EnvType.CLIENT)
    public EnchantingScreenHandler(PlayerInventory var1, World var2) {
        this(var1, var2, BlockPos.ORIGIN);
    }

    public EnchantingScreenHandler(PlayerInventory var1, World var2, BlockPos var3) {
        this.world = var2;
        this.pos = var3;
        this.enchantmentPower = var1.player.getEnchantmentTableSeed();
        this.addSlot(new class_4553(this, this.inventory, 0, 15, 47));
        this.addSlot(new class_4554(this, this.inventory, 1, 35, 47));

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.addSlot(new Slot(var1, var5 + var4 * 9 + 9, 8 + var5 * 18, 84 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new Slot(var1, var6, 8 + var6 * 18, 142));
        }
    }

    @Override
    public void addListener(ScreenHandlerListener var1) {
        super.addListener(var1);
        var1.onScreenHandlerPropertyUpdate(this, 0, this.enchantmentId[0]);
        var1.onScreenHandlerPropertyUpdate(this, 1, this.enchantmentId[1]);
        var1.onScreenHandlerPropertyUpdate(this, 2, this.enchantmentId[2]);
        var1.onScreenHandlerPropertyUpdate(this, 3, this.enchantmentPower & -16);
        var1.onScreenHandlerPropertyUpdate(this, 4, this.enchantmentLevel[0]);
        var1.onScreenHandlerPropertyUpdate(this, 5, this.enchantmentLevel[1]);
        var1.onScreenHandlerPropertyUpdate(this, 6, this.enchantmentLevel[2]);
    }

    @Override
    public void sendContentUpdates() {
        super.sendContentUpdates();

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            ScreenHandlerListener var2 = (ScreenHandlerListener)this.listeners.get(var1);
            var2.onScreenHandlerPropertyUpdate(this, 0, this.enchantmentId[0]);
            var2.onScreenHandlerPropertyUpdate(this, 1, this.enchantmentId[1]);
            var2.onScreenHandlerPropertyUpdate(this, 2, this.enchantmentId[2]);
            var2.onScreenHandlerPropertyUpdate(this, 3, this.enchantmentPower & -16);
            var2.onScreenHandlerPropertyUpdate(this, 4, this.enchantmentLevel[0]);
            var2.onScreenHandlerPropertyUpdate(this, 5, this.enchantmentLevel[1]);
            var2.onScreenHandlerPropertyUpdate(this, 6, this.enchantmentLevel[2]);
        }
    }

    @Override
    public void onContentChanged(Inventory var1) {
        if (var1 == this.inventory) {
            ItemStack var2 = var1.getInvStack(0);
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

                    this.random.setSeed(this.enchantmentPower);

                    for (int var8 = 0; var8 < 3; var8++) {
                        this.enchantmentId[var8] = EnchantmentHelper.calculateRequiredExperienceLevel(this.random, var8, var7, var2);
                        this.enchantmentLevel[var8] = -1;
                        if (this.enchantmentId[var8] < var8 + 1) {
                            this.enchantmentId[var8] = 0;
                        }
                    }

                    for (int var9 = 0; var9 < 3; var9++) {
                        if (this.enchantmentId[var9] > 0) {
                            List var10 = this.getRandomEnchantments(var2, var9, this.enchantmentId[var9]);
                            if (var10 != null && !var10.isEmpty()) {
                                EnchantmentLevelEntry var6 = (EnchantmentLevelEntry)var10.get(this.random.nextInt(var10.size()));
                                this.enchantmentLevel[var9] = var6.enchantment.id | var6.level << 8;
                            }
                        }
                    }

                    this.sendContentUpdates();
                }
            } else {
                for (int var3 = 0; var3 < 3; var3++) {
                    this.enchantmentId[var3] = 0;
                    this.enchantmentLevel[var3] = -1;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setProperty(int var1, int var2) {
        if (var1 >= 0 && var1 <= 2) {
            this.enchantmentId[var1] = var2;
        } else if (var1 == 3) {
            this.enchantmentPower = var2;
        } else if (var1 >= 4 && var1 <= 6) {
            this.enchantmentLevel[var1 - 4] = var2;
        } else {
            super.setProperty(var1, var2);
        }
    }

    @Override
    public boolean onButtonClick(PlayerEntity var1, int var2) {
        ItemStack var3 = this.inventory.getInvStack(0);
        ItemStack var4 = this.inventory.getInvStack(1);
        int var5 = var2 + 1;
        if ((var4 == null || var4.count < var5) && !var1.abilities.creativeMode) {
            return false;
        }

        if (this.enchantmentId[var2] > 0
            && var3 != null
            && (var1.experienceLevel >= var5 && var1.experienceLevel >= this.enchantmentId[var2] || var1.abilities.creativeMode)) {
            if (!this.world.isClient) {
                List var6 = this.getRandomEnchantments(var3, var2, this.enchantmentId[var2]);
                boolean var7 = var3.getItem() == Items.BOOK;
                if (var6 != null) {
                    var1.decrementXp(var5);
                    if (var7) {
                        var3.setItem(Items.ENCHANTED_BOOK);
                    }

                    for (int var8 = 0; var8 < var6.size(); var8++) {
                        EnchantmentLevelEntry var9 = (EnchantmentLevelEntry)var6.get(var8);
                        if (var7) {
                            Items.ENCHANTED_BOOK.addEnchantment(var3, var9);
                        } else {
                            var3.addEnchantment(var9.enchantment, var9.level);
                        }
                    }

                    if (!var1.abilities.creativeMode) {
                        var4.count -= var5;
                        if (var4.count <= 0) {
                            this.inventory.setInvStack(1, null);
                        }
                    }

                    var1.incrementStat(Stats.ITEM_ENCHANTED);
                    this.inventory.markDirty();
                    this.enchantmentPower = var1.getEnchantmentTableSeed();
                    this.onContentChanged(this.inventory);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private List getRandomEnchantments(ItemStack var1, int var2, int var3) {
        this.random.setSeed(this.enchantmentPower + var2);
        List var4 = EnchantmentHelper.getEnchantmentInfoEntries(this.random, var1, var3);
        if (var1.getItem() == Items.BOOK && var4 != null && var4.size() > 1) {
            var4.remove(this.random.nextInt(var4.size()));
        }

        return var4;
    }

    @Environment(EnvType.CLIENT)
    public int getLapisCount() {
        ItemStack var1 = this.inventory.getInvStack(1);
        return var1 == null ? 0 : var1.count;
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
        return this.world.getBlockState(this.pos).getBlock() != Blocks.ENCHANTING_TABLE
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.insertItem(var5, 2, 38, true)) {
                    return null;
                }
            } else if (var2 == 1) {
                if (!this.insertItem(var5, 2, 38, true)) {
                    return null;
                }
            } else if (var5.getItem() == Items.DYE && DyeColor.getById(var5.getData()) == DyeColor.BLUE) {
                if (!this.insertItem(var5, 1, 2, true)) {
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

