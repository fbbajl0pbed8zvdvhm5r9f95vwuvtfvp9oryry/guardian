package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.FireworksItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.world.World;

public class FireworksStarRecipe extends CustomRecipe {
    private static final Ingredient SHAPE = Ingredient.of(
        Items.FIRE_CHARGE,
        Items.FEATHER,
        Items.GOLD_NUGGET,
        Items.SKELETON_SKULL,
        Items.WITHER_SKELETON_SKULL,
        Items.CREEPER_HEAD,
        Items.PLAYER_HEAD,
        Items.DRAGON_HEAD,
        Items.ZOMBIE_HEAD
    );
    private static final Ingredient TRAIL = Ingredient.of(Items.DIAMOND);
    private static final Ingredient FLICKER = Ingredient.of(Items.GLOWSTONE_DUST);
    private static final Map<Item, FireworksItem.Shape> SHAPES = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(Items.FIRE_CHARGE, FireworksItem.Shape.LARGE_BALL);
        hashMap.put(Items.FEATHER, FireworksItem.Shape.BURST);
        hashMap.put(Items.GOLD_NUGGET, FireworksItem.Shape.STAR);
        hashMap.put(Items.SKELETON_SKULL, FireworksItem.Shape.CREEPER);
        hashMap.put(Items.WITHER_SKELETON_SKULL, FireworksItem.Shape.CREEPER);
        hashMap.put(Items.CREEPER_HEAD, FireworksItem.Shape.CREEPER);
        hashMap.put(Items.PLAYER_HEAD, FireworksItem.Shape.CREEPER);
        hashMap.put(Items.DRAGON_HEAD, FireworksItem.Shape.CREEPER);
        hashMap.put(Items.ZOMBIE_HEAD, FireworksItem.Shape.CREEPER);
    });
    private static final Ingredient GUNPOWDER = Ingredient.of(Items.GUNPOWDER);

    public FireworksStarRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!(inventory instanceof CraftingInventory)) {
            return false;
        }

        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        boolean bl5 = false;

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                if (SHAPE.test(itemStack)) {
                    if (bl3) {
                        return false;
                    }

                    bl3 = true;
                } else if (FLICKER.test(itemStack)) {
                    if (bl5) {
                        return false;
                    }

                    bl5 = true;
                } else if (TRAIL.test(itemStack)) {
                    if (bl4) {
                        return false;
                    }

                    bl4 = true;
                } else if (GUNPOWDER.test(itemStack)) {
                    if (bl) {
                        return false;
                    }

                    bl = true;
                } else {
                    if (!(itemStack.getItem() instanceof DyeItem)) {
                        return false;
                    }

                    bl2 = true;
                }
            }
        }

        return bl && bl2;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        ItemStack itemStack = new ItemStack(Items.FIREWORKS_CHARGE);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("Explosion");
        FireworksItem.Shape shape = FireworksItem.Shape.SMALL_BALL;
        List<Integer> list = Lists.newArrayList();

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack2 = inventory.getItem(i);
            if (!itemStack2.isEmpty()) {
                if (SHAPE.test(itemStack2)) {
                    shape = SHAPES.get(itemStack2.getItem());
                } else if (FLICKER.test(itemStack2)) {
                    nbtCompound.putBoolean("Flicker", true);
                } else if (TRAIL.test(itemStack2)) {
                    nbtCompound.putBoolean("Trail", true);
                } else if (itemStack2.getItem() instanceof DyeItem) {
                    list.add(((DyeItem)itemStack2.getItem()).getColor().getFireworkColor());
                }
            }
        }

        nbtCompound.putIntArray("Colors", list);
        nbtCompound.putByte("Type", (byte)shape.getId());
        return itemStack;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= 2;
    }

    @Override
    public ItemStack getResult() {
        return new ItemStack(Items.FIREWORKS_CHARGE);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.FIREWORKS_STAR;
    }
}

