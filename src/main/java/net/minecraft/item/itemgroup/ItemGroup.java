package net.minecraft.item.itemgroup;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public abstract class ItemGroup {
    public static final ItemGroup[] itemGroups = new ItemGroup[12];
    public static final ItemGroup BUILDING_BLOCKS = new ItemGroup(0, "buildingBlocks") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Item.fromBlock(Blocks.BRICKS);
        }
    };
    public static final ItemGroup DECORATIONS = new ItemGroup(1, "decorations") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Item.fromBlock(Blocks.DOUBLE_PLANT);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public int getIconMeta() {
            return DoublePlantBlock.DoublePlantType.PAEONIA.getId();
        }
    };
    public static final ItemGroup REDSTONE = new ItemGroup(2, "redstone") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Items.REDSTONE;
        }
    };
    public static final ItemGroup TRANSPORTATION = new ItemGroup(3, "transportation") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Item.fromBlock(Blocks.POWERED_RAIL);
        }
    };
    public static final ItemGroup MISC = (new ItemGroup(4, "misc") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Items.LAVA_BUCKET;
        }
    }).setEnchantments(EnchantmentTarget.ALL);
    public static final ItemGroup SEARCH = (new ItemGroup(5, "search") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Items.COMPASS;
        }
    }).setTexture("item_search.png");
    public static final ItemGroup FOOD = new ItemGroup(6, "food") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Items.APPLE;
        }
    };
    public static final ItemGroup TOOLS = (new ItemGroup(7, "tools") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Items.IRON_AXE;
        }
    }).setEnchantments(EnchantmentTarget.DIGGER, EnchantmentTarget.FISHING_ROD, EnchantmentTarget.BREAKABLE);
    public static final ItemGroup COMBAT = (new ItemGroup(8, "combat") {
            @Environment(EnvType.CLIENT)
            @Override
            public Item getIconItem() {
                return Items.GOLDEN_SWORD;
            }
        })
        .setEnchantments(
            EnchantmentTarget.ALL_ARMOR,
            EnchantmentTarget.FEET,
            EnchantmentTarget.HEAD,
            EnchantmentTarget.LEGS,
            EnchantmentTarget.TORSO,
            EnchantmentTarget.BOW,
            EnchantmentTarget.WEAPON
        );
    public static final ItemGroup BREWING = new ItemGroup(9, "brewing") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Items.POTION;
        }
    };
    public static final ItemGroup MATERIALS = new ItemGroup(10, "materials") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Items.STICK;
        }
    };
    public static final ItemGroup INVENTORY = (new ItemGroup(11, "inventory") {
        @Environment(EnvType.CLIENT)
        @Override
        public Item getIconItem() {
            return Item.fromBlock(Blocks.CHEST);
        }
    }).setTexture("inventory.png").setNoScrollbar().setNoTooltip();
    private final int index;
    private final String id;
    private String texture = "items.png";
    private boolean scrollbar = true;
    private boolean tooltip = true;
    private EnchantmentTarget[] targets;
    @Environment(EnvType.CLIENT)
    private ItemStack item;

    public ItemGroup(int i, String string) {
        this.index = i;
        this.id = string;
        itemGroups[i] = this;
    }

    @Environment(EnvType.CLIENT)
    public int getIndex() {
        return this.index;
    }

    @Environment(EnvType.CLIENT)
    public String getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public String getTranslationKey() {
        return "itemGroup." + this.getId();
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getIcon() {
        if (this.item == null) {
            this.item = new ItemStack(this.getIconItem(), 1, this.getIconMeta());
        }

        return this.item;
    }

    @Environment(EnvType.CLIENT)
    public abstract Item getIconItem();

    @Environment(EnvType.CLIENT)
    public int getIconMeta() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        return this.texture;
    }

    public ItemGroup setTexture(String texture) {
        this.texture = texture;
        return this;
    }

    public ItemGroup setNoTooltip() {
        this.tooltip = false;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasTooltip() {
        return this.tooltip;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasScrollbar() {
        return this.scrollbar;
    }

    public ItemGroup setNoScrollbar() {
        this.scrollbar = false;
        return this;
    }

    public ItemGroup setEnchantments(EnchantmentTarget... targets) {
        this.targets = targets;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int getColumn() {
        return this.index % 6;
    }

    @Environment(EnvType.CLIENT)
    public boolean isTopRow() {
        return this.index < 6;
    }

    @Environment(EnvType.CLIENT)
    public EnchantmentTarget[] getEnchantments() {
        return this.targets;
    }

    @Environment(EnvType.CLIENT)
    public boolean containsEnchantments(EnchantmentTarget target) {
        if (this.targets == null) {
            return false;
        }

        for (EnchantmentTarget enchantmentTarget : this.targets) {
            if (enchantmentTarget == target) {
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public void showItems(List<ItemStack> stacks) {
        for (Item item : Item.REGISTRY) {
            if (item != null && item.getItemGroup() == this) {
                item.appendItemStacks(item, this, stacks);
            }
        }

        if (this.getEnchantments() != null) {
            this.showBooks(stacks, this.getEnchantments());
        }
    }

    @Environment(EnvType.CLIENT)
    public void showBooks(List<ItemStack> stacks, EnchantmentTarget... targets) {
        for (Enchantment enchantment : Enchantment.ALL_ENCHANTMENTS) {
            if (enchantment != null && enchantment.target != null) {
                boolean bl = false;

                for (int k = 0; k < targets.length && !bl; k++) {
                    if (enchantment.target == targets[k]) {
                        bl = true;
                    }
                }

                if (bl) {
                    stacks.add(Items.ENCHANTED_BOOK.getAsItemStack(new EnchantmentLevelEntry(enchantment, enchantment.getMaximumLevel())));
                }
            }
        }
    }
}

