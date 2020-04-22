package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeHolder, StackedContentsCompatible, TickableBlockEntity {
    private static final int[] SLOTS_FOR_UP = new int[]{0};
    private static final int[] SLOTS_FOR_DOWN = new int[]{2, 1};
    private static final int[] SLOTS_FOR_SIDES = new int[]{1};
    protected NonNullList<ItemStack> items;
    private int litTime;
    private int litDuration;
    private int cookingProgress;
    private int cookingTotalTime;
    protected final ContainerData dataAccess;
    private final Object2IntOpenHashMap<ResourceLocation> recipesUsed;
    protected final RecipeType<? extends AbstractCookingRecipe> recipeType;

    protected AbstractFurnaceBlockEntity(BlockEntityType<?> blockEntityType, RecipeType<? extends AbstractCookingRecipe> recipeType) {
        super(blockEntityType);
        this.items = NonNullList.withSize(3, ItemStack.EMPTY);
        this.dataAccess = new ContainerData() {
            public int get(int i) {
                switch (i) {
                    case 0:
                        return AbstractFurnaceBlockEntity.this.litTime;
                    case 1:
                        return AbstractFurnaceBlockEntity.this.litDuration;
                    case 2:
                        return AbstractFurnaceBlockEntity.this.cookingProgress;
                    case 3:
                        return AbstractFurnaceBlockEntity.this.cookingTotalTime;
                    default:
                        return 0;
                }
            }

            public void set(int i, int j) {
                switch (i) {
                    case 0:
                        AbstractFurnaceBlockEntity.this.litTime = j;
                        break;
                    case 1:
                        AbstractFurnaceBlockEntity.this.litDuration = j;
                        break;
                    case 2:
                        AbstractFurnaceBlockEntity.this.cookingProgress = j;
                        break;
                    case 3:
                        AbstractFurnaceBlockEntity.this.cookingTotalTime = j;
                }

            }

            public int getCount() {
                return 4;
            }
        };
        this.recipesUsed = new Object2IntOpenHashMap();
        this.recipeType = recipeType;
    }

    public static Map<Item, Integer> getFuel() {
        Map<Item, Integer> map = Maps.newLinkedHashMap();
        add(map, (ItemLike)Items.LAVA_BUCKET, 20000);
        add(map, (ItemLike)Blocks.COAL_BLOCK, 16000);
        add(map, (ItemLike)Items.BLAZE_ROD, 2400);
        add(map, (ItemLike)Items.COAL, 1600);
        add(map, (ItemLike)Items.CHARCOAL, 1600);
        add(map, (Tag)ItemTags.LOGS, 300);
        add(map, (Tag)ItemTags.PLANKS, 300);
        add(map, (Tag)ItemTags.WOODEN_STAIRS, 300);
        add(map, (Tag)ItemTags.WOODEN_SLABS, 150);
        add(map, (Tag)ItemTags.WOODEN_TRAPDOORS, 300);
        add(map, (Tag)ItemTags.WOODEN_PRESSURE_PLATES, 300);
        add(map, (ItemLike)Blocks.OAK_FENCE, 300);
        add(map, (ItemLike)Blocks.BIRCH_FENCE, 300);
        add(map, (ItemLike)Blocks.SPRUCE_FENCE, 300);
        add(map, (ItemLike)Blocks.JUNGLE_FENCE, 300);
        add(map, (ItemLike)Blocks.DARK_OAK_FENCE, 300);
        add(map, (ItemLike)Blocks.ACACIA_FENCE, 300);
        add(map, (ItemLike)Blocks.OAK_FENCE_GATE, 300);
        add(map, (ItemLike)Blocks.BIRCH_FENCE_GATE, 300);
        add(map, (ItemLike)Blocks.SPRUCE_FENCE_GATE, 300);
        add(map, (ItemLike)Blocks.JUNGLE_FENCE_GATE, 300);
        add(map, (ItemLike)Blocks.DARK_OAK_FENCE_GATE, 300);
        add(map, (ItemLike)Blocks.ACACIA_FENCE_GATE, 300);
        add(map, (ItemLike)Blocks.NOTE_BLOCK, 300);
        add(map, (ItemLike)Blocks.BOOKSHELF, 300);
        add(map, (ItemLike)Blocks.LECTERN, 300);
        add(map, (ItemLike)Blocks.JUKEBOX, 300);
        add(map, (ItemLike)Blocks.CHEST, 300);
        add(map, (ItemLike)Blocks.TRAPPED_CHEST, 300);
        add(map, (ItemLike)Blocks.CRAFTING_TABLE, 300);
        add(map, (ItemLike)Blocks.DAYLIGHT_DETECTOR, 300);
        add(map, (Tag)ItemTags.BANNERS, 300);
        add(map, (ItemLike)Items.BOW, 300);
        add(map, (ItemLike)Items.FISHING_ROD, 300);
        add(map, (ItemLike)Blocks.LADDER, 300);
        add(map, (Tag)ItemTags.SIGNS, 200);
        add(map, (ItemLike)Items.WOODEN_SHOVEL, 200);
        add(map, (ItemLike)Items.WOODEN_SWORD, 200);
        add(map, (ItemLike)Items.WOODEN_HOE, 200);
        add(map, (ItemLike)Items.WOODEN_AXE, 200);
        add(map, (ItemLike)Items.WOODEN_PICKAXE, 200);
        add(map, (Tag)ItemTags.WOODEN_DOORS, 200);
        add(map, (Tag)ItemTags.BOATS, 1200);
        add(map, (Tag)ItemTags.WOOL, 100);
        add(map, (Tag)ItemTags.WOODEN_BUTTONS, 100);
        add(map, (ItemLike)Items.STICK, 100);
        add(map, (Tag)ItemTags.SAPLINGS, 100);
        add(map, (ItemLike)Items.BOWL, 100);
        add(map, (Tag)ItemTags.CARPETS, 67);
        add(map, (ItemLike)Blocks.DRIED_KELP_BLOCK, 4001);
        add(map, (ItemLike)Items.CROSSBOW, 300);
        add(map, (ItemLike)Blocks.BAMBOO, 50);
        add(map, (ItemLike)Blocks.DEAD_BUSH, 100);
        add(map, (ItemLike)Blocks.SCAFFOLDING, 400);
        add(map, (ItemLike)Blocks.LOOM, 300);
        add(map, (ItemLike)Blocks.BARREL, 300);
        add(map, (ItemLike)Blocks.CARTOGRAPHY_TABLE, 300);
        add(map, (ItemLike)Blocks.FLETCHING_TABLE, 300);
        add(map, (ItemLike)Blocks.SMITHING_TABLE, 300);
        add(map, (ItemLike)Blocks.COMPOSTER, 300);
        return map;
    }

    private static boolean isNeverAFurnaceFuel(Item item) {
        return ItemTags.NON_FLAMMABLE_WOOD.contains(item);
    }

    private static void add(Map<Item, Integer> map, Tag<Item> tag, int i) {
        Iterator var3 = tag.getValues().iterator();

        while(var3.hasNext()) {
            Item item = (Item)var3.next();
            if (!isNeverAFurnaceFuel(item)) {
                map.put(item, i);
            }
        }

    }

    private static void add(Map<Item, Integer> map, ItemLike itemLike, int i) {
        Item item = itemLike.asItem();
        if (isNeverAFurnaceFuel(item)) {
            if (SharedConstants.IS_RUNNING_IN_IDE) {
                throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("A developer tried to explicitly make fire resistant item " + item.getName((ItemStack)null).getString() + " a furnace fuel. That will not work!"));
            }
        } else {
            map.put(item, i);
        }
    }

    private boolean isLit() {
        return this.litTime > 0;
    }

    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(compoundTag, this.items);
        this.litTime = compoundTag.getShort("BurnTime");
        this.cookingProgress = compoundTag.getShort("CookTime");
        this.cookingTotalTime = compoundTag.getShort("CookTimeTotal");
        this.litDuration = this.getBurnDuration((ItemStack)this.items.get(1));
        CompoundTag compoundTag2 = compoundTag.getCompound("RecipesUsed");
        Iterator var4 = compoundTag2.getAllKeys().iterator();

        while(var4.hasNext()) {
            String string = (String)var4.next();
            this.recipesUsed.put(new ResourceLocation(string), compoundTag2.getInt(string));
        }

    }

    public CompoundTag save(CompoundTag compoundTag) {
        super.save(compoundTag);
        compoundTag.putShort("BurnTime", (short)this.litTime);
        compoundTag.putShort("CookTime", (short)this.cookingProgress);
        compoundTag.putShort("CookTimeTotal", (short)this.cookingTotalTime);
        ContainerHelper.saveAllItems(compoundTag, this.items);
        CompoundTag compoundTag2 = new CompoundTag();
        this.recipesUsed.forEach((resourceLocation, integer) -> {
            compoundTag2.putInt(resourceLocation.toString(), integer);
        });
        compoundTag.put("RecipesUsed", compoundTag2);
        return compoundTag;
    }

    public void tick() {
        boolean bl = this.isLit();
        boolean bl2 = false;
        if (this.isLit()) {
            --this.litTime;
        }

        if (!this.level.isClientSide) {
            ItemStack itemStack = (ItemStack)this.items.get(1);
            if (!this.isLit() && (itemStack.isEmpty() || ((ItemStack)this.items.get(0)).isEmpty())) {
                if (!this.isLit() && this.cookingProgress > 0) {
                    this.cookingProgress = Mth.clamp(this.cookingProgress - 2, 0, this.cookingTotalTime);
                }
            } else {
                Recipe<?> recipe = (Recipe)this.level.getRecipeManager().getRecipeFor(this.recipeType, this, this.level).orElse((Object)null);
                if (!this.isLit() && this.canBurn(recipe)) {
                    this.litTime = this.getBurnDuration(itemStack);
                    this.litDuration = this.litTime;
                    if (this.isLit()) {
                        bl2 = true;
                        if (!itemStack.isEmpty()) {
                            Item item = itemStack.getItem();
                            itemStack.shrink(1);
                            if (itemStack.isEmpty()) {
                                Item item2 = item.getCraftingRemainingItem();
                                this.items.set(1, item2 == null ? ItemStack.EMPTY : new ItemStack(item2));
                            }
                        }
                    }
                }

                if (this.isLit() && this.canBurn(recipe)) {
                    ++this.cookingProgress;
                    if (this.cookingProgress == this.cookingTotalTime) {
                        this.cookingProgress = 0;
                        this.cookingTotalTime = this.getTotalCookTime();
                        this.burn(recipe);
                        bl2 = true;
                    }
                } else {
                    this.cookingProgress = 0;
                }
            }

            if (bl != this.isLit()) {
                bl2 = true;
                this.level.setBlock(this.worldPosition, (BlockState)this.level.getBlockState(this.worldPosition).setValue(AbstractFurnaceBlock.LIT, this.isLit()), 3);
            }
        }

        if (bl2) {
            this.setChanged();
        }

    }

    protected boolean canBurn(@Nullable Recipe<?> recipe) {
        if (!((ItemStack)this.items.get(0)).isEmpty() && recipe != null) {
            ItemStack itemStack = recipe.getResultItem();
            if (itemStack.isEmpty()) {
                return false;
            } else {
                ItemStack itemStack2 = (ItemStack)this.items.get(2);
                if (itemStack2.isEmpty()) {
                    return true;
                } else if (!itemStack2.sameItem(itemStack)) {
                    return false;
                } else if (itemStack2.getCount() < this.getMaxStackSize() && itemStack2.getCount() < itemStack2.getMaxStackSize()) {
                    return true;
                } else {
                    return itemStack2.getCount() < itemStack.getMaxStackSize();
                }
            }
        } else {
            return false;
        }
    }

    private void burn(@Nullable Recipe<?> recipe) {
        if (recipe != null && this.canBurn(recipe)) {
            ItemStack itemStack = (ItemStack)this.items.get(0);
            ItemStack itemStack2 = recipe.getResultItem();
            ItemStack itemStack3 = (ItemStack)this.items.get(2);
            if (itemStack3.isEmpty()) {
                this.items.set(2, itemStack2.copy());
            } else if (itemStack3.getItem() == itemStack2.getItem()) {
                itemStack3.grow(1);
            }

            if (!this.level.isClientSide) {
                this.setRecipeUsed(recipe);
            }

            if (itemStack.getItem() == Blocks.WET_SPONGE.asItem() && !((ItemStack)this.items.get(1)).isEmpty() && ((ItemStack)this.items.get(1)).getItem() == Items.BUCKET) {
                this.items.set(1, new ItemStack(Items.WATER_BUCKET));
            }

            itemStack.shrink(1);
        }
    }

    protected int getBurnDuration(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0;
        } else {
            Item item = itemStack.getItem();
            return (Integer)getFuel().getOrDefault(item, 0);
        }
    }

    protected int getTotalCookTime() {
        return (Integer)this.level.getRecipeManager().getRecipeFor(this.recipeType, this, this.level).map(AbstractCookingRecipe::getCookingTime).orElse(200);
    }

    public static boolean isFuel(ItemStack itemStack) {
        return getFuel().containsKey(itemStack.getItem());
    }

    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        } else {
            return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
        }
    }

    public boolean canPlaceItemThroughFace(int i, ItemStack itemStack, @Nullable Direction direction) {
        return this.canPlaceItem(i, itemStack);
    }

    public boolean canTakeItemThroughFace(int i, ItemStack itemStack, Direction direction) {
        if (direction == Direction.DOWN && i == 1) {
            Item item = itemStack.getItem();
            if (item != Items.WATER_BUCKET && item != Items.BUCKET) {
                return false;
            }
        }

        return true;
    }

    public int getContainerSize() {
        return this.items.size();
    }

    public boolean isEmpty() {
        Iterator var1 = this.items.iterator();

        ItemStack itemStack;
        do {
            if (!var1.hasNext()) {
                return true;
            }

            itemStack = (ItemStack)var1.next();
        } while(itemStack.isEmpty());

        return false;
    }

    public ItemStack getItem(int i) {
        return (ItemStack)this.items.get(i);
    }

    public ItemStack removeItem(int i, int j) {
        return ContainerHelper.removeItem(this.items, i, j);
    }

    public ItemStack removeItemNoUpdate(int i) {
        return ContainerHelper.takeItem(this.items, i);
    }

    public void setItem(int i, ItemStack itemStack) {
        ItemStack itemStack2 = (ItemStack)this.items.get(i);
        boolean bl = !itemStack.isEmpty() && itemStack.sameItem(itemStack2) && ItemStack.tagMatches(itemStack, itemStack2);
        this.items.set(i, itemStack);
        if (itemStack.getCount() > this.getMaxStackSize()) {
            itemStack.setCount(this.getMaxStackSize());
        }

        if (i == 0 && !bl) {
            this.cookingTotalTime = this.getTotalCookTime();
            this.cookingProgress = 0;
            this.setChanged();
        }

    }

    public boolean stillValid(Player player) {
        if (this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        } else {
            return player.distanceToSqr((double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 0.5, (double)this.worldPosition.getZ() + 0.5) <= 64.0;
        }
    }

    public boolean canPlaceItem(int i, ItemStack itemStack) {
        if (i == 2) {
            return false;
        } else if (i != 1) {
            return true;
        } else {
            ItemStack itemStack2 = (ItemStack)this.items.get(1);
            return isFuel(itemStack) || itemStack.getItem() == Items.BUCKET && itemStack2.getItem() != Items.BUCKET;
        }
    }

    public void clearContent() {
        this.items.clear();
    }

    public void setRecipeUsed(@Nullable Recipe<?> recipe) {
        if (recipe != null) {
            ResourceLocation resourceLocation = recipe.getId();
            this.recipesUsed.addTo(resourceLocation, 1);
        }

    }

    @Nullable
    public Recipe<?> getRecipeUsed() {
        return null;
    }

    public void awardUsedRecipes(Player player) {
    }

    public void awardUsedRecipesAndPopExperience(Player player) {
        List<Recipe<?>> list = this.getRecipesToAwardAndPopExperience(player.level, player.position());
        player.awardRecipes(list);
        this.recipesUsed.clear();
    }

    public List<Recipe<?>> getRecipesToAwardAndPopExperience(Level level, Vec3 vec3) {
        List<Recipe<?>> list = Lists.newArrayList();
        ObjectIterator var4 = this.recipesUsed.object2IntEntrySet().iterator();

        while(var4.hasNext()) {
            Object2IntMap.Entry<ResourceLocation> entry = (Object2IntMap.Entry)var4.next();
            level.getRecipeManager().byKey((ResourceLocation)entry.getKey()).ifPresent((recipe) -> {
                list.add(recipe);
                createExperience(level, vec3, entry.getIntValue(), ((AbstractCookingRecipe)recipe).getExperience());
            });
        }

        return list;
    }

    private static void createExperience(Level level, Vec3 vec3, int i, float f) {
        int j = Mth.floor((float)i * f);
        float g = Mth.frac((float)i * f);
        if (g != 0.0F && Math.random() < (double)g) {
            ++j;
        }

        while(j > 0) {
            int k = ExperienceOrb.getExperienceValue(j);
            j -= k;
            level.addFreshEntity(new ExperienceOrb(level, vec3.x, vec3.y, vec3.z, k));
        }

    }

    public void fillStackedContents(StackedContents stackedContents) {
        Iterator var2 = this.items.iterator();

        while(var2.hasNext()) {
            ItemStack itemStack = (ItemStack)var2.next();
            stackedContents.accountStack(itemStack);
        }

    }
}

