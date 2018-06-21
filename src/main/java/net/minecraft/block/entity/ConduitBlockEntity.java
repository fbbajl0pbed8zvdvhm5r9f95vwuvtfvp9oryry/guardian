package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ConduitBlockEntity extends BlockEntity implements Tickable {
    private static final Block[] VALID_EFFECT_BLOCKS = new Block[]{Blocks.PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.SEA_LANTERN, Blocks.DARK_PRISMARINE};
    public int age;
    private float rotation;
    private boolean active;
    private boolean open;
    private final List<BlockPos> effectBlocks = Lists.newArrayList();
    private LivingEntity target;
    private UUID targetUuid;
    private long nextSoundTime;

    public ConduitBlockEntity() {
        this(BlockEntityType.CONDUIT);
    }

    public ConduitBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("target_uuid")) {
            this.targetUuid = NbtUtils.readUuid(nbtCompound.getCompound("target_uuid"));
        } else {
            this.targetUuid = null;
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (this.target != null) {
            nbtCompound.put("target_uuid", NbtUtils.writeUuid(this.target.getUuid()));
        }

        return nbtCompound;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 5, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    @Override
    public void tick() {
        this.age++;
        long l = this.world.getTime();
        if (l % 40L == 0L) {
            this.setActive(this.updateShape());
            if (!this.world.isClient && this.isActive()) {
                this.applyEffects();
                this.updateTarget();
            }
        }

        if (l % 80L == 0L && this.isActive()) {
            this.playSound(SoundEvents.BLOCK_CONDUIT_AMBIENT);
        }

        if (l > this.nextSoundTime && this.isActive()) {
            this.nextSoundTime = l + 60L + this.world.getRandom().nextInt(40);
            this.playSound(SoundEvents.BLOCK_CONDUIT_AMBIENT_SHORT);
        }

        if (this.world.isClient) {
            this.updateClientTarget();
            this.animationTick();
            if (this.isActive()) {
                this.rotation++;
            }
        }
    }

    private boolean updateShape() {
        this.effectBlocks.clear();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -1; k <= 1; k++) {
                    if (i != 0 || j != 0 || k != 0) {
                        BlockPos blockPos = this.pos.add(i, j, k);
                        if (!this.world.isWater(blockPos)) {
                            return false;
                        }
                    }
                }
            }
        }

        for (int l = -2; l <= 2; l++) {
            for (int m = -2; m <= 2; m++) {
                for (int n = -2; n <= 2; n++) {
                    int o = Math.abs(l);
                    int p = Math.abs(m);
                    int q = Math.abs(n);
                    if ((o > 1 || p > 1 || q > 1) && (l == 0 && (p == 2 || q == 2) || m == 0 && (o == 2 || q == 2) || n == 0 && (o == 2 || p == 2))) {
                        BlockPos blockPos2 = this.pos.add(l, m, n);
                        BlockState blockState = this.world.getBlockState(blockPos2);

                        for (Block block : VALID_EFFECT_BLOCKS) {
                            if (blockState.getBlock() == block) {
                                this.effectBlocks.add(blockPos2);
                            }
                        }
                    }
                }
            }
        }

        this.setOpen(this.effectBlocks.size() >= 42);
        return this.effectBlocks.size() >= 16;
    }

    private void applyEffects() {
        int i = this.effectBlocks.size();
        int j = i / 7 * 16;
        int k = this.pos.getX();
        int l = this.pos.getY();
        int m = this.pos.getZ();
        Box box = new Box(k, l, m, k + 1, l + 1, m + 1).expand(j).expanded(0.0, this.world.getHeight(), 0.0);
        List<PlayerEntity> list = this.world.getEntitiesOfType(PlayerEntity.class, box);
        if (!list.isEmpty()) {
            for (PlayerEntity playerEntity : list) {
                if (this.pos.distanceTo(new BlockPos(playerEntity)) <= j && playerEntity.isTouchingWaterOrRain()) {
                    playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.CONDUIT_POWER, 260, 0, true, true));
                }
            }
        }
    }

    private void updateTarget() {
        LivingEntity livingEntity = this.target;
        int i = this.effectBlocks.size();
        if (i < 42) {
            this.target = null;
        } else if (this.target == null && this.targetUuid != null) {
            this.target = this.findTarget();
            this.targetUuid = null;
        } else if (this.target == null) {
            List<LivingEntity> list = this.world
                .getEntitiesOfType(
                    LivingEntity.class, this.getEffectArea(), livingEntityx -> livingEntityx instanceof Monster && livingEntityx.isTouchingWaterOrRain()
                );
            if (!list.isEmpty()) {
                this.target = list.get(this.world.random.nextInt(list.size()));
            }
        } else if (!this.target.isAlive() || this.pos.distanceTo(new BlockPos(this.target)) > 8.0) {
            this.target = null;
        }

        if (this.target != null) {
            this.world.playSound(null, this.target.x, this.target.y, this.target.z, SoundEvents.BLOCK_CONDUIT_ATTACK_TARGET, SoundCategory.BLOCKS, 1.0F, 1.0F);
            this.target.takeDamage(DamageSource.MAGIC, 4.0F);
        }

        if (livingEntity != this.target) {
            BlockState blockState = this.getBlockState();
            this.world.notifyBlockChanged(this.pos, blockState, blockState, 2);
        }
    }

    private void updateClientTarget() {
        if (this.targetUuid == null) {
            this.target = null;
        } else if (this.target == null || !this.target.getUuid().equals(this.targetUuid)) {
            this.target = this.findTarget();
            if (this.target == null) {
                this.targetUuid = null;
            }
        }
    }

    private Box getEffectArea() {
        int i = this.pos.getX();
        int j = this.pos.getY();
        int k = this.pos.getZ();
        return new Box(i, j, k, i + 1, j + 1, k + 1).expand(8.0);
    }

    @Nullable
    private LivingEntity findTarget() {
        List<LivingEntity> list = this.world
            .getEntitiesOfType(LivingEntity.class, this.getEffectArea(), livingEntity -> livingEntity.getUuid().equals(this.targetUuid));
        return list.size() == 1 ? list.get(0) : null;
    }

    private void animationTick() {
        Random random = this.world.random;
        float f = MathHelper.sin((this.age + 35) * 0.1F) / 2.0F + 0.5F;
        f = (f * f + f) * 0.3F;
        Vec3d vec3d = new Vec3d(this.pos.getX() + 0.5F, this.pos.getY() + 1.5F + f, this.pos.getZ() + 0.5F);

        for (BlockPos blockPos : this.effectBlocks) {
            if (random.nextInt(50) == 0) {
                float g = -0.5F + random.nextFloat();
                float h = -2.0F + random.nextFloat();
                float i = -0.5F + random.nextFloat();
                BlockPos blockPos2 = blockPos.subtract(this.pos);
                Vec3d vec3d2 = new Vec3d(g, h, i).add(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
                this.world.addParticle(ParticleTypes.NAUTILUS, vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z);
            }
        }

        if (this.target != null) {
            Vec3d vec3d3 = new Vec3d(this.target.x, this.target.y + this.target.getEyeHeight(), this.target.z);
            float j = (-0.5F + random.nextFloat()) * (3.0F + this.target.width);
            float k = -1.0F + random.nextFloat() * this.target.height;
            float l = (-0.5F + random.nextFloat()) * (3.0F + this.target.width);
            Vec3d vec3d4 = new Vec3d(j, k, l);
            this.world.addParticle(ParticleTypes.NAUTILUS, vec3d3.x, vec3d3.y, vec3d3.z, vec3d4.x, vec3d4.y, vec3d4.z);
        }
    }

    public boolean isActive() {
        return this.active;
    }

    @Environment(EnvType.CLIENT)
    public boolean isOpen() {
        return this.open;
    }

    private void setActive(boolean bl) {
        if (bl != this.active) {
            this.playSound(bl ? SoundEvents.BLOCK_CONDUIT_ACTIVATE : SoundEvents.BLOCK_CONDUIT_DEACTIVATE);
        }

        this.active = bl;
    }

    private void setOpen(boolean bl) {
        this.open = bl;
    }

    @Environment(EnvType.CLIENT)
    public float getRotation(float f) {
        return (this.rotation + f) * -0.0375F;
    }

    public void playSound(SoundEvent soundEvent) {
        this.world.playSound(null, this.pos, soundEvent, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }
}

