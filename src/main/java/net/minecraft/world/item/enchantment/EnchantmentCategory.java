package net.minecraft.world.item.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.Vanishable;
import net.minecraft.world.level.block.Block;

public enum EnchantmentCategory {
    ARMOR {
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem;
        }
    },
    ARMOR_FEET {
        public boolean canEnchant(Item item) {
            boolean var10000;
            if (item instanceof ArmorItem armorItem) {
                if (armorItem.getEquipmentSlot() == EquipmentSlot.FEET) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    },
    ARMOR_LEGS {
        public boolean canEnchant(Item item) {
            boolean var10000;
            if (item instanceof ArmorItem armorItem) {
                if (armorItem.getEquipmentSlot() == EquipmentSlot.LEGS) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    },
    ARMOR_CHEST {
        public boolean canEnchant(Item item) {
            boolean var10000;
            if (item instanceof ArmorItem armorItem) {
                if (armorItem.getEquipmentSlot() == EquipmentSlot.CHEST) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    },
    ARMOR_HEAD {
        public boolean canEnchant(Item item) {
            boolean var10000;
            if (item instanceof ArmorItem armorItem) {
                if (armorItem.getEquipmentSlot() == EquipmentSlot.HEAD) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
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
            return item instanceof Equipable || Block.byItem(item) instanceof Equipable;
        }
    },
    CROSSBOW {
        public boolean canEnchant(Item item) {
            return item instanceof CrossbowItem;
        }
    },
    VANISHABLE {
        public boolean canEnchant(Item item) {
            return item instanceof Vanishable || Block.byItem(item) instanceof Vanishable || BREAKABLE.canEnchant(item);
        }
    };

    public abstract boolean canEnchant(Item var1);
}

