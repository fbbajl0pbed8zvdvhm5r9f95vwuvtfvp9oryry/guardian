package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.material.Material;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.FurnaceFuelSlot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public class FurnaceBlockEntity extends InventoryBlockEntity implements Tickable, SidedInventory {
    private static final int[] INVENTORY_SLOTS_TOP = new int[]{0};
    private static final int[] INVENTORY_SLOTS_BOTTOM = new int[]{2, 1};
    private static final int[] INVENTORY_SLOTS_SIDES = new int[]{1};
    private ItemStack[] inventory = new ItemStack[3];
    private int fuelTime;
    private int totalFuelTime;
    private int cookTime;
    private int totalCookTime;
    private String customName;

    @Override
    public int getSize() {
        return this.inventory.length;
    }

    @Nullable
    @Override
    public ItemStack getItem(int i) {
        return this.inventory[i];
    }

    @Nullable
    @Override
    public ItemStack removeItem(int i, int j) {
        return InventoryHelper.split(this.inventory, i, j);
    }

    @Nullable
    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.inventory, i);
    }

    @Override
    public void setItem(int i, @Nullable ItemStack itemStack) {
        boolean bl = itemStack != null && itemStack.matchesItem(this.inventory[i]) && ItemStack.matchesNbt(itemStack, this.inventory[i]);
        this.inventory[i] = itemStack;
        if (itemStack != null && itemStack.size > this.getMaxStackSize()) {
            itemStack.size = this.getMaxStackSize();
        }

        if (i == 0 && !bl) {
            this.totalCookTime = this.getTotalCookTime(itemStack);
            this.cookTime = 0;
            this.markDirty();
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.furnace";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    public void setCustomName(String string) {
        this.customName = string;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Furnace", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        NbtList nbtList = nbtCompound.getList("Items", 10);
        this.inventory = new ItemStack[this.getSize()];

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            int j = nbtCompound2.getByte("Slot");
            if (j >= 0 && j < this.inventory.length) {
                this.inventory[j] = ItemStack.fromNbt(nbtCompound2);
            }
        }

        this.fuelTime = nbtCompound.getShort("BurnTime");
        this.cookTime = nbtCompound.getShort("CookTime");
        this.totalCookTime = nbtCompound.getShort("CookTimeTotal");
        this.totalFuelTime = getFuelTime(this.inventory[1]);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putShort("BurnTime", (short)this.fuelTime);
        nbtCompound.putShort("CookTime", (short)this.cookTime);
        nbtCompound.putShort("CookTimeTotal", (short)this.totalCookTime);
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.inventory.length; i++) {
            if (this.inventory[i] != null) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Slot", (byte)i);
                this.inventory[i].writeNbt(nbtCompound2);
                nbtList.addElement(nbtCompound2);
            }
        }

        nbtCompound.put("Items", nbtList);
        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        return nbtCompound;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    public boolean hasFuel() {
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
            if (this.hasFuel() || this.inventory[1] != null && this.inventory[0] != null) {
                if (!this.hasFuel() && this.canCook()) {
                    this.fuelTime = getFuelTime(this.inventory[1]);
                    this.totalFuelTime = this.fuelTime;
                    if (this.hasFuel()) {
                        bl2 = true;
                        if (this.inventory[1] != null) {
                            this.inventory[1].size--;
                            if (this.inventory[1].size == 0) {
                                Item item = this.inventory[1].getItem().getRecipeRemainder();
                                this.inventory[1] = item != null ? new ItemStack(item) : null;
                            }
                        }
                    }
                }

                if (this.hasFuel() && this.canCook()) {
                    this.cookTime++;
                    if (this.cookTime == this.totalCookTime) {
                        this.cookTime = 0;
                        this.totalCookTime = this.getTotalCookTime(this.inventory[0]);
                        this.finishCooking();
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
                FurnaceBlock.updateLitState(this.hasFuel(), this.world, this.pos);
            }
        }

        if (bl2) {
            this.markDirty();
        }
    }

    public int getTotalCookTime(@Nullable ItemStack itemStack) {
        return 200;
    }

    private boolean canCook() {
        if (this.inventory[0] == null) {
            return false;
        } else {
            ItemStack itemStack = SmeltingManager.getInstance().getResult(this.inventory[0]);
            if (itemStack == null) {
                return false;
            } else if (this.inventory[2] == null) {
                return true;
            } else if (!this.inventory[2].matchesItem(itemStack)) {
                return false;
            } else {
                return this.inventory[2].size < this.getMaxStackSize() && this.inventory[2].size < this.inventory[2].getMaxSize()
                    ? true
                    : this.inventory[2].size < itemStack.getMaxSize();
            }
        }
    }

    public void finishCooking() {
        if (this.canCook()) {
            ItemStack itemStack = SmeltingManager.getInstance().getResult(this.inventory[0]);
            if (this.inventory[2] == null) {
                this.inventory[2] = itemStack.copy();
            } else if (this.inventory[2].getItem() == itemStack.getItem()) {
                this.inventory[2].size++;
            }

            if (this.inventory[0].getItem() == Item.byBlock(Blocks.SPONGE)
                && this.inventory[0].getMetadata() == 1
                && this.inventory[1] != null
                && this.inventory[1].getItem() == Items.BUCKET) {
                this.inventory[1] = new ItemStack(Items.WATER_BUCKET);
            }

            this.inventory[0].size--;
            if (this.inventory[0].size <= 0) {
                this.inventory[0] = null;
            }
        }
    }

    public static int getFuelTime(ItemStack itemStack) {
        if (itemStack == null) {
            return 0;
        }

        Item item = itemStack.getItem();
        if (item instanceof BlockItem && Block.byItem(item) != Blocks.AIR) {
            Block block = Block.byItem(item);
            if (block == Blocks.WOODEN_SLAB) {
                return 150;
            }

            if (block.defaultState().getMaterial() == Material.WOOD) {
                return 300;
            }

            if (block == Blocks.COAL_BLOCK) {
                return 16000;
            }
        }

        if (item instanceof ToolItem && "WOOD".equals(((ToolItem)item).getTierName())) {
            return 200;
        } else if (item instanceof SwordItem && "WOOD".equals(((SwordItem)item).getTierName())) {
            return 200;
        } else if (item instanceof HoeItem && "WOOD".equals(((HoeItem)item).getTierName())) {
            return 200;
        } else if (item == Items.STICK) {
            return 100;
        } else if (item == Items.COAL) {
            return 1600;
        } else if (item == Items.LAVA_BUCKET) {
            return 20000;
        } else if (item == Item.byBlock(Blocks.SAPLING)) {
            return 100;
        } else {
            return item == Items.BLAZE_ROD ? 2400 : 0;
        }
    }

    public static boolean isFuel(ItemStack itemStack) {
        return getFuelTime(itemStack) > 0;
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

        ItemStack itemStack2 = this.inventory[1];
        return isFuel(itemStack) || FurnaceFuelSlot.isBucket(itemStack) && (itemStack2 == null || itemStack2.getItem() != Items.BUCKET);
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
    public boolean canPushItem(int i, ItemStack itemStack, Direction direction) {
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
        for (int i = 0; i < this.inventory.length; i++) {
            this.inventory[i] = null;
        }
    }
}

