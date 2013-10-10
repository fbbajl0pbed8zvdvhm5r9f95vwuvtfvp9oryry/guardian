package net.minecraft.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.Box;

public class BeaconBlockEntity extends BlockEntity implements Inventory {
    public static final StatusEffect[][] EFFECTS = new StatusEffect[][]{
        {StatusEffect.SPEED, StatusEffect.HASTE}, {StatusEffect.RESISTANCE, StatusEffect.JUMP_BOOST}, {StatusEffect.STRENGTH}, {StatusEffect.REGENERATION}
    };
    @Environment(EnvType.CLIENT)
    private long lastBeamRenderTime;
    @Environment(EnvType.CLIENT)
    private float beamAngle;
    private boolean active;
    private int levels = -1;
    private int primaryEffect;
    private int secondaryEffect;
    private ItemStack inventory;
    private String customName;

    @Override
    public void tick() {
        if (this.world.getTime() % 80L == 0L) {
            this.updateLevels();
            this.spreadEffects();
        }
    }

    private void spreadEffects() {
        if (this.active && this.levels > 0 && !this.world.isMultiplayer && this.primaryEffect > 0) {
            double var1 = this.levels * 10 + 10;
            byte var3 = 0;
            if (this.levels >= 4 && this.primaryEffect == this.secondaryEffect) {
                var3 = 1;
            }

            Box var4 = Box.getPool().create(this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1).grown(var1, var1, var1);
            var4.maxY = this.world.getHeight();
            List var5 = this.world.getEntitiesOfType(PlayerEntity.class, var4);

            for (PlayerEntity var7 : var5) {
                var7.addStatusEffect(new StatusEffectInstance(this.primaryEffect, 180, var3, true));
            }

            if (this.levels >= 4 && this.primaryEffect != this.secondaryEffect && this.secondaryEffect > 0) {
                for (PlayerEntity var9 : var5) {
                    var9.addStatusEffect(new StatusEffectInstance(this.secondaryEffect, 180, 0, true));
                }
            }
        }
    }

    private void updateLevels() {
        int var1 = this.levels;
        if (!this.world.hasSkyAccess(this.x, this.y + 1, this.z)) {
            this.active = false;
            this.levels = 0;
        } else {
            this.active = true;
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
                this.active = false;
            }
        }

        if (!this.world.isMultiplayer && this.levels == 4 && var1 < this.levels) {
            for (PlayerEntity var9 : this.world
                .getEntitiesOfType(PlayerEntity.class, Box.getPool().create(this.x, this.y, this.z, this.x, this.y - 4, this.z).grown(10.0, 5.0, 10.0))) {
                var9.incrementStat(Achievements.ACTIVATE_MAX_BEACON);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getBeamAngle() {
        if (!this.active) {
            return 0.0F;
        }

        int var1 = (int)(this.world.getTime() - this.lastBeamRenderTime);
        this.lastBeamRenderTime = this.world.getTime();
        if (var1 > 1) {
            this.beamAngle -= var1 / 40.0F;
            if (this.beamAngle < 0.0F) {
                this.beamAngle = 0.0F;
            }
        }

        this.beamAngle += 0.025F;
        if (this.beamAngle > 1.0F) {
            this.beamAngle = 1.0F;
        }

        return this.beamAngle;
    }

    public int getPrimaryEffect() {
        return this.primaryEffect;
    }

    public int getSecondaryEffect() {
        return this.secondaryEffect;
    }

    public int getLevels() {
        return this.levels;
    }

    public void setPrimaryEffect(int var1) {
        this.primaryEffect = 0;

        for (int var2 = 0; var2 < this.levels && var2 < 3; var2++) {
            for (StatusEffect var6 : EFFECTS[var2]) {
                if (var6.id == var1) {
                    this.primaryEffect = var1;
                    return;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void setLevels(int var1) {
        this.levels = var1;
    }

    public void setSecondaryEffect(int var1) {
        this.secondaryEffect = 0;
        if (this.levels >= 4) {
            for (int var2 = 0; var2 < 4; var2++) {
                for (StatusEffect var6 : EFFECTS[var2]) {
                    if (var6.id == var1) {
                        this.secondaryEffect = var1;
                        return;
                    }
                }
            }
        }
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 3, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public double getSquaredViewDistance() {
        return 65536.0;
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.primaryEffect = var1.getInt("Primary");
        this.secondaryEffect = var1.getInt("Secondary");
        this.levels = var1.getInt("Levels");
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("Primary", this.primaryEffect);
        var1.putInt("Secondary", this.secondaryEffect);
        var1.putInt("Levels", this.levels);
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public ItemStack getItem(int var1) {
        return var1 == 0 ? this.inventory : null;
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (var1 != 0 || this.inventory == null) {
            return null;
        } else if (var2 >= this.inventory.size) {
            ItemStack var3 = this.inventory;
            this.inventory = null;
            return var3;
        } else {
            this.inventory.size -= var2;
            return new ItemStack(this.inventory.getItem(), var2, this.inventory.getMetadata());
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (var1 == 0 && this.inventory != null) {
            ItemStack var2 = this.inventory;
            this.inventory = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        if (var1 == 0) {
            this.inventory = var2;
        }
    }

    @Override
    public String getInventoryName() {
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
    public int getMaxStackSize() {
        return 1;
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
        return var2.getItem() == Items.EMERALD || var2.getItem() == Items.DIAMOND || var2.getItem() == Items.GOLD_INGOT || var2.getItem() == Items.IRON_INGOT;
    }
}

