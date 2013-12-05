package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.recipe.SmeltingRecipeRegistry;

public class FurnaceBlockEntity extends BlockEntity implements SidedInventory {
    private static final int[] inputs = new int[]{0};
    private static final int[] outputs = new int[]{2, 1};
    private static final int[] fuelInputs = new int[]{1};
    private ItemStack[] stacks = new ItemStack[3];
    public int fuelTime;
    public int totalFuelTime;
    public int field_547;
    private String customName;

    @Override
    public int getInvSize() {
        return this.stacks.length;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.stacks[var1];
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.stacks[var1] != null) {
            if (this.stacks[var1].count <= var2) {
                ItemStack var4 = this.stacks[var1];
                this.stacks[var1] = null;
                return var4;
            }

            ItemStack var3 = this.stacks[var1].split(var2);
            if (this.stacks[var1].count == 0) {
                this.stacks[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.stacks[var1] != null) {
            ItemStack var2 = this.stacks[var1];
            this.stacks[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.stacks[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }
    }

    @Override
    public String getInvName() {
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
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.stacks = new ItemStack[this.getInvSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            byte var5 = var4.getByte("Slot");
            if (var5 >= 0 && var5 < this.stacks.length) {
                this.stacks[var5] = ItemStack.fromNbt(var4);
            }
        }

        this.fuelTime = var1.getShort("BurnTime");
        this.field_547 = var1.getShort("CookTime");
        this.totalFuelTime = getBurnTime(this.stacks[1]);
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putShort("BurnTime", (short)this.fuelTime);
        var1.putShort("CookTime", (short)this.field_547);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.stacks.length; var3++) {
            if (this.stacks[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.stacks[var3].toNbt(var4);
                var2.add(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Environment(EnvType.CLIENT)
    public int method_521(int var1) {
        return this.field_547 * var1 / 200;
    }

    @Environment(EnvType.CLIENT)
    public int method_522(int var1) {
        if (this.totalFuelTime == 0) {
            this.totalFuelTime = 200;
        }

        return this.fuelTime * var1 / this.totalFuelTime;
    }

    public boolean isFueled() {
        return this.fuelTime > 0;
    }

    @Override
    public void method_545() {
        boolean var1 = this.fuelTime > 0;
        boolean var2 = false;
        if (this.fuelTime > 0) {
            this.fuelTime--;
        }

        if (!this.world.isClient) {
            if (this.fuelTime != 0 || this.stacks[1] != null && this.stacks[0] != null) {
                if (this.fuelTime == 0 && this.canAcceptRecipeOutput()) {
                    this.totalFuelTime = this.fuelTime = getBurnTime(this.stacks[1]);
                    if (this.fuelTime > 0) {
                        var2 = true;
                        if (this.stacks[1] != null) {
                            this.stacks[1].count--;
                            if (this.stacks[1].count == 0) {
                                Item var3 = this.stacks[1].getItem().getRecipeRemainder();
                                this.stacks[1] = var3 != null ? new ItemStack(var3) : null;
                            }
                        }
                    }
                }

                if (this.isFueled() && this.canAcceptRecipeOutput()) {
                    this.field_547++;
                    if (this.field_547 == 200) {
                        this.field_547 = 0;
                        this.craftRecipe();
                        var2 = true;
                    }
                } else {
                    this.field_547 = 0;
                }
            }

            if (var1 != this.fuelTime > 0) {
                var2 = true;
                FurnaceBlock.method_321(this.fuelTime > 0, this.world, this.x, this.y, this.z);
            }
        }

        if (var2) {
            this.markDirty();
        }
    }

    private boolean canAcceptRecipeOutput() {
        if (this.stacks[0] == null) {
            return false;
        } else {
            ItemStack var1 = SmeltingRecipeRegistry.getInstance().getResult(this.stacks[0]);
            if (var1 == null) {
                return false;
            } else if (this.stacks[2] == null) {
                return true;
            } else if (!this.stacks[2].equalsIgnoreNbt(var1)) {
                return false;
            } else {
                return this.stacks[2].count < this.getInvMaxStackAmount() && this.stacks[2].count < this.stacks[2].getMaxCount()
                    ? true
                    : this.stacks[2].count < var1.getMaxCount();
            }
        }
    }

    public void craftRecipe() {
        if (this.canAcceptRecipeOutput()) {
            ItemStack var1 = SmeltingRecipeRegistry.getInstance().getResult(this.stacks[0]);
            if (this.stacks[2] == null) {
                this.stacks[2] = var1.copy();
            } else if (this.stacks[2].getItem() == var1.getItem()) {
                this.stacks[2].count++;
            }

            this.stacks[0].count--;
            if (this.stacks[0].count <= 0) {
                this.stacks[0] = null;
            }
        }
    }

    public static int getBurnTime(ItemStack var0) {
        if (var0 == null) {
            return 0;
        }

        Item var1 = var0.getItem();
        if (var1 instanceof BlockItem && Block.getBlockFromItem(var1) != Blocks.AIR) {
            Block var2 = Block.getBlockFromItem(var1);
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

        if (var1 instanceof ToolItem && ((ToolItem)var1).getMaterialAsString().equals("WOOD")) {
            return 200;
        } else if (var1 instanceof SwordItem && ((SwordItem)var1).getToolMaterial().equals("WOOD")) {
            return 200;
        } else if (var1 instanceof HoeItem && ((HoeItem)var1).getAsString().equals("WOOD")) {
            return 200;
        } else if (var1 == Items.STICK) {
            return 100;
        } else if (var1 == Items.COAL) {
            return 1600;
        } else if (var1 == Items.LAVA_BUCKET) {
            return 20000;
        } else if (var1 == Item.fromBlock(Blocks.SAPLING)) {
            return 100;
        } else {
            return var1 == Items.BLAZE_ROD ? 2400 : 0;
        }
    }

    public static boolean isFuel(ItemStack var0) {
        return getBurnTime(var0) > 0;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        if (var1 == 2) {
            return false;
        } else {
            return var1 == 1 ? isFuel(var2) : true;
        }
    }

    @Override
    public int[] method_5355(int var1) {
        if (var1 == 0) {
            return outputs;
        } else {
            return var1 == 1 ? inputs : fuelInputs;
        }
    }

    @Override
    public boolean method_5353(int var1, ItemStack var2, int var3) {
        return this.isValidInvStack(var1, var2);
    }

    @Override
    public boolean method_5354(int var1, ItemStack var2, int var3) {
        return var3 != 0 || var1 != 1 || var2.getItem() == Items.BUCKET;
    }
}

