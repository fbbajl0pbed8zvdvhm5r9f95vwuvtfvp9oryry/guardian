package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

public class FireworksRecipe extends CustomRecipe {
    private static final Ingredient PAPER = Ingredient.of(Items.PAPER);
    private static final Ingredient GUNPOWDER = Ingredient.of(Items.GUNPOWDER);
    private static final Ingredient FIREWORKS_CHARGE = Ingredient.of(Items.FIREWORKS_CHARGE);

    public FireworksRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!(inventory instanceof CraftingInventory)) {
            return false;
        }

        boolean bl = false;
        int i = 0;

        for (int j = 0; j < inventory.getSize(); j++) {
            ItemStack itemStack = inventory.getItem(j);
            if (!itemStack.isEmpty()) {
                if (PAPER.test(itemStack)) {
                    if (bl) {
                        return false;
                    }

                    bl = true;
                } else if (GUNPOWDER.test(itemStack)) {
                    if (++i > 3) {
                        return false;
                    }
                } else if (!FIREWORKS_CHARGE.test(itemStack)) {
                    return false;
                }
            }
        }

        return bl && i >= 1;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        ItemStack itemStack = new ItemStack(Items.FIREWORKS, 3);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("Fireworks");
        NbtList nbtList = new NbtList();
        int i = 0;

        for (int j = 0; j < inventory.getSize(); j++) {
            ItemStack itemStack2 = inventory.getItem(j);
            if (!itemStack2.isEmpty()) {
                if (GUNPOWDER.test(itemStack2)) {
                    i++;
                } else if (FIREWORKS_CHARGE.test(itemStack2)) {
                    NbtCompound nbtCompound2 = itemStack2.getNbt("Explosion");
                    if (nbtCompound2 != null) {
                        nbtList.addElement(nbtCompound2);
                    }
                }
            }
        }

        nbtCompound.putByte("Flight", (byte)i);
        if (!nbtList.isEmpty()) {
            nbtCompound.put("Explosions", nbtList);
        }

        return itemStack;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= 2;
    }

    @Override
    public ItemStack getResult() {
        return new ItemStack(Items.FIREWORKS);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.FIREWORKS;
    }
}

