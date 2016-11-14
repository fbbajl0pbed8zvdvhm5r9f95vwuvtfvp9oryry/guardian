package net.minecraft.enchantment;

import net.minecraft.block.PumpkinBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.SkullItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;

public enum EnchantmentCategory {
    ALL {
        @Override
        public boolean canEnchant(Item item) {
            for (EnchantmentCategory enchantmentCategory : EnchantmentCategory.values()) {
                if (enchantmentCategory != EnchantmentCategory.ALL && enchantmentCategory.canEnchant(item)) {
                    return true;
                }
            }

            return false;
        }
    },
    ARMOR {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem;
        }
    },
    ARMOR_FEET {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).slot == EquipmentSlot.FEET;
        }
    },
    ARMOR_LEGS {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).slot == EquipmentSlot.LEGS;
        }
    },
    ARMOR_TORSO {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).slot == EquipmentSlot.CHEST;
        }
    },
    ARMOR_HEAD {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).slot == EquipmentSlot.HEAD;
        }
    },
    WEAPON {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof SwordItem;
        }
    },
    DIGGER {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ToolItem;
        }
    },
    FISHING_ROD {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof FishingRodItem;
        }
    },
    BREAKABLE {
        @Override
        public boolean canEnchant(Item item) {
            return item.isDamageable();
        }
    },
    BOW {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof BowItem;
        }
    },
    WEARABLE {
        @Override
        public boolean canEnchant(Item item) {
            boolean bl = item instanceof BlockItem && ((BlockItem)item).getBlock() instanceof PumpkinBlock;
            return item instanceof ArmorItem || item instanceof ElytraItem || item instanceof SkullItem || bl;
        }
    };

    EnchantmentCategory() {
    }

    public abstract boolean canEnchant(Item item);
}

