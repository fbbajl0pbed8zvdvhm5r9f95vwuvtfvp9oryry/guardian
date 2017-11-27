package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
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
    public boolean matches(CraftingInventory craftingInventory, World world) {
        boolean bl = false;
        int i = 0;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack = craftingInventory.getItem(j);
            if (!itemStack.isEmpty()) {
                if (PAPER.apply(itemStack)) {
                    if (bl) {
                        return false;
                    }

                    bl = true;
                } else if (GUNPOWDER.apply(itemStack)) {
                    if (++i > 3) {
                        return false;
                    }
                } else if (!FIREWORKS_CHARGE.apply(itemStack)) {
                    return false;
                }
            }
        }

        return bl && i >= 1;
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = new ItemStack(Items.FIREWORKS, 3);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("Fireworks");
        NbtList nbtList = new NbtList();
        int i = 0;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (!itemStack2.isEmpty()) {
                if (GUNPOWDER.apply(itemStack2)) {
                    i++;
                } else if (FIREWORKS_CHARGE.apply(itemStack2)) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getResult() {
        return new ItemStack(Items.FIREWORKS);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.FIREWORKS;
    }
}

