package net.minecraft.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.Box;

public class BeaconBlockEntity extends BlockEntity implements Inventory {
    public static final StatusEffect[][] EFFECTS = new StatusEffect[][]{
        {StatusEffect.SPEED, StatusEffect.HASTE}, {StatusEffect.RESISTANCE, StatusEffect.JUMP_BOOST}, {StatusEffect.STRENGTH}, {StatusEffect.REGENERATION}
    };
    @Environment(EnvType.CLIENT)
    private long lastBeamRenderTime;
    @Environment(EnvType.CLIENT)
    private float beamSpeed;
    private boolean hasValidBase;
    private int levels = -1;
    private int primary;
    private int secondary;
    private ItemStack priceStack;
    private String customName;

    @Override
    public void method_545() {
        if (this.world.getLastUpdateTime() % 80L == 0L) {
            this.updateBeam();
            this.addPlayerEffects();
        }
    }

    private void addPlayerEffects() {
        if (this.hasValidBase && this.levels > 0 && !this.world.isClient && this.primary > 0) {
            double var1 = this.levels * 10 + 10;
            byte var3 = 0;
            if (this.levels >= 4 && this.primary == this.secondary) {
                var3 = 1;
            }

            Box var4 = Box.method_22400().method_22403(this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1).expand(var1, var1, var1);
            var4.maxY = this.world.getMaxBuildHeight();
            List var5 = this.world.getEntitiesInBox(PlayerEntity.class, var4);

            for (PlayerEntity var7 : var5) {
                var7.addStatusEffect(new StatusEffectInstance(this.primary, 180, var3, true));
            }

            if (this.levels >= 4 && this.primary != this.secondary && this.secondary > 0) {
                for (PlayerEntity var9 : var5) {
                    var9.addStatusEffect(new StatusEffectInstance(this.secondary, 180, 0, true));
                }
            }
        }
    }

    private void updateBeam() {
        int var1 = this.levels;
        if (!this.world.isAboveHighestBlock(this.x, this.y + 1, this.z)) {
            this.hasValidBase = false;
            this.levels = 0;
        } else {
            this.hasValidBase = true;
            this.levels = 0;

            for (int var2 = 1; var2 <= 4; this.levels = var2++) {
                int var3 = this.y - var2;
                if (var3 < 0) {
                    break;
                }

                boolean var4 = true;

                for (int var5 = this.x - var2; var5 <= this.x + var2 && var4; var5++) {
                    for (int var6 = this.z - var2; var6 <= this.z + var2; var6++) {
                        Block var7 = this.world.getBlock(var5, var3, var6);
                        if (var7 != Blocks.EMERALD_BLOCK && var7 != Blocks.GOLD_BLOCK && var7 != Blocks.DIAMOND_BLOCK && var7 != Blocks.IRON_BLOCK) {
                            var4 = false;
                            break;
                        }
                    }
                }

                if (!var4) {
                    break;
                }
            }

            if (this.levels == 0) {
                this.hasValidBase = false;
            }
        }

        if (!this.world.isClient && this.levels == 4 && var1 < this.levels) {
            for (PlayerEntity var9 : this.world
                .getEntitiesInBox(
                    PlayerEntity.class, Box.method_22400().method_22403(this.x, this.y, this.z, this.x, this.y - 4, this.z).expand(10.0, 5.0, 10.0)
                )) {
                var9.incrementStat(AchievementsAndCriterions.FULL_BEACON);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getBeamSpeed() {
        if (!this.hasValidBase) {
            return 0.0F;
        }

        int var1 = (int)(this.world.getLastUpdateTime() - this.lastBeamRenderTime);
        this.lastBeamRenderTime = this.world.getLastUpdateTime();
        if (var1 > 1) {
            this.beamSpeed -= var1 / 40.0F;
            if (this.beamSpeed < 0.0F) {
                this.beamSpeed = 0.0F;
            }
        }

        this.beamSpeed += 0.025F;
        if (this.beamSpeed > 1.0F) {
            this.beamSpeed = 1.0F;
        }

        return this.beamSpeed;
    }

    public int getPrimary() {
        return this.primary;
    }

    public int getSecondary() {
        return this.secondary;
    }

    public int getLevels() {
        return this.levels;
    }

    public void setPrimary(int var1) {
        this.primary = 0;

        for (int var2 = 0; var2 < this.levels && var2 < 3; var2++) {
            for (StatusEffect var6 : EFFECTS[var2]) {
                if (var6.id == var1) {
                    this.primary = var1;
                    return;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void setLevels(int var1) {
        this.levels = var1;
    }

    public void setSecondary(int var1) {
        this.secondary = 0;
        if (this.levels >= 4) {
            for (int var2 = 0; var2 < 4; var2++) {
                for (StatusEffect var6 : EFFECTS[var2]) {
                    if (var6.id == var1) {
                        this.secondary = var1;
                        return;
                    }
                }
            }
        }
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 3, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public double getSquaredRenderDistance() {
        return 65536.0;
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.primary = var1.getInt("Primary");
        this.secondary = var1.getInt("Secondary");
        this.levels = var1.getInt("Levels");
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putInt("Primary", this.primary);
        var1.putInt("Secondary", this.secondary);
        var1.putInt("Levels", this.levels);
    }

    @Override
    public int getInvSize() {
        return 1;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 == 0 ? this.priceStack : null;
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (var1 != 0 || this.priceStack == null) {
            return null;
        } else if (var2 >= this.priceStack.count) {
            ItemStack var3 = this.priceStack;
            this.priceStack = null;
            return var3;
        } else {
            this.priceStack.count -= var2;
            return new ItemStack(this.priceStack.getItem(), var2, this.priceStack.getData());
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (var1 == 0 && this.priceStack != null) {
            ItemStack var2 = this.priceStack;
            this.priceStack = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        if (var1 == 0) {
            this.priceStack = var2;
        }
    }

    @Override
    public String getInvName() {
        return this.hasCustomName() ? this.customName : "container.beacon";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public int getInvMaxStackAmount() {
        return 1;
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
        return var2.getItem() == Items.EMERALD || var2.getItem() == Items.DIAMOND || var2.getItem() == Items.GOLD_INGOT || var2.getItem() == Items.IRON_INGOT;
    }
}

