package net.minecraft.entity.damage;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class DamageTracker {
    private final List<DamageRecord> records = Lists.newArrayList();
    private final LivingEntity entity;
    private int lastDamageTime;
    private int ageOfLastDamage;
    private int lastStatusChangeAge;
    private boolean inCombatWithMob;
    private boolean takingDamage;
    private String nextFallLocation;

    public DamageTracker(LivingEntity livingEntity) {
        this.entity = livingEntity;
    }

    public void prepareForNextDamage() {
        this.clearFallLocation();
        if (this.entity.isClimbing()) {
            Block block = this.entity.world.getBlockState(new BlockPos(this.entity.x, this.entity.getShape().minY, this.entity.z)).getBlock();
            if (block == Blocks.LADDER) {
                this.nextFallLocation = "ladder";
            } else if (block == Blocks.VINE) {
                this.nextFallLocation = "vines";
            }
        } else if (this.entity.isInWater()) {
            this.nextFallLocation = "water";
        }
    }

    public void recordDamage(DamageSource damageSource, float f, float g) {
        this.resetStatus();
        this.prepareForNextDamage();
        DamageRecord damageRecord = new DamageRecord(damageSource, this.entity.ticks, f, g, this.nextFallLocation, this.entity.fallDistance);
        this.records.add(damageRecord);
        this.lastDamageTime = this.entity.ticks;
        this.takingDamage = true;
        if (damageRecord.isCombat() && !this.inCombatWithMob && this.entity.isAlive()) {
            this.inCombatWithMob = true;
            this.ageOfLastDamage = this.entity.ticks;
            this.lastStatusChangeAge = this.ageOfLastDamage;
            this.entity.enterCombat();
        }
    }

    public Text getDeathMessage() {
        if (this.records.isEmpty()) {
            return new TranslatableText("death.attack.generic", this.entity.getDisplayName());
        }

        DamageRecord damageRecord = this.getDamageBeforeLargestFall();
        DamageRecord damageRecord2 = this.records.get(this.records.size() - 1);
        Text text = damageRecord2.getAttackerName();
        Entity entity = damageRecord2.getSource().getAttacker();
        Text text3;
        if (damageRecord != null && damageRecord2.getSource() == DamageSource.FALL) {
            Text text2 = damageRecord.getAttackerName();
            if (damageRecord.getSource() == DamageSource.FALL || damageRecord.getSource() == DamageSource.OUT_OF_WORLD) {
                text3 = new TranslatableText("death.fell.accident." + this.getFallLocation(damageRecord), this.entity.getDisplayName());
            } else if (text2 != null && (text == null || !text2.equals(text))) {
                Entity entity2 = damageRecord.getSource().getAttacker();
                ItemStack itemStack = entity2 instanceof LivingEntity ? ((LivingEntity)entity2).getItemInMainHand() : ItemStack.EMPTY;
                if (!itemStack.isEmpty() && itemStack.hasCustomHoverName()) {
                    text3 = new TranslatableText("death.fell.assist.item", this.entity.getDisplayName(), text2, itemStack.getDisplayName());
                } else {
                    text3 = new TranslatableText("death.fell.assist", this.entity.getDisplayName(), text2);
                }
            } else if (text != null) {
                ItemStack itemStack2 = entity instanceof LivingEntity ? ((LivingEntity)entity).getItemInMainHand() : ItemStack.EMPTY;
                if (!itemStack2.isEmpty() && itemStack2.hasCustomHoverName()) {
                    text3 = new TranslatableText("death.fell.finish.item", this.entity.getDisplayName(), text, itemStack2.getDisplayName());
                } else {
                    text3 = new TranslatableText("death.fell.finish", this.entity.getDisplayName(), text);
                }
            } else {
                text3 = new TranslatableText("death.fell.killer", this.entity.getDisplayName());
            }
        } else {
            text3 = damageRecord2.getSource().getDeathMessage(this.entity);
        }

        return text3;
    }

    @Nullable
    public LivingEntity getInitialAttacker() {
        LivingEntity livingEntity = null;
        PlayerEntity playerEntity = null;
        float f = 0.0F;
        float g = 0.0F;

        for (DamageRecord damageRecord : this.records) {
            if (damageRecord.getSource().getAttacker() instanceof PlayerEntity && (playerEntity == null || damageRecord.getDamage() > g)) {
                g = damageRecord.getDamage();
                playerEntity = (PlayerEntity)damageRecord.getSource().getAttacker();
            }

            if (damageRecord.getSource().getAttacker() instanceof LivingEntity && (livingEntity == null || damageRecord.getDamage() > f)) {
                f = damageRecord.getDamage();
                livingEntity = (LivingEntity)damageRecord.getSource().getAttacker();
            }
        }

        return playerEntity != null && g >= f / 3.0F ? playerEntity : livingEntity;
    }

    @Nullable
    private DamageRecord getDamageBeforeLargestFall() {
        DamageRecord damageRecord = null;
        DamageRecord damageRecord2 = null;
        float f = 0.0F;
        float g = 0.0F;

        for (int i = 0; i < this.records.size(); i++) {
            DamageRecord damageRecord3 = this.records.get(i);
            DamageRecord damageRecord4 = i > 0 ? this.records.get(i - 1) : null;
            if ((damageRecord3.getSource() == DamageSource.FALL || damageRecord3.getSource() == DamageSource.OUT_OF_WORLD)
                && damageRecord3.getFallDistance() > 0.0F
                && (damageRecord == null || damageRecord3.getFallDistance() > g)) {
                if (i > 0) {
                    damageRecord = damageRecord4;
                } else {
                    damageRecord = damageRecord3;
                }

                g = damageRecord3.getFallDistance();
            }

            if (damageRecord3.getFallLocation() != null && (damageRecord2 == null || damageRecord3.getDamage() > f)) {
                damageRecord2 = damageRecord3;
                f = damageRecord3.getDamage();
            }
        }

        if (g > 5.0F && damageRecord != null) {
            return damageRecord;
        } else {
            return f > 5.0F && damageRecord2 != null ? damageRecord2 : null;
        }
    }

    private String getFallLocation(DamageRecord damageRecord) {
        return damageRecord.getFallLocation() == null ? "generic" : damageRecord.getFallLocation();
    }

    public int getDuration() {
        return this.inCombatWithMob ? this.entity.ticks - this.ageOfLastDamage : this.lastStatusChangeAge - this.ageOfLastDamage;
    }

    private void clearFallLocation() {
        this.nextFallLocation = null;
    }

    public void resetStatus() {
        int i = this.inCombatWithMob ? 300 : 100;
        if (this.takingDamage && (!this.entity.isAlive() || this.entity.ticks - this.lastDamageTime > i)) {
            boolean bl = this.inCombatWithMob;
            this.takingDamage = false;
            this.inCombatWithMob = false;
            this.lastStatusChangeAge = this.entity.ticks;
            if (bl) {
                this.entity.endCombat();
            }

            this.records.clear();
        }
    }

    public LivingEntity getPlayer() {
        return this.entity;
    }
}

