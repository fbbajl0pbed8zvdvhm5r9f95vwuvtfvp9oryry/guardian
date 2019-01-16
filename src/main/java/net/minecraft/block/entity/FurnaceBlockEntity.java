package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeInputProvider;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.crafting.recipe.RecipeUnlocker;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.StackedContents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_45135695;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public abstract class FurnaceBlockEntity extends InventoryBlockEntity implements SidedInventory, RecipeUnlocker, RecipeInputProvider, Tickable {
    private static final int[] INVENTORY_SLOTS_TOP = new int[]{0};
    private static final int[] INVENTORY_SLOTS_BOTTOM = new int[]{2, 1};
    private static final int[] INVENTORY_SLOTS_SIDES = new int[]{1};
    protected DefaultedList<ItemStack> inventory = DefaultedList.of(3, ItemStack.EMPTY);
    private int fuelTime;
    private int totalFuelTime;
    private int cookTime;
    private int totalCookTime;
    protected final C_45135695 f_31105159 = new C_45135695() {
        @Override
        public int m_23397347(int i) {
            switch (i) {
                case 0:
                    return FurnaceBlockEntity.this.fuelTime;
                case 1:
                    return FurnaceBlockEntity.this.totalFuelTime;
                case 2:
                    return FurnaceBlockEntity.this.cookTime;
                case 3:
                    return FurnaceBlockEntity.this.totalCookTime;
                default:
                    return 0;
            }
        }

        @Override
        public void m_16345298(int i, int j) {
            switch (i) {
                case 0:
                    FurnaceBlockEntity.this.fuelTime = j;
                    break;
                case 1:
                    FurnaceBlockEntity.this.totalFuelTime = j;
                    break;
                case 2:
                    FurnaceBlockEntity.this.cookTime = j;
                    break;
                case 3:
                    FurnaceBlockEntity.this.totalCookTime = j;
            }
        }

        @Override
        public int m_76505058() {
            return 4;
        }
    };
    private final Map<Identifier, Integer> usedRecipes = Maps.newHashMap();
    protected final RecipeType<? extends SmeltingRecipe> f_93720341;

    protected FurnaceBlockEntity(BlockEntityType<?> blockEntityType, RecipeType<? extends SmeltingRecipe> recipeType) {
        super(blockEntityType);
        this.f_93720341 = recipeType;
    }

    public static Map<Item, Integer> getFuelTimes() {
        Map<Item, Integer> map = Maps.newLinkedHashMap();
        setFuelTime(map, Items.LAVA_BUCKET, 20000);
        setFuelTime(map, Blocks.COAL_BLOCK, 16000);
        setFuelTime(map, Items.BLAZE_ROD, 2400);
        setFuelTime(map, Items.COAL, 1600);
        setFuelTime(map, Items.CHARCOAL, 1600);
        setFuelTime(map, ItemTags.LOGS, 300);
        setFuelTime(map, ItemTags.PLANKS, 300);
        setFuelTime(map, ItemTags.WOODEN_STAIRS, 300);
        setFuelTime(map, ItemTags.WOODEN_SLABS, 150);
        setFuelTime(map, ItemTags.WOODEN_TRAPDOORS, 300);
        setFuelTime(map, ItemTags.WOODEN_PRESSURE_PLATES, 300);
        setFuelTime(map, Blocks.FENCE, 300);
        setFuelTime(map, Blocks.BIRCH_FENCE, 300);
        setFuelTime(map, Blocks.SPRUCE_FENCE, 300);
        setFuelTime(map, Blocks.JUNGLE_FENCE, 300);
        setFuelTime(map, Blocks.DARK_OAK_FENCE, 300);
        setFuelTime(map, Blocks.ACACIA_FENCE, 300);
        setFuelTime(map, Blocks.FENCE_GATE, 300);
        setFuelTime(map, Blocks.BIRCH_FENCE_GATE, 300);
        setFuelTime(map, Blocks.SPRUCE_FENCE_GATE, 300);
        setFuelTime(map, Blocks.JUNGLE_FENCE_GATE, 300);
        setFuelTime(map, Blocks.DARK_OAK_FENCE_GATE, 300);
        setFuelTime(map, Blocks.ACACIA_FENCE_GATE, 300);
        setFuelTime(map, Blocks.NOTE_BLOCK, 300);
        setFuelTime(map, Blocks.BOOKSHELF, 300);
        setFuelTime(map, Blocks.LECTERN, 300);
        setFuelTime(map, Blocks.JUKEBOX, 300);
        setFuelTime(map, Blocks.CHEST, 300);
        setFuelTime(map, Blocks.TRAPPED_CHEST, 300);
        setFuelTime(map, Blocks.CRAFTING_TABLE, 300);
        setFuelTime(map, Blocks.DAYLIGHT_DETECTOR, 300);
        setFuelTime(map, ItemTags.BANNERS, 300);
        setFuelTime(map, Items.BOW, 300);
        setFuelTime(map, Items.FISHING_ROD, 300);
        setFuelTime(map, Blocks.LADDER, 300);
        setFuelTime(map, ItemTags.SIGNS, 200);
        setFuelTime(map, Items.WOODEN_SHOVEL, 200);
        setFuelTime(map, Items.WOODEN_SWORD, 200);
        setFuelTime(map, Items.WOODEN_HOE, 200);
        setFuelTime(map, Items.WOODEN_AXE, 200);
        setFuelTime(map, Items.WOODEN_PICKAXE, 200);
        setFuelTime(map, ItemTags.WOODEN_DOORS, 200);
        setFuelTime(map, ItemTags.BOATS, 200);
        setFuelTime(map, ItemTags.WOOL, 100);
        setFuelTime(map, ItemTags.WOODEN_BUTTONS, 100);
        setFuelTime(map, Items.STICK, 100);
        setFuelTime(map, ItemTags.SAPLINGS, 100);
        setFuelTime(map, Items.BOWL, 100);
        setFuelTime(map, ItemTags.CARPETS, 67);
        setFuelTime(map, Blocks.DRIED_KELP_BLOCK, 4001);
        setFuelTime(map, Items.CROSSBOW, 300);
        setFuelTime(map, Blocks.BAMBOO, 50);
        setFuelTime(map, Blocks.DEADBUSH, 100);
        setFuelTime(map, Blocks.SCAFFOLDING, 50);
        setFuelTime(map, Blocks.LOOM, 300);
        setFuelTime(map, Blocks.BARREL, 300);
        setFuelTime(map, Blocks.CARTOGRAPHY_TABLE, 300);
        setFuelTime(map, Blocks.FLETCHING_TABLE, 300);
        setFuelTime(map, Blocks.SMITHING_TABLE, 300);
        setFuelTime(map, Blocks.COMPOSTER, 300);
        return map;
    }

    private static void setFuelTime(Map<Item, Integer> map, Tag<Item> tag, int i) {
        for (Item item : tag.values()) {
            map.put(item, i);
        }
    }

    private static void setFuelTime(Map<Item, Integer> map, ItemLike itemLike, int i) {
        map.put(itemLike.asItem(), i);
    }

    private boolean hasFuel() {
        return this.fuelTime > 0;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        InventoryHelper.fromNbt(nbtCompound, this.inventory);
        this.fuelTime = nbtCompound.getShort("BurnTime");
        this.cookTime = nbtCompound.getShort("CookTime");
        this.totalCookTime = nbtCompound.getShort("CookTimeTotal");
        this.totalFuelTime = this.getFuelTime(this.inventory.get(1));
        int i = nbtCompound.getShort("RecipesUsedSize");

        for (int j = 0; j < i; j++) {
            Identifier identifier = new Identifier(nbtCompound.getString("RecipeLocation" + j));
            int k = nbtCompound.getInt("RecipeAmount" + j);
            this.usedRecipes.put(identifier, k);
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putShort("BurnTime", (short)this.fuelTime);
        nbtCompound.putShort("CookTime", (short)this.cookTime);
        nbtCompound.putShort("CookTimeTotal", (short)this.totalCookTime);
        InventoryHelper.toNbt(nbtCompound, this.inventory);
        nbtCompound.putShort("RecipesUsedSize", (short)this.usedRecipes.size());
        int i = 0;

        for (Entry<Identifier, Integer> entry : this.usedRecipes.entrySet()) {
            nbtCompound.putString("RecipeLocation" + i, entry.getKey().toString());
            nbtCompound.putInt("RecipeAmount" + i, entry.getValue());
            i++;
        }

        return nbtCompound;
    }

    @Override
    public void tick() {
        boolean bl = this.hasFuel();
        boolean bl2 = false;
        if (this.hasFuel()) {
            this.fuelTime--;
        }

        if (!this.world.isClient) {
            ItemStack itemStack = this.inventory.get(1);
            if (this.hasFuel() || !itemStack.isEmpty() && !this.inventory.get(0).isEmpty()) {
                Recipe<?> recipe = (Recipe<?>)this.world.getCraftingManager().findRecipe(this.f_93720341, this, this.world).orElse(null);
                if (!this.hasFuel() && this.canCook(recipe)) {
                    this.fuelTime = this.getFuelTime(itemStack);
                    this.totalFuelTime = this.fuelTime;
                    if (this.hasFuel()) {
                        bl2 = true;
                        if (!itemStack.isEmpty()) {
                            Item item = itemStack.getItem();
                            itemStack.decrease(1);
                            if (itemStack.isEmpty()) {
                                Item item2 = item.getRecipeRemainder();
                                this.inventory.set(1, item2 == null ? ItemStack.EMPTY : new ItemStack(item2));
                            }
                        }
                    }
                }

                if (this.hasFuel() && this.canCook(recipe)) {
                    this.cookTime++;
                    if (this.cookTime == this.totalCookTime) {
                        this.cookTime = 0;
                        this.totalCookTime = this.m_50025340();
                        this.finishCooking(recipe);
                        bl2 = true;
                    }
                } else {
                    this.cookTime = 0;
                }
            } else if (!this.hasFuel() && this.cookTime > 0) {
                this.cookTime = MathHelper.clamp(this.cookTime - 2, 0, this.totalCookTime);
            }

            if (bl != this.hasFuel()) {
                bl2 = true;
                this.world.setBlockState(this.pos, this.world.getBlockState(this.pos).set(FurnaceBlock.LIT, this.hasFuel()), 3);
            }
        }

        if (bl2) {
            this.markDirty();
        }
    }

    protected boolean canCook(@Nullable Recipe<?> recipe) {
        if (!this.inventory.get(0).isEmpty() && recipe != null) {
            ItemStack itemStack = recipe.getResult();
            if (itemStack.isEmpty()) {
                return false;
            } else {
                ItemStack itemStack2 = this.inventory.get(2);
                if (itemStack2.isEmpty()) {
                    return true;
                } else if (!itemStack2.matchesItem(itemStack)) {
                    return false;
                } else {
                    return itemStack2.getSize() < this.getMaxStackSize() && itemStack2.getSize() < itemStack2.getMaxSize()
                        ? true
                        : itemStack2.getSize() < itemStack.getMaxSize();
                }
            }
        } else {
            return false;
        }
    }

    private void finishCooking(@Nullable Recipe<?> recipe) {
        if (recipe != null && this.canCook(recipe)) {
            ItemStack itemStack = this.inventory.get(0);
            ItemStack itemStack2 = recipe.getResult();
            ItemStack itemStack3 = this.inventory.get(2);
            if (itemStack3.isEmpty()) {
                this.inventory.set(2, itemStack2.copy());
            } else if (itemStack3.getItem() == itemStack2.getItem()) {
                itemStack3.increase(1);
            }

            if (!this.world.isClient) {
                this.setRecipe(recipe);
            }

            if (itemStack.getItem() == Blocks.WET_SPONGE.asItem() && !this.inventory.get(1).isEmpty() && this.inventory.get(1).getItem() == Items.BUCKET) {
                this.inventory.set(1, new ItemStack(Items.WATER_BUCKET));
            }

            itemStack.decrease(1);
        }
    }

    protected int getFuelTime(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0;
        }

        Item item = itemStack.getItem();
        return getFuelTimes().getOrDefault(item, 0);
    }

    protected int m_50025340() {
        return this.world.getCraftingManager().findRecipe(this.f_93720341, this, this.world).map(SmeltingRecipe::getTime).orElse(200);
    }

    public static boolean isFuel(ItemStack itemStack) {
        return getFuelTimes().containsKey(itemStack.getItem());
    }

    @Override
    public int[] getSlots(Direction direction) {
        if (direction == Direction.DOWN) {
            return INVENTORY_SLOTS_BOTTOM;
        } else {
            return direction == Direction.UP ? INVENTORY_SLOTS_TOP : INVENTORY_SLOTS_SIDES;
        }
    }

    @Override
    public boolean canPushItem(int i, ItemStack itemStack, @Nullable Direction direction) {
        return this.isItemAllowed(i, itemStack);
    }

    @Override
    public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
        if (direction == Direction.DOWN && i == 1) {
            Item item = itemStack.getItem();
            if (item != Items.WATER_BUCKET && item != Items.BUCKET) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int getSize() {
        return this.inventory.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.inventory) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        return this.inventory.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        return InventoryHelper.split(this.inventory, i, j);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.inventory, i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        ItemStack itemStack2 = this.inventory.get(i);
        boolean bl = !itemStack.isEmpty() && itemStack.matchesItem(itemStack2) && ItemStack.matchesNbt(itemStack, itemStack2);
        this.inventory.set(i, itemStack);
        if (itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }

        if (i == 0 && !bl) {
            this.totalCookTime = this.m_50025340();
            this.cookTime = 0;
            this.markDirty();
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        if (i == 2) {
            return false;
        }

        if (i != 1) {
            return true;
        }

        ItemStack itemStack2 = this.inventory.get(1);
        return isFuel(itemStack) || itemStack.getItem() == Items.BUCKET && itemStack2.getItem() != Items.BUCKET;
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }

    @Override
    public void setRecipe(@Nullable Recipe<?> recipe) {
        if (recipe != null) {
            this.usedRecipes.compute(recipe.getId(), (identifier, integer) -> 1 + (integer == null ? 0 : integer));
        }
    }

    @Nullable
    @Override
    public Recipe<?> getRecipe() {
        return null;
    }

    @Override
    public void unlockLastRecipe(PlayerEntity playerEntity) {
    }

    public void m_39632670(PlayerEntity playerEntity) {
        if (!this.world.getGameRules().getBoolean("doLimitedCrafting")) {
            List<Recipe<?>> list = Lists.newArrayList();

            for (Entry<Identifier, Integer> entry : this.usedRecipes.entrySet()) {
                playerEntity.world.getCraftingManager().getRecipe(entry.getKey()).ifPresent(recipe -> {
                    list.add((Recipe<?>)recipe);
                    m_07865989(playerEntity, entry.getValue(), ((SmeltingRecipe)recipe).getXp());
                });
            }

            playerEntity.unlockRecipes(list);
        }

        this.usedRecipes.clear();
    }

    private static void m_07865989(PlayerEntity playerEntity, int i, float f) {
        if (f == 0.0F) {
            i = 0;
        } else if (f < 1.0F) {
            int j = MathHelper.floor(i * f);
            if (j < MathHelper.ceil(i * f) && Math.random() < i * f - j) {
                j++;
            }

            i = j;
        }

        while (i > 0) {
            int k = ExperienceOrbEntity.roundSize(i);
            i -= k;
            playerEntity.world.addEntity(new ExperienceOrbEntity(playerEntity.world, playerEntity.x, playerEntity.y + 0.5, playerEntity.z + 0.5, k));
        }
    }

    @Override
    public void fill(StackedContents stackedContents) {
        for (ItemStack itemStack : this.inventory) {
            stackedContents.addInput(itemStack);
        }
    }
}

