package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeInputProvider;
import net.minecraft.crafting.recipe.RecipeUnlocker;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.FurnaceFuelSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.StackedContents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FurnaceBlockEntity extends InventoryBlockEntity implements SidedInventory, RecipeUnlocker, RecipeInputProvider, Tickable {
    private static final int[] INVENTORY_SLOTS_TOP = new int[]{0};
    private static final int[] INVENTORY_SLOTS_BOTTOM = new int[]{2, 1};
    private static final int[] INVENTORY_SLOTS_SIDES = new int[]{1};
    private DefaultedList<ItemStack> inventory = DefaultedList.of(3, ItemStack.EMPTY);
    private int fuelTime;
    private int totalFuelTime;
    private int cookTime;
    private int totalCookTime;
    private Text customName;
    private final Map<Identifier, Integer> usedRecipes = Maps.newHashMap();

    private static void setFuelTime(Map<Item, Integer> map, Tag<Item> tag, int i) {
        for (Item item : tag.values()) {
            map.put(item, i);
        }
    }

    private static void setFuelTime(Map<Item, Integer> map, ItemLike itemLike, int i) {
        map.put(itemLike.asItem(), i);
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
        setFuelTime(map, Blocks.OAK_TRAPDOOR, 300);
        setFuelTime(map, Blocks.ACACIA_TRAPDOOR, 300);
        setFuelTime(map, Blocks.BIRCH_TRAPDOOR, 300);
        setFuelTime(map, Blocks.DARK_OAK_TRAPDOOR, 300);
        setFuelTime(map, Blocks.JUNGLE_TRAPDOOR, 300);
        setFuelTime(map, Blocks.SPRUCE_TRAPDOOR, 300);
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
        setFuelTime(map, Blocks.JUKEBOX, 300);
        setFuelTime(map, Blocks.CHEST, 300);
        setFuelTime(map, Blocks.TRAPPED_CHEST, 300);
        setFuelTime(map, Blocks.CRAFTING_TABLE, 300);
        setFuelTime(map, Blocks.DAYLIGHT_DETECTOR, 300);
        setFuelTime(map, ItemTags.BANNERS, 300);
        setFuelTime(map, Items.BOW, 300);
        setFuelTime(map, Items.FISHING_ROD, 300);
        setFuelTime(map, Blocks.LADDER, 300);
        setFuelTime(map, Items.SIGN, 200);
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
        return map;
    }

    public FurnaceBlockEntity() {
        super(BlockEntityType.FURNACE);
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
            this.totalCookTime = this.getTotalCookTime();
            this.cookTime = 0;
            this.markDirty();
        }
    }

    @Override
    public Text getName() {
        return this.customName != null ? this.customName : new TranslatableText("container.furnace");
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.customName;
    }

    public void setCustomName(@Nullable Text text) {
        this.customName = text;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("furnace", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        InventoryHelper.fromNbt(nbtCompound, this.inventory);
        this.fuelTime = nbtCompound.getShort("BurnTime");
        this.cookTime = nbtCompound.getShort("CookTime");
        this.totalCookTime = nbtCompound.getShort("CookTimeTotal");
        this.totalFuelTime = getFuelTime(this.inventory.get(1));
        int i = nbtCompound.getShort("RecipesUsedSize");

        for (int j = 0; j < i; j++) {
            Identifier identifier = new Identifier(nbtCompound.getString("RecipeLocation" + j));
            int k = nbtCompound.getInt("RecipeAmount" + j);
            this.usedRecipes.put(identifier, k);
        }

        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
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

        if (this.customName != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(this.customName));
        }

        return nbtCompound;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    private boolean hasFuel() {
        return this.fuelTime > 0;
    }

    @Environment(EnvType.CLIENT)
    public static boolean isLit(Inventory inventory) {
        return inventory.getData(0) > 0;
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
                Recipe recipe = this.world.getCraftingManager().findRecipe(this, this.world);
                if (!this.hasFuel() && this.canCook(recipe)) {
                    this.fuelTime = getFuelTime(itemStack);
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
                        this.totalCookTime = this.getTotalCookTime();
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

    private int getTotalCookTime() {
        SmeltingRecipe smeltingRecipe = (SmeltingRecipe)this.world.getCraftingManager().findRecipe(this, this.world);
        return smeltingRecipe != null ? smeltingRecipe.getTime() : 200;
    }

    private boolean canCook(@Nullable Recipe recipe) {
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

    private void finishCooking(@Nullable Recipe recipe) {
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
                this.shouldCraftRecipe(this.world, null, recipe);
            }

            if (itemStack.getItem() == Blocks.WET_SPONGE.asItem() && !this.inventory.get(1).isEmpty() && this.inventory.get(1).getItem() == Items.BUCKET) {
                this.inventory.set(1, new ItemStack(Items.WATER_BUCKET));
            }

            itemStack.decrease(1);
        }
    }

    private static int getFuelTime(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0;
        }

        Item item = itemStack.getItem();
        return getFuelTimes().getOrDefault(item, 0);
    }

    public static boolean isFuel(ItemStack itemStack) {
        return getFuelTimes().containsKey(itemStack.getItem());
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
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
        return isFuel(itemStack) || FurnaceFuelSlot.isBucket(itemStack) && itemStack2.getItem() != Items.BUCKET;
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
    public String getMenuType() {
        return "minecraft:furnace";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new FurnaceMenu(playerInventory, this);
    }

    @Override
    public int getData(int i) {
        switch (i) {
            case 0:
                return this.fuelTime;
            case 1:
                return this.totalFuelTime;
            case 2:
                return this.cookTime;
            case 3:
                return this.totalCookTime;
            default:
                return 0;
        }
    }

    @Override
    public void setData(int i, int j) {
        switch (i) {
            case 0:
                this.fuelTime = j;
                break;
            case 1:
                this.totalFuelTime = j;
                break;
            case 2:
                this.cookTime = j;
                break;
            case 3:
                this.totalCookTime = j;
        }
    }

    @Override
    public int getDataSize() {
        return 4;
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }

    @Override
    public void fill(StackedContents stackedContents) {
        for (ItemStack itemStack : this.inventory) {
            stackedContents.addInput(itemStack);
        }
    }

    @Override
    public void setRecipe(Recipe recipe) {
        if (this.usedRecipes.containsKey(recipe.getId())) {
            this.usedRecipes.put(recipe.getId(), this.usedRecipes.get(recipe.getId()) + 1);
        } else {
            this.usedRecipes.put(recipe.getId(), 1);
        }
    }

    @Nullable
    @Override
    public Recipe getRecipe() {
        return null;
    }

    public Map<Identifier, Integer> getUsedRecipes() {
        return this.usedRecipes;
    }

    @Override
    public boolean shouldCraftRecipe(World world, ServerPlayerEntity serverPlayerEntity, @Nullable Recipe recipe) {
        if (recipe != null) {
            this.setRecipe(recipe);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void unlockLastRecipe(PlayerEntity playerEntity) {
        if (!this.world.getGameRules().getBoolean("doLimitedCrafting")) {
            List<Recipe> list = Lists.newArrayList();

            for (Identifier identifier : this.usedRecipes.keySet()) {
                Recipe recipe = playerEntity.world.getCraftingManager().getRecipe(identifier);
                if (recipe != null) {
                    list.add(recipe);
                }
            }

            playerEntity.unlockRecipes(list);
        }

        this.usedRecipes.clear();
    }
}

