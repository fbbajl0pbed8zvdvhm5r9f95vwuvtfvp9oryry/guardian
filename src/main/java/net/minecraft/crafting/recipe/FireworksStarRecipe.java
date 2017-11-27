package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.FireworksItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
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
    private static final Map<Item, FireworksItem.Shape> SHAPES = Maps.newHashMap();
    private static final Ingredient GUNPOWDER = Ingredient.of(Items.GUNPOWDER);

    public FireworksStarRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        boolean bl5 = false;

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (!itemStack.isEmpty()) {
                if (SHAPE.apply(itemStack)) {
                    if (bl3) {
                        return false;
                    }

                    bl3 = true;
                } else if (FLICKER.apply(itemStack)) {
                    if (bl5) {
                        return false;
                    }

                    bl5 = true;
                } else if (TRAIL.apply(itemStack)) {
                    if (bl4) {
                        return false;
                    }

                    bl4 = true;
                } else if (GUNPOWDER.apply(itemStack)) {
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
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = new ItemStack(Items.FIREWORKS_CHARGE);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("Explosion");
        FireworksItem.Shape shape = FireworksItem.Shape.SMALL_BALL;
        List<Integer> list = Lists.newArrayList();

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack2 = craftingInventory.getItem(i);
            if (!itemStack2.isEmpty()) {
                if (SHAPE.apply(itemStack2)) {
                    shape = SHAPES.get(itemStack2.getItem());
                } else if (FLICKER.apply(itemStack2)) {
                    nbtCompound.putBoolean("Flicker", true);
                } else if (TRAIL.apply(itemStack2)) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getResult() {
        return new ItemStack(Items.FIREWORKS_CHARGE);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.FIREWORKS_STAR;
    }

    static {
        SHAPES.put(Items.FIRE_CHARGE, FireworksItem.Shape.LARGE_BALL);
        SHAPES.put(Items.FEATHER, FireworksItem.Shape.BURST);
        SHAPES.put(Items.GOLD_INGOT, FireworksItem.Shape.STAR);
        SHAPES.put(Items.SKELETON_SKULL, FireworksItem.Shape.CREEPER);
        SHAPES.put(Items.WITHER_SKELETON_SKULL, FireworksItem.Shape.CREEPER);
        SHAPES.put(Items.CREEPER_HEAD, FireworksItem.Shape.CREEPER);
        SHAPES.put(Items.PLAYER_HEAD, FireworksItem.Shape.CREEPER);
        SHAPES.put(Items.DRAGON_HEAD, FireworksItem.Shape.CREEPER);
        SHAPES.put(Items.ZOMBIE_HEAD, FireworksItem.Shape.CREEPER);
    }
}

