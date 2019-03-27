package net.minecraft.entity.living.mob.monster.illager;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class IllagerSpellcaster extends IllagerEntity {
    private static final DataAttribute<Byte> SPELL = SyncedData.registerSerializer(IllagerSpellcaster.class, DataSerializers.BYTE);
    protected int spellTicks;
    private IllagerSpellcaster.Spell currentSpell = IllagerSpellcaster.Spell.NONE;

    protected IllagerSpellcaster(EntityType<? extends IllagerSpellcaster> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SPELL, (byte)0);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.spellTicks = nbtCompound.getInt("SpellTicks");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("SpellTicks", this.spellTicks);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public IllagerEntity.ArmPosition getArmPosition() {
        if (this.isCastingSpell()) {
            return IllagerEntity.ArmPosition.SPELLCASTING;
        } else {
            return this.m_2060426() ? IllagerEntity.ArmPosition.f_2216569 : IllagerEntity.ArmPosition.CROSSED;
        }
    }

    public boolean isCastingSpell() {
        return this.world.isClient ? this.syncedData.get(SPELL) > 0 : this.spellTicks > 0;
    }

    public void setCurrentSpell(IllagerSpellcaster.Spell spell) {
        this.currentSpell = spell;
        this.syncedData.set(SPELL, (byte)spell.id);
    }

    protected IllagerSpellcaster.Spell getCurrentSpell() {
        return !this.world.isClient ? this.currentSpell : IllagerSpellcaster.Spell.byId(this.syncedData.get(SPELL));
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
        if (this.spellTicks > 0) {
            this.spellTicks--;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient && this.isCastingSpell()) {
            IllagerSpellcaster.Spell spell = this.getCurrentSpell();
            double d = spell.particleVelocity[0];
            double e = spell.particleVelocity[1];
            double f = spell.particleVelocity[2];
            float g = this.bodyYaw * (float) (Math.PI / 180.0) + MathHelper.cos(this.ticks * 0.6662F) * 0.25F;
            float h = MathHelper.cos(g);
            float i = MathHelper.sin(g);
            this.world.addParticle(ParticleTypes.ENTITY_EFFECT, this.x + h * 0.6, this.y + 1.8, this.z + i * 0.6, d, e, f);
            this.world.addParticle(ParticleTypes.ENTITY_EFFECT, this.x - h * 0.6, this.y + 1.8, this.z - i * 0.6, d, e, f);
        }
    }

    protected int getSpellTicks() {
        return this.spellTicks;
    }

    protected abstract SoundEvent getCastSpellSound();

    public class LookAtTargetGoal extends Goal {
        public LookAtTargetGoal() {
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
        }

        @Override
        public boolean canStart() {
            return IllagerSpellcaster.this.getSpellTicks() > 0;
        }

        @Override
        public void start() {
            super.start();
            IllagerSpellcaster.this.entityNavigation.stop();
        }

        @Override
        public void stop() {
            super.stop();
            IllagerSpellcaster.this.setCurrentSpell(IllagerSpellcaster.Spell.NONE);
        }

        @Override
        public void tick() {
            if (IllagerSpellcaster.this.getAttackTarget() != null) {
                IllagerSpellcaster.this.getLookControl()
                    .setLookatValues(
                        IllagerSpellcaster.this.getAttackTarget(), IllagerSpellcaster.this.getMaxHeadRotation(), IllagerSpellcaster.this.getLookPitchSpeed()
                    );
            }
        }
    }

    public enum Spell {
        NONE(0, 0.0, 0.0, 0.0),
        SUMMON_VEX(1, 0.7, 0.7, 0.8),
        FANGS(2, 0.4, 0.3, 0.35),
        WOLOLO(3, 0.7, 0.5, 0.2),
        DISAPPEAR(4, 0.3, 0.3, 0.8),
        BLINDNESS(5, 0.1, 0.1, 0.2);

        private final int id;
        private final double[] particleVelocity;

        Spell(int i, double d, double e, double f) {
            this.id = i;
            this.particleVelocity = new double[]{d, e, f};
        }

        public static IllagerSpellcaster.Spell byId(int i) {
            for (IllagerSpellcaster.Spell spell : values()) {
                if (i == spell.id) {
                    return spell;
                }
            }

            return NONE;
        }
    }

    public abstract class SpellGoal extends Goal {
        protected int spellTimer;
        protected int startTime;

        protected SpellGoal() {
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = IllagerSpellcaster.this.getAttackTarget();
            if (livingEntity == null || !livingEntity.isAlive()) {
                return false;
            } else {
                return IllagerSpellcaster.this.isCastingSpell() ? false : IllagerSpellcaster.this.ticks >= this.startTime;
            }
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity livingEntity = IllagerSpellcaster.this.getAttackTarget();
            return livingEntity != null && livingEntity.isAlive() && this.spellTimer > 0;
        }

        @Override
        public void start() {
            this.spellTimer = this.getInitialCooldown();
            IllagerSpellcaster.this.spellTicks = this.getSpellTicks();
            this.startTime = IllagerSpellcaster.this.ticks + this.startTimeDelay();
            SoundEvent soundEvent = this.getSoundPrepare();
            if (soundEvent != null) {
                IllagerSpellcaster.this.playSound(soundEvent, 1.0F, 1.0F);
            }

            IllagerSpellcaster.this.setCurrentSpell(this.getSpell());
        }

        @Override
        public void tick() {
            this.spellTimer--;
            if (this.spellTimer == 0) {
                this.useSpell();
                IllagerSpellcaster.this.playSound(IllagerSpellcaster.this.getCastSpellSound(), 1.0F, 1.0F);
            }
        }

        protected abstract void useSpell();

        protected int getInitialCooldown() {
            return 20;
        }

        protected abstract int getSpellTicks();

        protected abstract int startTimeDelay();

        @Nullable
        protected abstract SoundEvent getSoundPrepare();

        protected abstract IllagerSpellcaster.Spell getSpell();
    }
}

