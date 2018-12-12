package net.minecraft.unmapped;

import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class C_05234102 extends InventoryMenu {
    private final Inventory f_06905944 = new ResultInventory();
    private final Inventory f_54462477 = new SimpleInventory(new LiteralText("Repair"), 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_05234102.this.onContentsChanged(this);
        }
    };
    private final BlockPos f_38333291;
    private final World f_88852236;

    @Environment(EnvType.CLIENT)
    public C_05234102(PlayerInventory playerInventory, World world) {
        this(playerInventory, world, BlockPos.ORIGIN);
    }

    public C_05234102(PlayerInventory playerInventory, final World world, final BlockPos blockPos) {
        this.f_88852236 = world;
        this.f_38333291 = blockPos;
        this.addSlot(new InventorySlot(this.f_54462477, 0, 49, 19) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.isDamageable() || itemStack.getItem() == Items.ENCHANTED_BOOK || itemStack.hasEnchantments();
            }
        });
        this.addSlot(new InventorySlot(this.f_54462477, 1, 49, 40) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.isDamageable() || itemStack.getItem() == Items.ENCHANTED_BOOK || itemStack.hasEnchantments();
            }
        });
        this.addSlot(new InventorySlot(this.f_06905944, 2, 129, 34) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                if (!world.isClient) {
                    int i = this.m_45646672();

                    while (i > 0) {
                        int j = ExperienceOrbEntity.roundSize(i);
                        i -= j;
                        world.addEntity(new ExperienceOrbEntity(world, blockPos.getX(), blockPos.getY() + 0.5, blockPos.getZ() + 0.5, j));
                    }
                }

                C_05234102.this.f_54462477.setItem(0, ItemStack.EMPTY);
                C_05234102.this.f_54462477.setItem(1, ItemStack.EMPTY);
                world.doEvent(1042, blockPos, 0);
                return itemStack;
            }

            private int m_45646672() {
                int i = 0;
                i += this.m_91683054(C_05234102.this.f_54462477.getItem(0));
                i += this.m_91683054(C_05234102.this.f_54462477.getItem(1));
                if (i > 0) {
                    int j = (int)Math.ceil(i / 2.0);
                    return j + world.random.nextInt(j);
                } else {
                    return 0;
                }
            }

            private int m_91683054(ItemStack itemStack) {
                int i = 0;
                Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack);

                for (Entry<Enchantment, Integer> entry : map.entrySet()) {
                    Enchantment enchantment = entry.getKey();
                    Integer integer = entry.getValue();
                    if (!enchantment.isCurse()) {
                        i += enchantment.getMinXpRequirement(integer);
                    }
                }

                return i;
            }
        });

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
        if (inventory == this.f_54462477) {
            this.m_48664559();
        }
    }

    private void m_48664559() {
        ItemStack itemStack = this.f_54462477.getItem(0);
        ItemStack itemStack2 = this.f_54462477.getItem(1);
        boolean bl = !itemStack.isEmpty() || !itemStack2.isEmpty();
        boolean bl2 = !itemStack.isEmpty() && !itemStack2.isEmpty();
        if (bl) {
            if (itemStack.getSize() > 1 || itemStack2.getSize() > 1) {
                this.f_06905944.setItem(0, ItemStack.EMPTY);
                this.updateListeners();
                return;
            }

            int i = 1;
            int m;
            ItemStack itemStack3;
            if (bl2) {
                if (itemStack.getItem() != itemStack2.getItem()) {
                    this.f_06905944.setItem(0, ItemStack.EMPTY);
                    this.updateListeners();
                    return;
                }

                Item item = itemStack.getItem();
                int j = item.getMaxDamage() - itemStack.getDamage();
                int k = item.getMaxDamage() - itemStack2.getDamage();
                int l = j + k + item.getMaxDamage() * 5 / 100;
                m = Math.max(item.getMaxDamage() - l, 0);
                itemStack3 = itemStack;
                if (!itemStack3.isDamageable()) {
                    if (!ItemStack.matches(itemStack, itemStack2)) {
                        this.f_06905944.setItem(0, ItemStack.EMPTY);
                        this.updateListeners();
                        return;
                    }

                    i = 2;
                }
            } else {
                boolean bl3 = !itemStack.isEmpty();
                m = bl3 ? itemStack.getDamage() : itemStack2.getDamage();
                itemStack3 = bl3 ? itemStack : itemStack2;
            }

            this.f_06905944.setItem(0, this.m_83330083(itemStack3, m, i));
        } else {
            this.f_06905944.setItem(0, ItemStack.EMPTY);
        }

        this.updateListeners();
    }

    private ItemStack m_83330083(ItemStack itemStack, int i, int j) {
        ItemStack itemStack2 = itemStack.copy();
        itemStack2.removeNbt("Enchantments");
        itemStack2.removeNbt("StoredEnchantments");
        itemStack2.setDamage(i);
        itemStack2.setSize(j);
        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack)
            .entrySet()
            .stream()
            .filter(entry -> entry.getKey().isCurse())
            .collect(Collectors.toMap(Entry::getKey, Entry::getValue));
        EnchantmentHelper.setEnchantments(map, itemStack2);
        if (itemStack2.getItem() == Items.ENCHANTED_BOOK && map.size() == 0) {
            itemStack2 = new ItemStack(Items.BOOK);
        }

        return itemStack2;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!this.f_88852236.isClient) {
            this.dropAll(playerEntity, this.f_88852236, this.f_54462477);
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.f_88852236.getBlockState(this.f_38333291).getBlock() != Blocks.GRINDSTONE
            ? false
            : playerEntity.squaredDistanceTo(this.f_38333291.getX() + 0.5, this.f_38333291.getY() + 0.5, this.f_38333291.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            ItemStack itemStack3 = this.f_54462477.getItem(0);
            ItemStack itemStack4 = this.f_54462477.getItem(1);
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 0 && i != 1) {
                if (!itemStack3.isEmpty() && !itemStack4.isEmpty()) {
                    if (i >= 3 && i < 30) {
                        if (!this.moveItem(itemStack2, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (i >= 30 && i < 39 && !this.moveItem(itemStack2, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItem(itemStack2, 0, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }
}

