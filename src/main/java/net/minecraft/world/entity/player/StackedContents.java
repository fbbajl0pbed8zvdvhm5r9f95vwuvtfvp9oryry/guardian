package net.minecraft.world.entity.player;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntAVLTreeSet;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public class StackedContents {
    private static final int EMPTY = 0;
    public final Int2IntMap contents = new Int2IntOpenHashMap();

    public void accountSimpleStack(ItemStack stack) {
        if (!stack.isDamaged() && !stack.isEnchanted() && !stack.hasCustomHoverName()) {
            this.accountStack(stack);
        }
    }

    public void accountStack(ItemStack stack) {
        this.accountStack(stack, 64);
    }

    public void accountStack(ItemStack itemStack, int i) {
        if (!itemStack.isEmpty()) {
            int j = getStackingIndex(itemStack);
            int k = Math.min(i, itemStack.getCount());
            this.put(j, k);
        }
    }

    public static int getStackingIndex(ItemStack stack) {
        return Registry.ITEM.getId(stack.getItem());
    }

    boolean has(int packedItem) {
        return this.contents.get(packedItem) > 0;
    }

    int take(int packedItem, int maximum) {
        int i = this.contents.get(packedItem);
        if (i >= maximum) {
            this.contents.put(packedItem, i - maximum);
            return packedItem;
        } else {
            return 0;
        }
    }

    void put(int packedItem, int amount) {
        this.contents.put(packedItem, this.contents.get(packedItem) + amount);
    }

    public boolean canCraft(Recipe<?> recipe, @Nullable IntList packedItemList) {
        return this.canCraft(recipe, packedItemList, 1);
    }

    public boolean canCraft(Recipe<?> recipe, @Nullable IntList packedItemList, int maxAmount) {
        return new StackedContents.RecipePicker(recipe).tryPick(maxAmount, packedItemList);
    }

    public int getBiggestCraftableStack(Recipe<?> recipe, @Nullable IntList packedItemList) {
        return this.getBiggestCraftableStack(recipe, Integer.MAX_VALUE, packedItemList);
    }

    public int getBiggestCraftableStack(Recipe<?> recipe, int maxAmount, @Nullable IntList packedItemList) {
        return new StackedContents.RecipePicker(recipe).tryPickAll(maxAmount, packedItemList);
    }

    public static ItemStack fromStackingIndex(int packedItem) {
        return packedItem == 0 ? ItemStack.EMPTY : new ItemStack(Item.byId(packedItem));
    }

    public void clear() {
        this.contents.clear();
    }

    class RecipePicker {
        private final Recipe<?> recipe;
        private final List<Ingredient> ingredients = Lists.newArrayList();
        private final int ingredientCount;
        private final int[] items;
        private final int itemCount;
        private final BitSet data;
        private final IntList path = new IntArrayList();

        public RecipePicker(Recipe<?> recipe) {
            this.recipe = recipe;
            this.ingredients.addAll(recipe.getIngredients());
            this.ingredients.removeIf(Ingredient::isEmpty);
            this.ingredientCount = this.ingredients.size();
            this.items = this.getUniqueAvailableIngredientItems();
            this.itemCount = this.items.length;
            this.data = new BitSet(this.ingredientCount + this.itemCount + this.ingredientCount + this.ingredientCount * this.itemCount);

            for (int i = 0; i < this.ingredients.size(); i++) {
                IntList intList = this.ingredients.get(i).getStackingIds();

                for (int j = 0; j < this.itemCount; j++) {
                    if (intList.contains(this.items[j])) {
                        this.data.set(this.getIndex(true, j, i));
                    }
                }
            }
        }

        public boolean tryPick(int maxAmount, @Nullable IntList list) {
            if (maxAmount <= 0) {
                return true;
            }

            int i;
            for (i = 0; this.dfs(maxAmount); i++) {
                StackedContents.this.take(this.items[this.path.getInt(0)], maxAmount);
                int j = this.path.size() - 1;
                this.setSatisfied(this.path.getInt(j));

                for (int k = 0; k < j; k++) {
                    this.toggleResidual((k & 1) == 0, this.path.get(k), this.path.get(k + 1));
                }

                this.path.clear();
                this.data.clear(0, this.ingredientCount + this.itemCount);
            }

            boolean bl = i == this.ingredientCount;
            boolean bl2 = bl && list != null;
            if (bl2) {
                list.clear();
            }

            this.data.clear(0, this.ingredientCount + this.itemCount + this.ingredientCount);
            int l = 0;
            List<Ingredient> list2 = this.recipe.getIngredients();

            for (int m = 0; m < list2.size(); m++) {
                if (bl2 && list2.get(m).isEmpty()) {
                    list.add(0);
                } else {
                    for (int n = 0; n < this.itemCount; n++) {
                        if (this.hasResidual(false, l, n)) {
                            this.toggleResidual(true, n, l);
                            StackedContents.this.put(this.items[n], maxAmount);
                            if (bl2) {
                                list.add(this.items[n]);
                            }
                        }
                    }

                    l++;
                }
            }

            return bl;
        }

        private int[] getUniqueAvailableIngredientItems() {
            IntCollection intCollection = new IntAVLTreeSet();

            for (Ingredient ingredient : this.ingredients) {
                intCollection.addAll(ingredient.getStackingIds());
            }

            IntIterator intIterator = intCollection.iterator();

            while (intIterator.hasNext()) {
                if (!StackedContents.this.has(intIterator.nextInt())) {
                    intIterator.remove();
                }
            }

            return intCollection.toIntArray();
        }

        private boolean dfs(int amount) {
            int i = this.itemCount;

            for (int j = 0; j < i; j++) {
                if (StackedContents.this.contents.get(this.items[j]) >= amount) {
                    this.visit(false, j);

                    while (!this.path.isEmpty()) {
                        int k = this.path.size();
                        boolean bl = (k & 1) == 1;
                        int l = this.path.getInt(k - 1);
                        if (!bl && !this.isSatisfied(l)) {
                            break;
                        }

                        int m = bl ? this.ingredientCount : i;
                        int n = 0;

                        while (true) {
                            if (n < m) {
                                if (this.hasVisited(bl, n) || !this.hasConnection(bl, l, n) || !this.hasResidual(bl, l, n)) {
                                    n++;
                                    continue;
                                }

                                this.visit(bl, n);
                            }

                            n = this.path.size();
                            if (n == k) {
                                this.path.removeInt(n - 1);
                            }
                            break;
                        }
                    }

                    if (!this.path.isEmpty()) {
                        return true;
                    }
                }
            }

            return false;
        }

        private boolean isSatisfied(int i) {
            return this.data.get(this.getSatisfiedIndex(i));
        }

        private void setSatisfied(int i) {
            this.data.set(this.getSatisfiedIndex(i));
        }

        private int getSatisfiedIndex(int i) {
            return this.ingredientCount + this.itemCount + i;
        }

        private boolean hasConnection(boolean bl, int i, int j) {
            return this.data.get(this.getIndex(bl, i, j));
        }

        private boolean hasResidual(boolean bl, int i, int j) {
            return bl != this.data.get(1 + this.getIndex(bl, i, j));
        }

        private void toggleResidual(boolean bl, int i, int j) {
            this.data.flip(1 + this.getIndex(bl, i, j));
        }

        private int getIndex(boolean bl, int i, int j) {
            int k = bl ? i * this.ingredientCount + j : j * this.ingredientCount + i;
            return this.ingredientCount + this.itemCount + this.ingredientCount + 2 * k;
        }

        private void visit(boolean bl, int i) {
            this.data.set(this.getVisitedIndex(bl, i));
            this.path.add(i);
        }

        private boolean hasVisited(boolean bl, int i) {
            return this.data.get(this.getVisitedIndex(bl, i));
        }

        private int getVisitedIndex(boolean bl, int i) {
            return (bl ? 0 : this.ingredientCount) + i;
        }

        public int tryPickAll(int i, @Nullable IntList list) {
            int j = 0;
            int k = Math.min(i, this.getMinIngredientCount()) + 1;

            while (true) {
                int l = (j + k) / 2;
                if (this.tryPick(l, null)) {
                    if (k - j <= 1) {
                        if (l > 0) {
                            this.tryPick(l, list);
                        }

                        return l;
                    }

                    j = l;
                } else {
                    k = l;
                }
            }
        }

        private int getMinIngredientCount() {
            int i = Integer.MAX_VALUE;

            for (Ingredient ingredient : this.ingredients) {
                int j = 0;

                for (int k : ingredient.getStackingIds()) {
                    j = Math.max(j, StackedContents.this.contents.get(k));
                }

                if (i > 0) {
                    i = Math.min(i, j);
                }
            }

            return i;
        }
    }
}

