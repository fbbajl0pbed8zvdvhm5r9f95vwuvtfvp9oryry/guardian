package net.minecraft;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.recipe.RecipeDispatcher;
import net.minecraft.recipe.RecipeType;

@Environment(EnvType.CLIENT)
public class class_3320 extends class_3355 {
    public static final Map<ItemGroup, List<class_3286>> field_16242 = Maps.newHashMap();
    public static final List<class_3286> field_16243 = Lists.newArrayList();

    private static class_3286 method_14742(ItemGroup itemGroup) {
        class_3286 lvt1 = new class_3286();
        field_16243.add(lvt1);
        field_16242.computeIfAbsent(itemGroup, itemGroupx -> new ArrayList<>()).add(lvt1);
        field_16242.computeIfAbsent(ItemGroup.SEARCH, itemGroupx -> new ArrayList<>()).add(lvt1);
        return lvt1;
    }

    private static ItemGroup method_14743(ItemStack itemStack) {
        ItemGroup itemGroup = itemStack.getItem().getItemGroup();
        if (itemGroup == ItemGroup.BUILDING_BLOCKS || itemGroup == ItemGroup.TOOLS || itemGroup == ItemGroup.REDSTONE) {
            return itemGroup;
        } else {
            return itemGroup == ItemGroup.COMBAT ? ItemGroup.TOOLS : ItemGroup.MISC;
        }
    }

    static {
        Table<ItemGroup, String, class_3286> table = HashBasedTable.create();

        for (RecipeType recipeType : RecipeDispatcher.REGISTRY) {
            if (!recipeType.method_14251()) {
                ItemGroup itemGroup = method_14743(recipeType.getOutput());
                String string = recipeType.method_14253();
                class_3286 lvt5;
                if (string.isEmpty()) {
                    lvt5 = method_14742(itemGroup);
                } else {
                    lvt5 = table.get(itemGroup, string);
                    if (lvt5 == null) {
                        lvt5 = method_14742(itemGroup);
                        table.put(itemGroup, string, lvt5);
                    }
                }

                lvt5.method_14631(recipeType);
            }
        }
    }
}

