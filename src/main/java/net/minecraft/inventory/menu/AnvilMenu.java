package net.minecraft.inventory.menu;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilMenu extends InventoryMenu {
    private static final Logger LOGGER = LogManager.getLogger();
    private Inventory resultInventory = new ResultInventory();
    private Inventory repairInventory = new SimpleInventory("Repair", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            AnvilMenu.this.onContentsChanged(this);
        }
    };
    private World world;
    private BlockPos pos;
    public int repairCost;
    private int minRepairItemCount;
    private String itemName;
    private final PlayerEntity player;

    @Environment(EnvType.CLIENT)
    public AnvilMenu(PlayerInventory playerInventory, World world, PlayerEntity playerEntity) {
        this(playerInventory, world, BlockPos.ORIGIN, playerEntity);
    }

    public AnvilMenu(PlayerInventory playerInventory, final World world, final BlockPos blockPos, PlayerEntity playerEntity) {
        this.pos = blockPos;
        this.world = world;
        this.player = playerEntity;
        this.addSlot(new InventorySlot(this.repairInventory, 0, 27, 47));
        this.addSlot(new InventorySlot(this.repairInventory, 1, 76, 47));
        this.addSlot(
            new InventorySlot(this.resultInventory, 2, 134, 47) {
                @Override
                public boolean isItemAllowed(ItemStack itemStack) {
                    return false;
                }

                @Override
                public boolean canPickUp(PlayerEntity playerEntity) {
                    return (playerEntity.abilities.creativeMode || playerEntity.xpLevel >= AnvilMenu.this.repairCost)
                        && AnvilMenu.this.repairCost > 0
                        && this.hasItem();
                }

                @Override
                public void onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                    if (!playerEntity.abilities.creativeMode) {
                        playerEntity.addXp(-AnvilMenu.this.repairCost);
                    }

                    AnvilMenu.this.repairInventory.setItem(0, null);
                    if (AnvilMenu.this.minRepairItemCount > 0) {
                        ItemStack itemStack2 = AnvilMenu.this.repairInventory.getItem(1);
                        if (itemStack2 != null && itemStack2.size > AnvilMenu.this.minRepairItemCount) {
                            itemStack2.size = itemStack2.size - AnvilMenu.this.minRepairItemCount;
                            AnvilMenu.this.repairInventory.setItem(1, itemStack2);
                        } else {
                            AnvilMenu.this.repairInventory.setItem(1, null);
                        }
                    } else {
                        AnvilMenu.this.repairInventory.setItem(1, null);
                    }

                    AnvilMenu.this.repairCost = 0;
                    BlockState blockState = world.getBlockState(blockPos);
                    if (!playerEntity.abilities.creativeMode
                        && !world.isClient
                        && blockState.getBlock() == Blocks.ANVIL
                        && playerEntity.getRandom().nextFloat() < 0.12F) {
                        int i = blockState.get(AnvilBlock.DAMAGE);
                        if (++i > 2) {
                            world.removeBlock(blockPos);
                            world.doEvent(1020, blockPos, 0);
                        } else {
                            world.setBlockState(blockPos, blockState.set(AnvilBlock.DAMAGE, i), 2);
                            world.doEvent(1021, blockPos, 0);
                        }
                    } else if (!world.isClient) {
                        world.doEvent(1021, blockPos, 0);
                    }
                }
            }
        );

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new InventorySlot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; k++) {
            this.addSlot(new InventorySlot(playerInventory, k, 8 + k * 18, 142));
        }
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        super.onContentsChanged(inventory);
        if (inventory == this.repairInventory) {
            this.updateResult();
        }
    }

    public void updateResult() {
        int i = 0;
        int j = 1;
        int k = 1;
        int l = 1;
        int m = 2;
        int n = 1;
        int o = 1;
        ItemStack itemStack = this.repairInventory.getItem(0);
        this.repairCost = 1;
        int p = 0;
        int q = 0;
        int r = 0;
        if (itemStack == null) {
            this.resultInventory.setItem(0, null);
            this.repairCost = 0;
        } else {
            ItemStack itemStack2 = itemStack.copy();
            ItemStack itemStack3 = this.repairInventory.getItem(1);
            Map<Integer, Integer> map = EnchantmentHelper.getEnchantments(itemStack2);
            boolean bl = false;
            q += itemStack.getRepairCost() + (itemStack3 == null ? 0 : itemStack3.getRepairCost());
            this.minRepairItemCount = 0;
            if (itemStack3 != null) {
                bl = itemStack3.getItem() == Items.ENCHANTED_BOOK && Items.ENCHANTED_BOOK.getStoredEnchantments(itemStack3).size() > 0;
                if (itemStack2.isDamageable() && itemStack2.getItem().isRepairable(itemStack, itemStack3)) {
                    int s = Math.min(itemStack2.getDamage(), itemStack2.getMaxDamage() / 4);
                    if (s <= 0) {
                        this.resultInventory.setItem(0, null);
                        this.repairCost = 0;
                        return;
                    }

                    int t;
                    for (t = 0; s > 0 && t < itemStack3.size; t++) {
                        int u = itemStack2.getDamage() - s;
                        itemStack2.setDamage(u);
                        p++;
                        s = Math.min(itemStack2.getDamage(), itemStack2.getMaxDamage() / 4);
                    }

                    this.minRepairItemCount = t;
                } else {
                    if (!bl && (itemStack2.getItem() != itemStack3.getItem() || !itemStack2.isDamageable())) {
                        this.resultInventory.setItem(0, null);
                        this.repairCost = 0;
                        return;
                    }

                    if (itemStack2.isDamageable() && !bl) {
                        int v = itemStack.getMaxDamage() - itemStack.getDamage();
                        int w = itemStack3.getMaxDamage() - itemStack3.getDamage();
                        int x = w + itemStack2.getMaxDamage() * 12 / 100;
                        int y = v + x;
                        int z = itemStack2.getMaxDamage() - y;
                        if (z < 0) {
                            z = 0;
                        }

                        if (z < itemStack2.getMetadata()) {
                            itemStack2.setDamage(z);
                            p += 2;
                        }
                    }

                    Map<Integer, Integer> map2 = EnchantmentHelper.getEnchantments(itemStack3);

                    for (int ab : map2.keySet()) {
                        Enchantment enchantment = Enchantment.byId(ab);
                        if (enchantment != null) {
                            int bb = map.containsKey(ab) ? map.get(ab) : 0;
                            int cb = map2.get(ab);
                            cb = bb == cb ? ++cb : Math.max(cb, bb);
                            boolean bl2 = enchantment.canEnchant(itemStack);
                            if (this.player.abilities.creativeMode || itemStack.getItem() == Items.ENCHANTED_BOOK) {
                                bl2 = true;
                            }

                            for (int db : map.keySet()) {
                                if (db != ab && !enchantment.isCompatible(Enchantment.byId(db))) {
                                    bl2 = false;
                                    p++;
                                }
                            }

                            if (bl2) {
                                if (cb > enchantment.getMaxLevel()) {
                                    cb = enchantment.getMaxLevel();
                                }

                                map.put(ab, cb);
                                int eb = 0;
                                switch (enchantment.getType()) {
                                    case 1:
                                        eb = 8;
                                        break;
                                    case 2:
                                        eb = 4;
                                    case 3:
                                    case 4:
                                    case 6:
                                    case 7:
                                    case 8:
                                    case 9:
                                    default:
                                        break;
                                    case 5:
                                        eb = 2;
                                        break;
                                    case 10:
                                        eb = 1;
                                }

                                if (bl) {
                                    eb = Math.max(1, eb / 2);
                                }

                                p += eb * cb;
                            }
                        }
                    }
                }
            }

            if (StringUtils.isBlank(this.itemName)) {
                if (itemStack.hasCustomHoverName()) {
                    r = 1;
                    p += r;
                    itemStack2.resetHoverName();
                }
            } else if (!this.itemName.equals(itemStack.getHoverName())) {
                r = 1;
                p += r;
                itemStack2.setHoverName(this.itemName);
            }

            this.repairCost = q + p;
            if (p <= 0) {
                itemStack2 = null;
            }

            if (r == p && r > 0 && this.repairCost >= 40) {
                this.repairCost = 39;
            }

            if (this.repairCost >= 40 && !this.player.abilities.creativeMode) {
                itemStack2 = null;
            }

            if (itemStack2 != null) {
                int fb = itemStack2.getRepairCost();
                if (itemStack3 != null && fb < itemStack3.getRepairCost()) {
                    fb = itemStack3.getRepairCost();
                }

                fb = fb * 2 + 1;
                itemStack2.setRepairCost(fb);
                EnchantmentHelper.setEnchantments(map, itemStack2);
            }

            this.resultInventory.setItem(0, itemStack2);
            this.updateListeners();
        }
    }

    @Override
    public void addListener(InventoryMenuListener inventoryMenuListener) {
        super.addListener(inventoryMenuListener);
        inventoryMenuListener.onDataChanged(this, 0, this.repairCost);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int i, int j) {
        if (i == 0) {
            this.repairCost = j;
        }
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!this.world.isClient) {
            for (int i = 0; i < this.repairInventory.getSize(); i++) {
                ItemStack itemStack = this.repairInventory.removeItemQuietly(i);
                if (itemStack != null) {
                    playerEntity.dropItem(itemStack, false);
                }
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockState(this.pos).getBlock() != Blocks.ANVIL
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = null;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return null;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 0 && i != 1) {
                if (i >= 3 && i < 39 && !this.moveItem(itemStack2, 0, 2, false)) {
                    return null;
                }
            } else if (!this.moveItem(itemStack2, 3, 39, false)) {
                return null;
            }

            if (itemStack2.size == 0) {
                inventorySlot.setItem(null);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.size == itemStack.size) {
                return null;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }

    public void setItemName(String string) {
        this.itemName = string;
        if (this.getSlot(2).hasItem()) {
            ItemStack itemStack = this.getSlot(2).getItem();
            if (StringUtils.isBlank(string)) {
                itemStack.resetHoverName();
            } else {
                itemStack.setHoverName(this.itemName);
            }
        }

        this.updateResult();
    }
}

