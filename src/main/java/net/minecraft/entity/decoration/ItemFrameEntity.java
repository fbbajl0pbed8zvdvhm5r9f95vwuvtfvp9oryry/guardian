package net.minecraft.entity.decoration;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ItemFrameEntity extends AbstractDecorationEntity {
    private float setDropChance = 1.0F;

    public ItemFrameEntity(World var1) {
        super(var1);
    }

    public ItemFrameEntity(World var1, BlockPos var2, Direction var3) {
        super(var1, var2);
        this.setDirection(var3);
    }

    @Override
    protected void initDataTracker() {
        this.getDataTracker().addEntry(8, 5);
        this.getDataTracker().track(9, (byte)0);
    }

    @Override
    public float getTargetingMargin() {
        return 0.0F;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (!var1.isExplosive() && this.getHeldItemStack() != null) {
            if (!this.world.isClient) {
                this.dropHeldStack(var1.getAttacker(), false);
                this.setHeldItemStack(null);
            }

            return true;
        } else {
            return super.damage(var1, var2);
        }
    }

    @Override
    public int getWidth() {
        return 12;
    }

    @Override
    public int getHeight() {
        return 12;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = 16.0;
        var3 *= 64.0 * this.renderDistanceMultiplier;
        return var1 < var3 * var3;
    }

    @Override
    public void onBreak(Entity var1) {
        this.dropHeldStack(var1, true);
    }

    public void dropHeldStack(Entity var1, boolean var2) {
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            ItemStack var3 = this.getHeldItemStack();
            if (var1 instanceof PlayerEntity) {
                PlayerEntity var4 = (PlayerEntity)var1;
                if (var4.abilities.creativeMode) {
                    this.removeFromFrame(var3);
                    return;
                }
            }

            if (var2) {
                this.dropItem(new ItemStack(Items.ITEM_FRAME), 0.0F);
            }

            if (var3 != null && this.random.nextFloat() < this.setDropChance) {
                var3 = var3.copy();
                this.removeFromFrame(var3);
                this.dropItem(var3, 0.0F);
            }
        }
    }

    private void removeFromFrame(ItemStack var1) {
        if (var1 != null) {
            if (var1.getItem() == Items.FILLED_MAP) {
                MapState var2 = ((FilledMapItem)var1.getItem()).getMapState(var1, this.world);
                var2.icons.remove("frame-" + this.getEntityId());
            }

            var1.setInItemFrame(null);
        }
    }

    public ItemStack getHeldItemStack() {
        return this.getDataTracker().getStack(8);
    }

    public void setHeldItemStack(ItemStack var1) {
        this.setHeldItemStack(var1, true);
    }

    private void setHeldItemStack(ItemStack var1, boolean var2) {
        if (var1 != null) {
            var1 = var1.copy();
            var1.count = 1;
            var1.setInItemFrame(this);
        }

        this.getDataTracker().setProperty(8, var1);
        this.getDataTracker().markDirty(8);
        if (var2 && this.pos != null) {
            this.world.updateHorizontalAdjacent(this.pos, Blocks.AIR);
        }
    }

    public int rotation() {
        return this.getDataTracker().getByte(9);
    }

    public void setRotation(int var1) {
        this.setRotation(var1, true);
    }

    private void setRotation(int var1, boolean var2) {
        this.getDataTracker().setProperty(9, (byte)(var1 % 8));
        if (var2 && this.pos != null) {
            this.world.updateHorizontalAdjacent(this.pos, Blocks.AIR);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        if (this.getHeldItemStack() != null) {
            var1.put("Item", this.getHeldItemStack().toNbt(new NbtCompound()));
            var1.putByte("ItemRotation", (byte)this.rotation());
            var1.putFloat("ItemDropChance", this.setDropChance);
        }

        super.writeCustomDataToNbt(var1);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        NbtCompound var2 = var1.getCompound("Item");
        if (var2 != null && !var2.isEmpty()) {
            this.setHeldItemStack(ItemStack.fromNbt(var2), false);
            this.setRotation(var1.getByte("ItemRotation"), false);
            if (var1.contains("ItemDropChance", 99)) {
                this.setDropChance = var1.getFloat("ItemDropChance");
            }

            if (var1.contains("Direction")) {
                this.setRotation(this.rotation() * 2, false);
            }
        }

        super.readCustomDataFromNbt(var1);
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        if (this.getHeldItemStack() == null) {
            ItemStack var2 = var1.getStackInHand();
            if (var2 != null && !this.world.isClient) {
                this.setHeldItemStack(var2);
                if (!var1.abilities.creativeMode && --var2.count <= 0) {
                    var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                }
            }
        } else if (!this.world.isClient) {
            this.setRotation(this.rotation() + 1);
        }

        return true;
    }

    public int getComparatorPower() {
        return this.getHeldItemStack() == null ? 0 : this.rotation() % 8 + 1;
    }
}

