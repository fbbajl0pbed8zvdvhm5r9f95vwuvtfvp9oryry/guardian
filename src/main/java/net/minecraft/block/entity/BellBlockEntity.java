package net.minecraft.block.entity;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_41742216;
import net.minecraft.unmapped.C_72847347;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BellBlockEntity extends BlockEntity implements Tickable {
    private long lastSearchTime;
    public int ringingTime;
    public boolean ringing;
    public Direction ringingDirection;
    private List<LivingEntity> nearbyEntities;
    private boolean shouldHighlightRaiders;
    private int highlightDelay;

    public BellBlockEntity() {
        super(BlockEntityType.BELL);
    }

    @Override
    public boolean doEvent(int i, int j) {
        if (i == 1) {
            this.getEntitiesNearby();
            this.highlightDelay = 0;
            this.ringingDirection = Direction.byId(j);
            this.ringingTime = 0;
            this.ringing = true;
            return true;
        } else {
            return super.doEvent(i, j);
        }
    }

    @Override
    public void tick() {
        if (this.ringing) {
            this.ringingTime++;
        }

        if (this.ringingTime >= 50) {
            this.ringing = false;
            this.ringingTime = 0;
        }

        if (this.ringingTime >= 5 && this.highlightDelay == 0 && this.hasRaidersNearby()) {
            this.shouldHighlightRaiders = true;
            this.playResonateSound();
        }

        if (this.shouldHighlightRaiders) {
            if (this.highlightDelay < 40) {
                this.highlightDelay++;
            } else {
                this.highlightRaiders(this.world);
                this.m_85842960(this.world);
                this.shouldHighlightRaiders = false;
            }
        }
    }

    private void playResonateSound() {
        this.world.playSound(null, this.getPos(), SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    public void onRing(Direction direction) {
        BlockPos blockPos = this.getPos();
        this.ringingDirection = direction;
        if (this.ringing) {
            this.ringingTime = 0;
        } else {
            this.ringing = true;
        }

        this.world.addBlockEvent(blockPos, this.getBlockState().getBlock(), 1, direction.getId());
    }

    private void getEntitiesNearby() {
        BlockPos blockPos = this.getPos();
        if (this.world.getTime() > this.lastSearchTime + 60L || this.nearbyEntities == null) {
            this.lastSearchTime = this.world.getTime();
            Box box = new Box(blockPos).expand(48.0);
            this.nearbyEntities = this.world.m_64906942(LivingEntity.class, box);
        }

        if (!this.world.isClient) {
            for (LivingEntity livingEntity : this.nearbyEntities) {
                if (livingEntity.isAlive() && !livingEntity.removed && blockPos.m_69706092(livingEntity.m_91583273(), 32.0)) {
                    livingEntity.m_14073201().m_67864849(C_72847347.HEARD_BELL_TIME, this.world.getTime());
                }
            }
        }
    }

    private boolean hasRaidersNearby() {
        BlockPos blockPos = this.getPos();

        for (LivingEntity livingEntity : this.nearbyEntities) {
            if (livingEntity.isAlive()
                && !livingEntity.removed
                && blockPos.m_69706092(livingEntity.m_91583273(), 32.0)
                && livingEntity.getType().m_55676420(C_41742216.f_00535522)) {
                return true;
            }
        }

        return false;
    }

    private void highlightRaiders(World world) {
        if (!world.isClient) {
            this.nearbyEntities.stream().filter(this::isEntityRaider).forEach(this::makeEntityGlow);
        }
    }

    private void m_85842960(World world) {
        if (world.isClient) {
            BlockPos blockPos = this.getPos();
            AtomicInteger atomicInteger = new AtomicInteger(16700985);
            int i = (int)this.nearbyEntities.stream().filter(livingEntity -> blockPos.m_69706092(livingEntity.m_91583273(), 48.0)).count();
            this.nearbyEntities
                .stream()
                .filter(this::isEntityRaider)
                .forEach(
                    livingEntity -> {
                        float f = 1.0F;
                        float g = MathHelper.sqrt(
                            (livingEntity.x - blockPos.getX()) * (livingEntity.x - blockPos.getX())
                                + (livingEntity.z - blockPos.getZ()) * (livingEntity.z - blockPos.getZ())
                        );
                        double d = blockPos.getX() + 0.5F + 1.0F / g * (livingEntity.x - blockPos.getX());
                        double e = blockPos.getZ() + 0.5F + 1.0F / g * (livingEntity.z - blockPos.getZ());
                        int j = MathHelper.clamp((i - 21) / -2, 3, 15);

                        for (int k = 0; k < j; k++) {
                            atomicInteger.addAndGet(5);
                            double h = (atomicInteger.get() >> 16 & 0xFF) / 255.0;
                            double l = (atomicInteger.get() >> 8 & 0xFF) / 255.0;
                            double m = (atomicInteger.get() & 0xFF) / 255.0;
                            world.addParticle(ParticleTypes.ENTITY_EFFECT, d, blockPos.getY() + 0.5F, e, h, l, m);
                        }
                    }
                );
        }
    }

    private boolean isEntityRaider(LivingEntity livingEntity) {
        return livingEntity.isAlive()
            && !livingEntity.removed
            && this.getPos().m_69706092(livingEntity.m_91583273(), 48.0)
            && livingEntity.getType().m_55676420(C_41742216.f_00535522);
    }

    private void makeEntityGlow(LivingEntity livingEntity) {
        livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 60));
    }
}

