package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.material.Material;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class FurnaceBlockEntity extends BlockEntity implements SidedInventory {
    private static final int[] INVENTORY_SLOTS_TOP = new int[]{0};
    private static final int[] INVENTORY_SLOTS_BOTTOM = new int[]{2, 1};
    private static final int[] INVENTORY_SLOTS_SIDES = new int[]{1};
    private ItemStack[] inventory = new ItemStack[3];
    public int fuelTime = 0;
    public int totalFuelTime = 0;
    public int cookTime = 0;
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
        this.inventory[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }
    }

    @Override
    public String getInventoryName() {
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
        NbtList var2 = var1.getList("Items");
        this.inventory = new ItemStack[this.getSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.get(var3);
            byte var5 = var4.getByte("Slot");
            if (var5 >= 0 && var5 < this.inventory.length) {
                this.inventory[var5] = ItemStack.fromNbt(var4);
            }
        }

        this.fuelTime = var1.getShort("BurnTime");
        this.cookTime = var1.getShort("CookTime");
        this.totalFuelTime = getFuelTime(this.inventory[1]);
        if (var1.contains("CustomName")) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putShort("BurnTime", (short)this.fuelTime);
        var1.putShort("CookTime", (short)this.cookTime);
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

    @Environment(EnvType.CLIENT)
    public int getCookProgress(int var1) {
        return this.cookTime * var1 / 200;
    }

    @Environment(EnvType.CLIENT)
    public int getLitProgress(int var1) {
        if (this.totalFuelTime == 0) {
            this.totalFuelTime = 200;
        }

        return this.fuelTime * var1 / this.totalFuelTime;
    }

    public boolean hasFuel() {
        return this.fuelTime > 0;
    }

    @Override
    public void tick() {
        boolean var1 = this.fuelTime > 0;
        boolean var2 = false;
        if (this.fuelTime > 0) {
            this.fuelTime--;
        }

        if (!this.world.isMultiplayer) {
            if (this.fuelTime == 0 && this.canCook()) {
                this.totalFuelTime = this.fuelTime = getFuelTime(this.inventory[1]);
                if (this.fuelTime > 0) {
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
                if (this.cookTime == 200) {
                    this.cookTime = 0;
                    this.finishCooking();
                    var2 = true;
                }
            } else {
                this.cookTime = 0;
            }

            if (var1 != this.fuelTime > 0) {
                var2 = true;
                FurnaceBlock.updateLitState(this.fuelTime > 0, this.world, this.x, this.y, this.z);
            }
        }

        if (var2) {
            this.markDirty();
        }
    }

    private boolean canCook() {
        if (this.inventory[0] == null) {
            return false;
        } else {
            ItemStack var1 = SmeltingManager.getInstance().getResult(this.inventory[0].getItem().id);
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
            ItemStack var1 = SmeltingManager.getInstance().getResult(this.inventory[0].getItem().id);
            if (this.inventory[2] == null) {
                this.inventory[2] = var1.copy();
            } else if (this.inventory[2].id == var1.id) {
                this.inventory[2].size++;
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

        int var1 = var0.getItem().id;
        Item var2 = var0.getItem();
        if (var1 < 256 && Block.BY_ID[var1] != null) {
            Block var3 = Block.BY_ID[var1];
            if (var3 == Block.WOODEN_SLAB) {
                return 150;
            }

            if (var3.material == Material.WOOD) {
                return 300;
            }

            if (var3 == Block.COAL_BLOCK) {
                return 14400;
            }
        }

        if (var2 instanceof ToolItem && ((ToolItem)var2).getTierName().equals("WOOD")) {
            return 200;
        } else if (var2 instanceof SwordItem && ((SwordItem)var2).getTierName().equals("WOOD")) {
            return 200;
        } else if (var2 instanceof HoeItem && ((HoeItem)var2).getTierName().equals("WOOD")) {
            return 200;
        } else if (var1 == Item.STICK.id) {
            return 100;
        } else if (var1 == Item.COAL.id) {
            return 1600;
        } else if (var1 == Item.LAVA_BUCKET.id) {
            return 20000;
        } else if (var1 == Block.SAPLING.id) {
            return 100;
        } else if (var1 == Item.BLAZE_ROD.id) {
            return 2400;
        } else {
            return var1 == Block.COAL_BLOCK.id ? 16000 : 0;
        }
    }

    public static boolean isFuel(ItemStack var0) {
        return getFuelTime(var0) > 0;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public void onOpen() {
    }

    @Override
    public void onClose() {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        if (var1 == 2) {
            return false;
        } else {
            return var1 == 1 ? isFuel(var2) : true;
        }
    }

    @Override
    public int[] getSlots(int var1) {
        if (var1 == 0) {
            return INVENTORY_SLOTS_BOTTOM;
        } else {
            return var1 == 1 ? INVENTORY_SLOTS_TOP : INVENTORY_SLOTS_SIDES;
        }
    }

    @Override
    public boolean canPushItem(int var1, ItemStack var2, int var3) {
        return this.isItemAllowed(var1, var2);
    }

    @Override
    public boolean canPullItem(int var1, ItemStack var2, int var3) {
        return var3 != 0 || var1 != 1 || var2.id == Item.BUCKET.id;
    }
}

