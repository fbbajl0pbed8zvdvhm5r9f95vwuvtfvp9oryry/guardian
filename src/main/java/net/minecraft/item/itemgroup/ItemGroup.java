package net.minecraft.item.itemgroup;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.item.Item;

public class ItemGroup {
    public static final ItemGroup[] itemGroups = new ItemGroup[12];
    public static final ItemGroup BUILDING_BLOCKS = new BuildingBlocksItemGroup(0, "buildingBlocks");
    public static final ItemGroup DECORATIONS = new DecorationsItemGroup(1, "decorations");
    public static final ItemGroup REDSTONE = new RedstoneItemGroup(2, "redstone");
    public static final ItemGroup TRANSPORTATION = new TransportationItemGroup(3, "transportation");
    public static final ItemGroup MISC = new MiscItemGroup(4, "misc").setEnchantments(EnchantmentTarget.ALL);
    public static final ItemGroup SEARCH = new SearchItemGroup(5, "search").setTexture("item_search.png");
    public static final ItemGroup FOOD = new FoodItemGroup(6, "food");
    public static final ItemGroup TOOLS = new ToolsItemGroup(7, "tools").setEnchantments(EnchantmentTarget.DIGGER);
    public static final ItemGroup COMBAT = new CombatItemGroup(8, "combat")
        .setEnchantments(
            EnchantmentTarget.ARMOR,
            EnchantmentTarget.ARMOR_FEET,
            EnchantmentTarget.ARMOR_HEAD,
            EnchantmentTarget.ARMOR_LEGS,
            EnchantmentTarget.ARMOR_TORSO,
            EnchantmentTarget.BOW,
            EnchantmentTarget.WEAPON
        );
    public static final ItemGroup BREWING = new BrewingItemGroup(9, "brewing");
    public static final ItemGroup MATERIALS = new MaterialsItemGroup(10, "materials");
    public static final ItemGroup INVENTORY = new InventoryItemGroup(11, "inventory").setTexture("inventory.png").setNoScrollbar().setNoTooltip();
    private final int index;
    private final String id;
    private String texture = "items.png";
    private boolean scrollbar = true;
    private boolean tooltip = true;
    private EnchantmentTarget[] targets;

    public ItemGroup(int var1, String var2) {
        this.index = var1;
        this.id = var2;
        itemGroups[var1] = this;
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
    public Item method_3320() {
        return Item.ITEMS[this.getIconMeta()];
    }

    @Environment(EnvType.CLIENT)
    public int getIconMeta() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        return this.texture;
    }

    public ItemGroup setTexture(String var1) {
        this.texture = var1;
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

    public ItemGroup setEnchantments(EnchantmentTarget... var1) {
        this.targets = var1;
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
    public boolean containsEnchantments(EnchantmentTarget var1) {
        if (this.targets == null) {
            return false;
        }

        for (EnchantmentTarget var5 : this.targets) {
            if (var5 == var1) {
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public void showItems(List var1) {
        for (Item var5 : Item.ITEMS) {
            if (var5 != null && var5.getItemGroup() == this) {
                var5.method_3345(var5.id, this, var1);
            }
        }

        if (this.getEnchantments() != null) {
            this.showBooks(var1, this.getEnchantments());
        }
    }

    @Environment(EnvType.CLIENT)
    public void showBooks(List var1, EnchantmentTarget... var2) {
        for (Enchantment var6 : Enchantment.ALL_ENCHANTMENTS) {
            if (var6 != null && var6.target != null) {
                boolean var7 = false;

                for (int var8 = 0; var8 < var2.length && !var7; var8++) {
                    if (var6.target == var2[var8]) {
                        var7 = true;
                    }
                }

                if (var7) {
                    var1.add(Item.ENCHANTED_BOOK.getAsItemStack(new EnchantmentLevelEntry(var6, var6.getMaximumLevel())));
                }
            }
        }
    }
}

