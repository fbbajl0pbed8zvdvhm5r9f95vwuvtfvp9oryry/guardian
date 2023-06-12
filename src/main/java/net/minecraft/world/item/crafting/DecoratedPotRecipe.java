package net.minecraft.world.item.crafting;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

public class DecoratedPotRecipe extends CustomRecipe {
    public DecoratedPotRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    /**
     * Used to check if a recipe matches current crafting inventory
     */
    public boolean matches(CraftingContainer container, Level level) {
        if (!this.canCraftInDimensions(container.getWidth(), container.getHeight())) {
            return false;
        }

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack itemStack = container.getItem(i);
            switch (i) {
                case 1:
                case 3:
                case 5:
                case 7:
                    if (!itemStack.is(ItemTags.DECORATED_POT_INGREDIENTS)) {
                        return false;
                    }
                    break;
                case 2:
                case 4:
                case 6:
                default:
                    if (!itemStack.is(Items.AIR)) {
                        return false;
                    }
            }
        }

        return true;
    }

    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        DecoratedPotBlockEntity.Decorations decorations = new DecoratedPotBlockEntity.Decorations(
            container.getItem(1).getItem(), container.getItem(3).getItem(), container.getItem(5).getItem(), container.getItem(7).getItem()
        );
        return createDecoratedPotItem(decorations);
    }

    public static ItemStack createDecoratedPotItem(DecoratedPotBlockEntity.Decorations decorations) {
        ItemStack itemStack = Items.DECORATED_POT.getDefaultInstance();
        CompoundTag compoundTag = decorations.save(new CompoundTag());
        BlockItem.setBlockEntityData(itemStack, BlockEntityType.DECORATED_POT, compoundTag);
        return itemStack;
    }

    /**
     * Used to determine if this recipe can fit in a grid of the given width/height
     */
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width == 3 && height == 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.DECORATED_POT_RECIPE;
    }
}

