package net.minecraft.entity.decoration;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.map.SavedMapData;

public class ItemFrameEntity extends DecorationEntity {
    private float setDropChance = 1.0F;

    public ItemFrameEntity(World var1) {
        super(var1);
    }

    public ItemFrameEntity(World var1, BlockPos var2, Direction var3) {
        super(var1, var2);
        this.setDirection(var3);
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().add(8, 5);
        this.getSyncedData().register(9, (byte)0);
    }

    @Override
    public float getPickRadius() {
        return 0.0F;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (!var1.isExplosive() && this.getDisplayItem() != null) {
            if (!this.world.isClient) {
                this.dropItemOrItemFrame(var1.getAttacker(), false);
                this.setDisplayItem(null);
            }

            return true;
        } else {
            return super.takeDamage(var1, var2);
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
        var3 *= 64.0 * this.viewDistanceScaling;
        return var1 < var3 * var3;
    }

    @Override
    public void onAttack(Entity var1) {
        this.dropItemOrItemFrame(var1, true);
    }

    public void dropItemOrItemFrame(Entity var1, boolean var2) {
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            ItemStack var3 = this.getDisplayItem();
            if (var1 instanceof PlayerEntity) {
                PlayerEntity var4 = (PlayerEntity)var1;
                if (var4.abilities.creativeMode) {
                    this.removeItem(var3);
                    return;
                }
            }

            if (var2) {
                this.dropItem(new ItemStack(Items.ITEM_FRAME), 0.0F);
            }

            if (var3 != null && this.random.nextFloat() < this.setDropChance) {
                var3 = var3.copy();
                this.removeItem(var3);
                this.dropItem(var3, 0.0F);
            }
        }
    }

    private void removeItem(ItemStack var1) {
        if (var1 != null) {
            if (var1.getItem() == Items.FILLED_MAP) {
                SavedMapData var2 = ((FilledMapItem)var1.getItem()).getSavedMapData(var1, this.world);
                var2.decorations.remove("frame-" + this.getNetworkId());
            }

            var1.setItemFrame(null);
        }
    }

    public ItemStack getDisplayItem() {
        return this.getSyncedData().getItem(8);
    }

    public void setDisplayItem(ItemStack var1) {
        this.setDisplayItem(var1, true);
    }

    private void setDisplayItem(ItemStack var1, boolean var2) {
        if (var1 != null) {
            var1 = var1.copy();
            var1.size = 1;
            var1.setItemFrame(this);
        }

        this.getSyncedData().update(8, var1);
        this.getSyncedData().markDirty(8);
        if (var2 && this.pos != null) {
            this.world.updateNeighborComparators(this.pos, Blocks.AIR);
        }
    }

    public int rotation() {
        return this.getSyncedData().getByte(9);
    }

    public void setItemRotation(int var1) {
        this.setItemRotation(var1, true);
    }

    private void setItemRotation(int var1, boolean var2) {
        this.getSyncedData().update(9, (byte)(var1 % 8));
        if (var2 && this.pos != null) {
            this.world.updateNeighborComparators(this.pos, Blocks.AIR);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        if (this.getDisplayItem() != null) {
            var1.put("Item", this.getDisplayItem().writeNbt(new NbtCompound()));
            var1.putByte("ItemRotation", (byte)this.rotation());
            var1.putFloat("ItemDropChance", this.setDropChance);
        }

        super.writeCustomNbt(var1);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        NbtCompound var2 = var1.getCompound("Item");
        if (var2 != null && !var2.isEmpty()) {
            this.setDisplayItem(ItemStack.fromNbt(var2), false);
            this.setItemRotation(var1.getByte("ItemRotation"), false);
            if (var1.contains("ItemDropChance", 99)) {
                this.setDropChance = var1.getFloat("ItemDropChance");
            }

            if (var1.contains("Direction")) {
                this.setItemRotation(this.rotation() * 2, false);
            }
        }

        super.readCustomNbt(var1);
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        if (this.getDisplayItem() == null) {
            ItemStack var2 = var1.getDisplayItemInHand();
            if (var2 != null && !this.world.isClient) {
                this.setDisplayItem(var2);
                if (!var1.abilities.creativeMode && --var2.size <= 0) {
                    var1.inventory.setItem(var1.inventory.selectedSlot, null);
                }
            }
        } else if (!this.world.isClient) {
            this.setItemRotation(this.rotation() + 1);
        }

        return true;
    }

    public int getAnalogSignal() {
        return this.getDisplayItem() == null ? 0 : this.rotation() % 8 + 1;
    }
}

