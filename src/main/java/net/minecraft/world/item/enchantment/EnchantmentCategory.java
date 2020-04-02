package net.minecraft.world.item.enchantment;

import java.util.stream.Stream;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarvedPumpkinBlock;

public enum EnchantmentCategory {
    ARMOR {
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem;
        }
    },
    ARMOR_FEET {
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.FEET;
        }
    },
    ARMOR_LEGS {
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.LEGS;
        }
    },
    ARMOR_CHEST {
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.CHEST;
        }
    },
    ARMOR_HEAD {
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.HEAD;
        }
    },
    WEAPON {
        public boolean canEnchant(Item item) {
            return item instanceof SwordItem;
        }
    },
    DIGGER {
        public boolean canEnchant(Item item) {
            return item instanceof DiggerItem;
        }
    },
    FISHING_ROD {
        public boolean canEnchant(Item item) {
            return item instanceof FishingRodItem;
        }
    },
    TRIDENT {
        public boolean canEnchant(Item item) {
            return item instanceof TridentItem;
        }
    },
    BREAKABLE {
        public boolean canEnchant(Item item) {
            return item.canBeDepleted();
        }
    },
    BOW {
        public boolean canEnchant(Item item) {
            return item instanceof BowItem;
        }
    },
    WEARABLE {
        public boolean canEnchant(Item item) {
            Block block = Block.byItem(item);
            return item instanceof ArmorItem || item instanceof ElytraItem || block instanceof AbstractSkullBlock || block instanceof CarvedPumpkinBlock;
        }
    },
    CROSSBOW {
        public boolean canEnchant(Item item) {
            return item instanceof CrossbowItem;
        }
    },
    VANISHABLE {
        public boolean canEnchant(Item item) {
            return Stream.of(EnchantmentCategory.values()).filter((enchantmentCategory) -> {
                return enchantmentCategory != VANISHABLE;
            }).anyMatch((enchantmentCategory) -> {
                return enchantmentCategory.canEnchant(item) || item == Items.COMPASS;
            });
        }
    };

    private EnchantmentCategory() {
    }

    public abstract boolean canEnchant(Item var1);
}

