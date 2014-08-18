package net.minecraft.block.entity;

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

    @Override
    public ItemStack getItem(int var1) {
        return this.inventory[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (this.inventory[var1].size <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                return var4;
            }

            ItemStack var3 = this.inventory[var1].split(var2);
            if (this.inventory[var1].size == 0) {
                this.inventory[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.inventory[var1] != null) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        boolean var3 = var2 != null && var2.matchesItem(this.inventory[var1]) && ItemStack.matchesNbt(var2, this.inventory[var1]);
        this.inventory[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }

        if (var1 == 0 && !var3) {
            this.totalCookTime = this.getTotalCookTime(var2);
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
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.inventory = new ItemStack[this.getSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            byte var5 = var4.getByte("Slot");
            if (var5 >= 0 && var5 < this.inventory.length) {
                this.inventory[var5] = ItemStack.fromNbt(var4);
            }
        }

        this.fuelTime = var1.getShort("BurnTime");
        this.cookTime = var1.getShort("CookTime");
        this.totalCookTime = var1.getShort("CookTimeTotal");
        this.totalFuelTime = getFuelTime(this.inventory[1]);
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putShort("BurnTime", (short)this.fuelTime);
        var1.putShort("CookTime", (short)this.cookTime);
        var1.putShort("CookTimeTotal", (short)this.totalCookTime);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventory.length; var3++) {
            if (this.inventory[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.inventory[var3].writeNbt(var4);
                var2.addElement(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    public boolean hasFuel() {
        return this.fuelTime > 0;
    }

    @Environment(EnvType.CLIENT)
    public static boolean isLit(Inventory var0) {
        return var0.getData(0) > 0;
    }

    @Override
    public void tick() {
        boolean var1 = this.hasFuel();
        boolean var2 = false;
        if (this.hasFuel()) {
            this.fuelTime--;
        }

        if (!this.world.isClient) {
            if (this.hasFuel() || this.inventory[1] != null && this.inventory[0] != null) {
                if (!this.hasFuel() && this.canCook()) {
                    this.totalFuelTime = this.fuelTime = getFuelTime(this.inventory[1]);
                    if (this.hasFuel()) {
                        var2 = true;
                        if (this.inventory[1] != null) {
                            this.inventory[1].size--;
                            if (this.inventory[1].size == 0) {
                                Item var3 = this.inventory[1].getItem().getRecipeRemainder();
                                this.inventory[1] = var3 != null ? new ItemStack(var3) : null;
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
                        var2 = true;
                    }
                } else {
                    this.cookTime = 0;
                }
            } else if (!this.hasFuel() && this.cookTime > 0) {
                this.cookTime = MathHelper.clamp(this.cookTime - 2, 0, this.totalCookTime);
            }

            if (var1 != this.hasFuel()) {
                var2 = true;
                FurnaceBlock.updateLitState(this.hasFuel(), this.world, this.pos);
            }
        }

        if (var2) {
            this.markDirty();
        }
    }

    public int getTotalCookTime(ItemStack var1) {
        return 200;
    }

    private boolean canCook() {
        if (this.inventory[0] == null) {
            return false;
        } else {
            ItemStack var1 = SmeltingManager.getInstance().getResult(this.inventory[0]);
            if (var1 == null) {
                return false;
            } else if (this.inventory[2] == null) {
                return true;
            } else if (!this.inventory[2].matchesItem(var1)) {
                return false;
            } else {
                return this.inventory[2].size < this.getMaxStackSize() && this.inventory[2].size < this.inventory[2].getMaxSize()
                    ? true
                    : this.inventory[2].size < var1.getMaxSize();
            }
        }
    }

    public void finishCooking() {
        if (this.canCook()) {
            ItemStack var1 = SmeltingManager.getInstance().getResult(this.inventory[0]);
            if (this.inventory[2] == null) {
                this.inventory[2] = var1.copy();
            } else if (this.inventory[2].getItem() == var1.getItem()) {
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

    public static int getFuelTime(ItemStack var0) {
        if (var0 == null) {
            return 0;
        }

        Item var1 = var0.getItem();
        if (var1 instanceof BlockItem && Block.byItem(var1) != Blocks.AIR) {
            Block var2 = Block.byItem(var1);
            if (var2 == Blocks.WOODEN_SLAB) {
                return 150;
            }

            if (var2.getMaterial() == Material.WOOD) {
                return 300;
            }

            if (var2 == Blocks.COAL_BLOCK) {
                return 16000;
            }
        }

        if (var1 instanceof ToolItem && ((ToolItem)var1).getTierName().equals("WOOD")) {
            return 200;
        } else if (var1 instanceof SwordItem && ((SwordItem)var1).getTierName().equals("WOOD")) {
            return 200;
        } else if (var1 instanceof HoeItem && ((HoeItem)var1).getTierName().equals("WOOD")) {
            return 200;
        } else if (var1 == Items.STICK) {
            return 100;
        } else if (var1 == Items.COAL) {
            return 1600;
        } else if (var1 == Items.LAVA_BUCKET) {
            return 20000;
        } else if (var1 == Item.byBlock(Blocks.SAPLING)) {
            return 100;
        } else {
            return var1 == Items.BLAZE_ROD ? 2400 : 0;
        }
    }

    public static boolean isFuel(ItemStack var0) {
        return getFuelTime(var0) > 0;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        if (var1 == 2) {
            return false;
        } else {
            return var1 != 1 ? true : isFuel(var2) || FurnaceFuelSlot.isBucket(var2);
        }
    }

    @Override
    public int[] getSlots(Direction var1) {
        if (var1 == Direction.DOWN) {
            return INVENTORY_SLOTS_BOTTOM;
        } else {
            return var1 == Direction.UP ? INVENTORY_SLOTS_TOP : INVENTORY_SLOTS_SIDES;
        }
    }

    @Override
    public boolean canPushItem(int var1, ItemStack var2, Direction var3) {
        return this.isItemAllowed(var1, var2);
    }

    @Override
    public boolean canPullItem(int var1, ItemStack var2, Direction var3) {
        if (var3 == Direction.DOWN && var1 == 1) {
            Item var4 = var2.getItem();
            if (var4 != Items.WATER_BUCKET && var4 != Items.BUCKET) {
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
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new FurnaceMenu(var1, this);
    }

    @Override
    public int getData(int var1) {
        switch (var1) {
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
    public void setData(int var1, int var2) {
        switch (var1) {
            case 0:
                this.fuelTime = var2;
                break;
            case 1:
                this.totalFuelTime = var2;
                break;
            case 2:
                this.cookTime = var2;
                break;
            case 3:
                this.totalCookTime = var2;
        }
    }

    @Override
    public int getDataSize() {
        return 4;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.inventory.length; var1++) {
            this.inventory[var1] = null;
        }
    }
}

