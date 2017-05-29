package net.minecraft.item;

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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;

@Environment(EnvType.CLIENT)
public class StackedContents {
    public final Int2IntMap contents = new Int2IntOpenHashMap();

    public void addUnenchantedInput(ItemStack itemStack) {
        if (!itemStack.isEmpty() && !itemStack.isDamaged() && !itemStack.hasEnchantments() && !itemStack.hasCustomHoverName()) {
            int i = getStackingIndex(itemStack);
            int j = itemStack.getSize();
            this.addInput(i, j);
        }
    }

    public static int getStackingIndex(ItemStack itemStack) {
        Item item = itemStack.getItem();
        int i = item.hasCustomData() ? itemStack.getMetadata() : 0;
        return Item.REGISTRY.getId(item) << 16 | i & 65535;
    }

    public boolean contains(int i) {
        return this.contents.get(i) > 0;
    }

    public int consume(int i, int j) {
        int k = this.contents.get(i);
        if (k >= j) {
            this.contents.put(i, k - j);
            return i;
        } else {
            return 0;
        }
    }

    private void addInput(int i, int j) {
        this.contents.put(i, this.contents.get(i) + j);
    }

    public boolean canCraft(Recipe recipe, @Nullable IntList intList) {
        return this.canCraft(recipe, intList, 1);
    }

    public boolean canCraft(Recipe recipe, @Nullable IntList intList, int i) {
        return new StackedContents.Matcher(recipe).canCraft(i, intList);
    }

    public int countCrafts(Recipe recipe, @Nullable IntList intList) {
        return this.countCrafts(recipe, Integer.MAX_VALUE, intList);
    }

    public int countCrafts(Recipe recipe, int i, @Nullable IntList intList) {
        return new StackedContents.Matcher(recipe).countCrafts(i, intList);
    }

    public static ItemStack fromStackingIndex(int i) {
        return i == 0 ? ItemStack.EMPTY : new ItemStack(Item.byId(i >> 16 & 65535), 1, i & 65535);
    }

    public void clear() {
        this.contents.clear();
    }

    @Environment(EnvType.CLIENT)
    class Matcher {
        private final Recipe recipe;
        private final List<Ingredient> ingredients = Lists.newArrayList();
        private final int totalIngredients;
        private final int[] requiredItems;
        private final int totalRequiredItems;
        private final BitSet requirementsMatrix;
        private IntList ingredientItemLookup = new IntArrayList();

        public Matcher(Recipe recipe) {
            this.recipe = recipe;
            this.ingredients.addAll(recipe.getIngredients());
            this.ingredients.removeIf(ingredient -> ingredient == Ingredient.EMPTY);
            this.totalIngredients = this.ingredients.size();
            this.requiredItems = this.createItemRequirementList();
            this.totalRequiredItems = this.requiredItems.length;
            this.requirementsMatrix = new BitSet(
                this.totalIngredients + this.totalRequiredItems + this.totalIngredients + this.totalIngredients * this.totalRequiredItems
            );

            for (int i = 0; i < this.ingredients.size(); i++) {
                IntList intList = this.ingredients.get(i).getIds();

                for (int j = 0; j < this.totalRequiredItems; j++) {
                    if (intList.contains(this.requiredItems[j])) {
                        this.requirementsMatrix.set(this.getRequirementIndex(true, j, i));
                    }
                }
            }
        }

        public boolean canCraft(int i, @Nullable IntList intList) {
            if (i <= 0) {
                return true;
            }

            int j;
            for (j = 0; this.checkRequirements(i); j++) {
                StackedContents.this.consume(this.requiredItems[this.ingredientItemLookup.getInt(0)], i);
                int k = this.ingredientItemLookup.size() - 1;
                this.unfulfillRequirement(this.ingredientItemLookup.getInt(k));

                for (int l = 0; l < k; l++) {
                    this.flipRequirement((l & 1) == 0, this.ingredientItemLookup.get(l), this.ingredientItemLookup.get(l + 1));
                }

                this.ingredientItemLookup.clear();
                this.requirementsMatrix.clear(0, this.totalIngredients + this.totalRequiredItems);
            }

            boolean bl = j == this.totalIngredients;
            boolean bl2 = bl && intList != null;
            if (bl2) {
                intList.clear();
            }

            this.requirementsMatrix.clear(0, this.totalIngredients + this.totalRequiredItems + this.totalIngredients);
            int m = 0;
            List<Ingredient> list = this.recipe.getIngredients();

            for (int n = 0; n < list.size(); n++) {
                if (bl2 && list.get(n) == Ingredient.EMPTY) {
                    intList.add(0);
                } else {
                    for (int o = 0; o < this.totalRequiredItems; o++) {
                        if (this.checkRequirement(false, m, o)) {
                            this.flipRequirement(true, o, m);
                            StackedContents.this.addInput(this.requiredItems[o], i);
                            if (bl2) {
                                intList.add(this.requiredItems[o]);
                            }
                        }
                    }

                    m++;
                }
            }

            return bl;
        }

        private int[] createItemRequirementList() {
            IntCollection intCollection = new IntAVLTreeSet();

            for (Ingredient ingredient : this.ingredients) {
                intCollection.addAll(ingredient.getIds());
            }

            IntIterator intIterator = intCollection.iterator();

            while (intIterator.hasNext()) {
                if (!StackedContents.this.contains(intIterator.nextInt())) {
                    intIterator.remove();
                }
            }

            return intCollection.toIntArray();
        }

        private boolean checkRequirements(int i) {
            int j = this.totalRequiredItems;

            for (int k = 0; k < j; k++) {
                if (StackedContents.this.contents.get(this.requiredItems[k]) >= i) {
                    this.addRequirement(false, k);

                    while (!this.ingredientItemLookup.isEmpty()) {
                        int l = this.ingredientItemLookup.size();
                        boolean bl = (l & 1) == 1;
                        int m = this.ingredientItemLookup.getInt(l - 1);
                        if (!bl && !this.getRequirement(m)) {
                            break;
                        }

                        int n = bl ? this.totalIngredients : j;
                        int o = 0;

                        while (true) {
                            if (o < n) {
                                if (this.isRequirementUnfulfilled(bl, o) || !this.needsRequirement(bl, m, o) || !this.checkRequirement(bl, m, o)) {
                                    o++;
                                    continue;
                                }

                                this.addRequirement(bl, o);
                            }

                            o = this.ingredientItemLookup.size();
                            if (o == l) {
                                this.ingredientItemLookup.removeInt(o - 1);
                            }
                            break;
                        }
                    }

                    if (!this.ingredientItemLookup.isEmpty()) {
                        return true;
                    }
                }
            }

            return false;
        }

        private boolean getRequirement(int i) {
            return this.requirementsMatrix.get(this.getRequirementIndex(i));
        }

        private void unfulfillRequirement(int i) {
            this.requirementsMatrix.set(this.getRequirementIndex(i));
        }

        private int getRequirementIndex(int i) {
            return this.totalIngredients + this.totalRequiredItems + i;
        }

        private boolean needsRequirement(boolean bl, int i, int j) {
            return this.requirementsMatrix.get(this.getRequirementIndex(bl, i, j));
        }

        private boolean checkRequirement(boolean bl, int i, int j) {
            return bl != this.requirementsMatrix.get(1 + this.getRequirementIndex(bl, i, j));
        }

        private void flipRequirement(boolean bl, int i, int j) {
            this.requirementsMatrix.flip(1 + this.getRequirementIndex(bl, i, j));
        }

        private int getRequirementIndex(boolean bl, int i, int j) {
            int k = bl ? i * this.totalIngredients + j : j * this.totalIngredients + i;
            return this.totalIngredients + this.totalRequiredItems + this.totalIngredients + 2 * k;
        }

        private void addRequirement(boolean bl, int i) {
            this.requirementsMatrix.set(this.getRequirementIndex(bl, i));
            this.ingredientItemLookup.add(i);
        }

        private boolean isRequirementUnfulfilled(boolean bl, int i) {
            return this.requirementsMatrix.get(this.getRequirementIndex(bl, i));
        }

        private int getRequirementIndex(boolean bl, int i) {
            return (bl ? 0 : this.totalIngredients) + i;
        }

        public int countCrafts(int i, @Nullable IntList intList) {
            int j = 0;
            int k = Math.min(i, this.getMaximumCrafts()) + 1;

            while (true) {
                int l = (j + k) / 2;
                if (this.canCraft(l, null)) {
                    if (k - j <= 1) {
                        if (l > 0) {
                            this.canCraft(l, intList);
                        }

                        return l;
                    }

                    j = l;
                } else {
                    k = l;
                }
            }
        }

        private int getMaximumCrafts() {
            int i = Integer.MAX_VALUE;

            for (Ingredient ingredient : this.ingredients) {
                int j = 0;

                for (int k : ingredient.getIds()) {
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

