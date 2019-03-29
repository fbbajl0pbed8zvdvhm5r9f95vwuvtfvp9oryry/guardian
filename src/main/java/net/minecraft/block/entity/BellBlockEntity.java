package net.minecraft.block.entity;

import java.util.List;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_9625670;
import net.minecraft.unmapped.C_9856223;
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

        BlockPos blockPos = this.getPos();
        if (this.ringingTime >= 50) {
            this.ringing = false;
            this.ringingTime = 0;
        }

        if (this.ringingTime >= 5 && this.highlightDelay == 0) {
            this.m_6259070(this.world, blockPos);
        }

        if (this.shouldHighlightRaiders) {
            if (this.highlightDelay < 40) {
                this.highlightDelay++;
            } else {
                this.shouldHighlightRaiders = false;
                this.m_5063887(this.world, blockPos);
            }
        }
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
            this.nearbyEntities = this.world.m_8025410(LivingEntity.class, box);
        }

        if (!this.world.isClient) {
            for (LivingEntity livingEntity : this.nearbyEntities) {
                if (livingEntity.isAlive() && !livingEntity.removed && blockPos.m_6350174(livingEntity.m_1784731(), 32.0)) {
                    livingEntity.m_2916169().m_4814735(C_9625670.f_6517305, this.world.getTime());
                }
            }
        }
    }

    private void m_6259070(World world, BlockPos blockPos) {
        for (LivingEntity livingEntity : this.nearbyEntities) {
            if (livingEntity.isAlive()
                && !livingEntity.removed
                && blockPos.m_6350174(livingEntity.m_1784731(), 32.0)
                && livingEntity.getType().m_3474047(C_9856223.f_8069084)) {
                this.shouldHighlightRaiders = true;
            }
        }

        if (this.shouldHighlightRaiders) {
            world.playSound(null, blockPos, SoundEvents.f_2446715, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    private void m_5063887(World world, BlockPos blockPos) {
        int i = 16700985;
        int j = (int)this.nearbyEntities.stream().filter(livingEntityx -> blockPos.m_6350174(livingEntityx.m_1784731(), 32.0)).count();

        for (LivingEntity livingEntity : this.nearbyEntities) {
            if (livingEntity.isAlive()
                && !livingEntity.removed
                && blockPos.m_6350174(livingEntity.m_1784731(), 32.0)
                && livingEntity.getType().m_3474047(C_9856223.f_8069084)) {
                if (!world.isClient) {
                    livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 60));
                } else {
                    float f = 1.0F;
                    float g = MathHelper.sqrt(
                        (livingEntity.x - blockPos.getX()) * (livingEntity.x - blockPos.getX())
                            + (livingEntity.z - blockPos.getZ()) * (livingEntity.z - blockPos.getZ())
                    );
                    double d = blockPos.getX() + 0.5F + 1.0F / g * (livingEntity.x - blockPos.getX());
                    double e = blockPos.getZ() + 0.5F + 1.0F / g * (livingEntity.z - blockPos.getZ());
                    int k = MathHelper.clamp((j - 21) / -2, 3, 15);

                    for (int l = 0; l < k; l++) {
                        i += 5;
                        double h = (i >> 16 & 0xFF) / 255.0;
                        double m = (i >> 8 & 0xFF) / 255.0;
                        double n = (i & 0xFF) / 255.0;
                        world.addParticle(ParticleTypes.ENTITY_EFFECT, d, blockPos.getY() + 0.5F, e, h, m, n);
                    }
                }
            }
        }
    }
}

