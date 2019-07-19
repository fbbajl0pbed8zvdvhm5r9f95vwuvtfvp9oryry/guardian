package net.minecraft.world.inventory;

import java.util.Iterator;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilMenu extends AbstractContainerMenu {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Container resultSlots;
    private final Container repairSlots;
    private final DataSlot cost;
    private final ContainerLevelAccess access;
    private int repairItemCountCost;
    private String itemName;
    private final Player player;

    public AnvilMenu(int i, Inventory inventory) {
        this(i, inventory, ContainerLevelAccess.NULL);
    }

    public AnvilMenu(int i, Inventory inventory, final ContainerLevelAccess containerLevelAccess) {
        super(MenuType.ANVIL, i);
        this.resultSlots = new ResultContainer();
        this.repairSlots = new SimpleContainer(2) {
            public void setChanged() {
                super.setChanged();
                AnvilMenu.this.slotsChanged(this);
            }
        };
        this.cost = DataSlot.standalone();
        this.access = containerLevelAccess;
        this.player = inventory.player;
        this.addDataSlot(this.cost);
        this.addSlot(new Slot(this.repairSlots, 0, 27, 47));
        this.addSlot(new Slot(this.repairSlots, 1, 76, 47));
        this.addSlot(new Slot(this.resultSlots, 2, 134, 47) {
            public boolean mayPlace(ItemStack itemStack) {
                return false;
            }

            public boolean mayPickup(Player player) {
                return (player.abilities.instabuild || player.experienceLevel >= AnvilMenu.this.cost.get()) && AnvilMenu.this.cost.get() > 0 && this.hasItem();
            }

            public ItemStack onTake(Player player, ItemStack itemStack) {
                if (!player.abilities.instabuild) {
                    player.giveExperienceLevels(-AnvilMenu.this.cost.get());
                }

                AnvilMenu.this.repairSlots.setItem(0, ItemStack.EMPTY);
                if (AnvilMenu.this.repairItemCountCost > 0) {
                    ItemStack itemStack2 = AnvilMenu.this.repairSlots.getItem(1);
                    if (!itemStack2.isEmpty() && itemStack2.getCount() > AnvilMenu.this.repairItemCountCost) {
                        itemStack2.shrink(AnvilMenu.this.repairItemCountCost);
                        AnvilMenu.this.repairSlots.setItem(1, itemStack2);
                    } else {
                        AnvilMenu.this.repairSlots.setItem(1, ItemStack.EMPTY);
                    }
                } else {
                    AnvilMenu.this.repairSlots.setItem(1, ItemStack.EMPTY);
                }

                AnvilMenu.this.cost.set(0);
                containerLevelAccess.execute((level, blockPos) -> {
                    BlockState blockState = level.getBlockState(blockPos);
                    if (!player.abilities.instabuild && blockState.is(BlockTags.ANVIL) && player.getRandom().nextFloat() < 0.12F) {
                        BlockState blockState2 = AnvilBlock.damage(blockState);
                        if (blockState2 == null) {
                            level.removeBlock(blockPos, false);
                            level.levelEvent(1029, blockPos, 0);
                        } else {
                            level.setBlock(blockPos, blockState2, 2);
                            level.levelEvent(1030, blockPos, 0);
                        }
                    } else {
                        level.levelEvent(1030, blockPos, 0);
                    }

                });
                return itemStack;
            }
        });

        int l;
        for(l = 0; l < 3; ++l) {
            for(int k = 0; k < 9; ++k) {
                this.addSlot(new Slot(inventory, k + l * 9 + 9, 8 + k * 18, 84 + l * 18));
            }
        }

        for(l = 0; l < 9; ++l) {
            this.addSlot(new Slot(inventory, l, 8 + l * 18, 142));
        }

    }

    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == this.repairSlots) {
            this.createResult();
        }

    }

    public void createResult() {
        ItemStack itemStack = this.repairSlots.getItem(0);
        this.cost.set(1);
        int i = 0;
        int j = 0;
        int k = 0;
        if (itemStack.isEmpty()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
        } else {
            ItemStack itemStack2 = itemStack.copy();
            ItemStack itemStack3 = this.repairSlots.getItem(1);
            Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack2);
            j += itemStack.getBaseRepairCost() + (itemStack3.isEmpty() ? 0 : itemStack3.getBaseRepairCost());
            this.repairItemCountCost = 0;
            if (!itemStack3.isEmpty()) {
                boolean bl = itemStack3.getItem() == Items.ENCHANTED_BOOK && !EnchantedBookItem.getEnchantments(itemStack3).isEmpty();
                int o;
                int p;
                int q;
                if (itemStack2.isDamageableItem() && itemStack2.getItem().isValidRepairItem(itemStack, itemStack3)) {
                    o = Math.min(itemStack2.getDamageValue(), itemStack2.getMaxDamage() / 4);
                    if (o <= 0) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.cost.set(0);
                        return;
                    }

                    for(p = 0; o > 0 && p < itemStack3.getCount(); ++p) {
                        q = itemStack2.getDamageValue() - o;
                        itemStack2.setDamageValue(q);
                        ++i;
                        o = Math.min(itemStack2.getDamageValue(), itemStack2.getMaxDamage() / 4);
                    }

                    this.repairItemCountCost = p;
                } else {
                    if (!bl && (itemStack2.getItem() != itemStack3.getItem() || !itemStack2.isDamageableItem())) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.cost.set(0);
                        return;
                    }

                    if (itemStack2.isDamageableItem() && !bl) {
                        o = itemStack.getMaxDamage() - itemStack.getDamageValue();
                        p = itemStack3.getMaxDamage() - itemStack3.getDamageValue();
                        q = p + itemStack2.getMaxDamage() * 12 / 100;
                        int r = o + q;
                        int s = itemStack2.getMaxDamage() - r;
                        if (s < 0) {
                            s = 0;
                        }

                        if (s < itemStack2.getDamageValue()) {
                            itemStack2.setDamageValue(s);
                            i += 2;
                        }
                    }

                    Map<Enchantment, Integer> map2 = EnchantmentHelper.getEnchantments(itemStack3);
                    boolean bl2 = false;
                    boolean bl3 = false;
                    Iterator var23 = map2.keySet().iterator();

                    label160:
                    while(true) {
                        Enchantment enchantment;
                        do {
                            if (!var23.hasNext()) {
                                if (bl3 && !bl2) {
                                    this.resultSlots.setItem(0, ItemStack.EMPTY);
                                    this.cost.set(0);
                                    return;
                                }
                                break label160;
                            }

                            enchantment = (Enchantment)var23.next();
                        } while(enchantment == null);

                        int t = map.containsKey(enchantment) ? (Integer)map.get(enchantment) : 0;
                        int u = (Integer)map2.get(enchantment);
                        u = t == u ? u + 1 : Math.max(u, t);
                        boolean bl4 = enchantment.canEnchant(itemStack);
                        if (this.player.abilities.instabuild || itemStack.getItem() == Items.ENCHANTED_BOOK) {
                            bl4 = true;
                        }

                        Iterator var17 = map.keySet().iterator();

                        while(var17.hasNext()) {
                            Enchantment enchantment2 = (Enchantment)var17.next();
                            if (enchantment2 != enchantment && !enchantment.isCompatibleWith(enchantment2)) {
                                bl4 = false;
                                ++i;
                            }
                        }

                        if (!bl4) {
                            bl3 = true;
                        } else {
                            bl2 = true;
                            if (u > enchantment.getMaxLevel()) {
                                u = enchantment.getMaxLevel();
                            }

                            map.put(enchantment, u);
                            int v = 0;
                            switch (enchantment.getRarity()) {
                                case COMMON:
                                    v = 1;
                                    break;
                                case UNCOMMON:
                                    v = 2;
                                    break;
                                case RARE:
                                    v = 4;
                                    break;
                                case VERY_RARE:
                                    v = 8;
                            }

                            if (bl) {
                                v = Math.max(1, v / 2);
                            }

                            i += v * u;
                            if (itemStack.getCount() > 1) {
                                i = 40;
                            }
                        }
                    }
                }
            }

            if (StringUtils.isBlank(this.itemName)) {
                if (itemStack.hasCustomHoverName()) {
                    k = 1;
                    i += k;
                    itemStack2.resetHoverName();
                }
            } else if (!this.itemName.equals(itemStack.getHoverName().getString())) {
                k = 1;
                i += k;
                itemStack2.setHoverName(new TextComponent(this.itemName));
            }

            this.cost.set(j + i);
            if (i <= 0) {
                itemStack2 = ItemStack.EMPTY;
            }

            if (k == i && k > 0 && this.cost.get() >= 40) {
                this.cost.set(39);
            }

            if (this.cost.get() >= 40 && !this.player.abilities.instabuild) {
                itemStack2 = ItemStack.EMPTY;
            }

            if (!itemStack2.isEmpty()) {
                int w = itemStack2.getBaseRepairCost();
                if (!itemStack3.isEmpty() && w < itemStack3.getBaseRepairCost()) {
                    w = itemStack3.getBaseRepairCost();
                }

                if (k != i || k == 0) {
                    w = calculateIncreasedRepairCost(w);
                }

                itemStack2.setRepairCost(w);
                EnchantmentHelper.setEnchantments(map, itemStack2);
            }

            this.resultSlots.setItem(0, itemStack2);
            this.broadcastChanges();
        }
    }

    public static int calculateIncreasedRepairCost(int i) {
        return i * 2 + 1;
    }

    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, blockPos) -> {
            this.clearContainer(player, level, this.repairSlots);
        });
    }

    public boolean stillValid(Player player) {
        return (Boolean)this.access.evaluate((level, blockPos) -> {
            return !level.getBlockState(blockPos).is(BlockTags.ANVIL) ? false : player.distanceToSqr((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5) <= 64.0;
        }, true);
    }

    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(i);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (i == 2) {
                if (!this.moveItemStackTo(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(itemStack2, itemStack);
            } else if (i != 0 && i != 1) {
                if (i >= 3 && i < 39 && !this.moveItemStackTo(itemStack2, 0, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack2, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemStack2);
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
                itemStack.setHoverName(new TextComponent(this.itemName));
            }
        }

        this.createResult();
    }

    @Environment(EnvType.CLIENT)
    public int getCost() {
        return this.cost.get();
    }
}

