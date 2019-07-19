package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ConduitBlockEntity extends BlockEntity implements TickableBlockEntity {
    private static final Block[] VALID_BLOCKS;
    public int tickCount;
    private float activeRotation;
    private boolean isActive;
    private boolean isHunting;
    private final List<BlockPos> effectBlocks;
    @Nullable
    private LivingEntity destroyTarget;
    @Nullable
    private UUID destroyTargetUUID;
    private long nextAmbientSoundActivation;

    public ConduitBlockEntity() {
        this(BlockEntityType.CONDUIT);
    }

    public ConduitBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
        this.effectBlocks = Lists.newArrayList();
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        if (compoundTag.contains("target_uuid")) {
            this.destroyTargetUUID = NbtUtils.loadUUIDTag(compoundTag.getCompound("target_uuid"));
        } else {
            this.destroyTargetUUID = null;
        }

    }

    public CompoundTag save(CompoundTag compoundTag) {
        super.save(compoundTag);
        if (this.destroyTarget != null) {
            compoundTag.put("target_uuid", NbtUtils.createUUIDTag(this.destroyTarget.getUUID()));
        }

        return compoundTag;
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 5, this.getUpdateTag());
    }

    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    public void tick() {
        ++this.tickCount;
        long l = this.level.getGameTime();
        if (l % 40L == 0L) {
            this.setActive(this.updateShape());
            if (!this.level.isClientSide && this.isActive()) {
                this.applyEffects();
                this.updateDestroyTarget();
            }
        }

        if (l % 80L == 0L && this.isActive()) {
            this.playSound(SoundEvents.CONDUIT_AMBIENT);
        }

        if (l > this.nextAmbientSoundActivation && this.isActive()) {
            this.nextAmbientSoundActivation = l + 60L + (long)this.level.getRandom().nextInt(40);
            this.playSound(SoundEvents.CONDUIT_AMBIENT_SHORT);
        }

        if (this.level.isClientSide) {
            this.updateClientTarget();
            this.animationTick();
            if (this.isActive()) {
                ++this.activeRotation;
            }
        }

    }

    private boolean updateShape() {
        this.effectBlocks.clear();

        int l;
        int m;
        int n;
        for(l = -1; l <= 1; ++l) {
            for(m = -1; m <= 1; ++m) {
                for(n = -1; n <= 1; ++n) {
                    BlockPos blockPos = this.worldPosition.offset(l, m, n);
                    if (!this.level.isWaterAt(blockPos)) {
                        return false;
                    }
                }
            }
        }

        for(l = -2; l <= 2; ++l) {
            for(m = -2; m <= 2; ++m) {
                for(n = -2; n <= 2; ++n) {
                    int o = Math.abs(l);
                    int p = Math.abs(m);
                    int q = Math.abs(n);
                    if ((o > 1 || p > 1 || q > 1) && (l == 0 && (p == 2 || q == 2) || m == 0 && (o == 2 || q == 2) || n == 0 && (o == 2 || p == 2))) {
                        BlockPos blockPos2 = this.worldPosition.offset(l, m, n);
                        BlockState blockState = this.level.getBlockState(blockPos2);
                        Block[] var9 = VALID_BLOCKS;
                        int var10 = var9.length;

                        for(int var11 = 0; var11 < var10; ++var11) {
                            Block block = var9[var11];
                            if (blockState.getBlock() == block) {
                                this.effectBlocks.add(blockPos2);
                            }
                        }
                    }
                }
            }
        }

        this.setHunting(this.effectBlocks.size() >= 42);
        return this.effectBlocks.size() >= 16;
    }

    private void applyEffects() {
        int i = this.effectBlocks.size();
        int j = i / 7 * 16;
        int k = this.worldPosition.getX();
        int l = this.worldPosition.getY();
        int m = this.worldPosition.getZ();
        AABB aABB = (new AABB((double)k, (double)l, (double)m, (double)(k + 1), (double)(l + 1), (double)(m + 1))).inflate((double)j).expandTowards(0.0, (double)this.level.getMaxBuildHeight(), 0.0);
        List<Player> list = this.level.getEntitiesOfClass(Player.class, aABB);
        if (!list.isEmpty()) {
            Iterator var8 = list.iterator();

            while(var8.hasNext()) {
                Player player = (Player)var8.next();
                if (this.worldPosition.closerThan(new BlockPos(player), (double)j) && player.isInWaterOrRain()) {
                    player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true));
                }
            }

        }
    }

    private void updateDestroyTarget() {
        LivingEntity livingEntity = this.destroyTarget;
        int i = this.effectBlocks.size();
        if (i < 42) {
            this.destroyTarget = null;
        } else if (this.destroyTarget == null && this.destroyTargetUUID != null) {
            this.destroyTarget = this.findDestroyTarget();
            this.destroyTargetUUID = null;
        } else if (this.destroyTarget == null) {
            List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getDestroyRangeAABB(), (livingEntityx) -> {
                return livingEntityx instanceof Enemy && livingEntityx.isInWaterOrRain();
            });
            if (!list.isEmpty()) {
                this.destroyTarget = (LivingEntity)list.get(this.level.random.nextInt(list.size()));
            }
        } else if (!this.destroyTarget.isAlive() || !this.worldPosition.closerThan(new BlockPos(this.destroyTarget), 8.0)) {
            this.destroyTarget = null;
        }

        if (this.destroyTarget != null) {
            this.level.playSound((Player)null, this.destroyTarget.x, this.destroyTarget.y, this.destroyTarget.z, SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.BLOCKS, 1.0F, 1.0F);
            this.destroyTarget.hurt(DamageSource.MAGIC, 4.0F);
        }

        if (livingEntity != this.destroyTarget) {
            BlockState blockState = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, blockState, blockState, 2);
        }

    }

    private void updateClientTarget() {
        if (this.destroyTargetUUID == null) {
            this.destroyTarget = null;
        } else if (this.destroyTarget == null || !this.destroyTarget.getUUID().equals(this.destroyTargetUUID)) {
            this.destroyTarget = this.findDestroyTarget();
            if (this.destroyTarget == null) {
                this.destroyTargetUUID = null;
            }
        }

    }

    private AABB getDestroyRangeAABB() {
        int i = this.worldPosition.getX();
        int j = this.worldPosition.getY();
        int k = this.worldPosition.getZ();
        return (new AABB((double)i, (double)j, (double)k, (double)(i + 1), (double)(j + 1), (double)(k + 1))).inflate(8.0);
    }

    @Nullable
    private LivingEntity findDestroyTarget() {
        List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getDestroyRangeAABB(), (livingEntity) -> {
            return livingEntity.getUUID().equals(this.destroyTargetUUID);
        });
        return list.size() == 1 ? (LivingEntity)list.get(0) : null;
    }

    private void animationTick() {
        Random random = this.level.random;
        float f = Mth.sin((float)(this.tickCount + 35) * 0.1F) / 2.0F + 0.5F;
        f = (f * f + f) * 0.3F;
        Vec3 vec3 = new Vec3((double)((float)this.worldPosition.getX() + 0.5F), (double)((float)this.worldPosition.getY() + 1.5F + f), (double)((float)this.worldPosition.getZ() + 0.5F));
        Iterator var4 = this.effectBlocks.iterator();

        float k;
        float l;
        while(var4.hasNext()) {
            BlockPos blockPos = (BlockPos)var4.next();
            if (random.nextInt(50) == 0) {
                k = -0.5F + random.nextFloat();
                l = -2.0F + random.nextFloat();
                float i = -0.5F + random.nextFloat();
                BlockPos blockPos2 = blockPos.subtract(this.worldPosition);
                Vec3 vec32 = (new Vec3((double)k, (double)l, (double)i)).add((double)blockPos2.getX(), (double)blockPos2.getY(), (double)blockPos2.getZ());
                this.level.addParticle(ParticleTypes.NAUTILUS, vec3.x, vec3.y, vec3.z, vec32.x, vec32.y, vec32.z);
            }
        }

        if (this.destroyTarget != null) {
            Vec3 vec33 = new Vec3(this.destroyTarget.x, this.destroyTarget.y + (double)this.destroyTarget.getEyeHeight(), this.destroyTarget.z);
            float j = (-0.5F + random.nextFloat()) * (3.0F + this.destroyTarget.getBbWidth());
            k = -1.0F + random.nextFloat() * this.destroyTarget.getBbHeight();
            l = (-0.5F + random.nextFloat()) * (3.0F + this.destroyTarget.getBbWidth());
            Vec3 vec34 = new Vec3((double)j, (double)k, (double)l);
            this.level.addParticle(ParticleTypes.NAUTILUS, vec33.x, vec33.y, vec33.z, vec34.x, vec34.y, vec34.z);
        }

    }

    public boolean isActive() {
        return this.isActive;
    }

    @Environment(EnvType.CLIENT)
    public boolean isHunting() {
        return this.isHunting;
    }

    private void setActive(boolean bl) {
        if (bl != this.isActive) {
            this.playSound(bl ? SoundEvents.CONDUIT_ACTIVATE : SoundEvents.CONDUIT_DEACTIVATE);
        }

        this.isActive = bl;
    }

    private void setHunting(boolean bl) {
        this.isHunting = bl;
    }

    @Environment(EnvType.CLIENT)
    public float getActiveRotation(float f) {
        return (this.activeRotation + f) * -0.0375F;
    }

    public void playSound(SoundEvent soundEvent) {
        this.level.playSound((Player)null, (BlockPos)this.worldPosition, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    static {
        VALID_BLOCKS = new Block[]{Blocks.PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.SEA_LANTERN, Blocks.DARK_PRISMARINE};
    }
}

