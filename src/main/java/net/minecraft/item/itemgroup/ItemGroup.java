package net.minecraft.item.itemgroup;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.item.Item;
import net.minecraft.util.Language;

public class ItemGroup {
    public static final ItemGroup[] itemGroups = new ItemGroup[12];
    public static final ItemGroup BUILDING_BLOCKS = new DecorationsItemGroup(0, "buildingBlocks");
    public static final ItemGroup DECORATIONS = new RedstoneItemGroup(1, "decorations");
    public static final ItemGroup REDSTONE = new TransportationItemGroup(2, "redstone");
    public static final ItemGroup TRANSPORTATION = new MiscItemGroup(3, "transportation");
    public static final ItemGroup MISC = new SearchItemGroup(4, "misc");
    public static final ItemGroup SEARCH = new FoodItemGroup(5, "search").setTexture("search.png");
    public static final ItemGroup FOOD = new ToolsItemGroup(6, "food");
    public static final ItemGroup TOOLS = new CombatItemGroup(7, "tools");
    public static final ItemGroup COMBAT = new BuildingBlocksItemGroup(8, "combat");
    public static final ItemGroup BREWING = new BrewingItemGroup(9, "brewing");
    public static final ItemGroup MATERIALS = new MaterialsItemGroup(10, "materials");
    public static final ItemGroup INVENTORY = new InventoryItemGroup(11, "inventory").setTexture("survival_inv.png").setNoScrollbar().setNoTooltip();
    private final int index;
    private final String id;
    private String texture = "list_items.png";
    private boolean scrollbar = true;
    private boolean tooltip = true;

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
        return Language.getInstance().translate("itemGroup." + this.getId());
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

    @Environment(EnvType.CLIENT)
    public int getColumn() {
        return this.index % 6;
    }

    @Environment(EnvType.CLIENT)
    public boolean isTopRow() {
        return this.index < 6;
    }

    @Environment(EnvType.CLIENT)
    public void showItems(List var1) {
        for (Item var5 : Item.ITEMS) {
            if (var5 != null && var5.getItemGroup() == this) {
                var5.method_3345(var5.id, this, var1);
            }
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

