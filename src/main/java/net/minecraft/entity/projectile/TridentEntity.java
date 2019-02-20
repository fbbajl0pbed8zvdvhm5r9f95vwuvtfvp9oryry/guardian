package net.minecraft.entity.projectile;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.World;

public class TridentEntity extends AbstractArrowEntity {
    private static final DataAttribute<Byte> LOYALTY = SyncedData.registerSerializer(TridentEntity.class, DataSerializers.BYTE);
    private ItemStack item = new ItemStack(Items.TRIDENT);
    private boolean dealtDamage;
    public int returnTimer;

    public TridentEntity(EntityType<? extends TridentEntity> entityType, World world) {
        super(entityType, world);
    }

    public TridentEntity(World world, LivingEntity livingEntity, ItemStack itemStack) {
        super(EntityType.TRIDENT, livingEntity, world);
        this.item = itemStack.copy();
        this.syncedData.set(LOYALTY, (byte)EnchantmentHelper.getLoyaltyLevel(itemStack));
    }

    @Environment(EnvType.CLIENT)
    public TridentEntity(World world, double d, double e, double f) {
        super(EntityType.TRIDENT, d, e, f, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(LOYALTY, (byte)0);
    }

    @Override
    public void tick() {
        if (this.inGroundTicks > 4) {
            this.dealtDamage = true;
        }

        Entity entity = this.getEntity();
        if ((this.dealtDamage || this.isNoClip()) && entity != null) {
            int i = this.syncedData.get(LOYALTY);
            if (i > 0 && !this.isOwnerAlive()) {
                if (!this.world.isClient && this.pickup == AbstractArrowEntity.Pickup.ALLOWED) {
                    this.dropItem(this.asItemStack(), 0.1F);
                }

                this.remove();
            } else if (i > 0) {
                this.setNoClip(true);
                Vec3d vec3d = new Vec3d(entity.x - this.x, entity.y + entity.getEyeHeight() - this.y, entity.z - this.z);
                this.y = this.y + vec3d.y * 0.015 * i;
                if (this.world.isClient) {
                    this.prevY = this.y;
                }

                vec3d = vec3d.normalize();
                double d = 0.05 * i;
                this.velocityX = this.velocityX + (vec3d.x * d - this.velocityX * 0.05);
                this.velocityY = this.velocityY + (vec3d.y * d - this.velocityY * 0.05);
                this.velocityZ = this.velocityZ + (vec3d.z * d - this.velocityZ * 0.05);
                if (this.returnTimer == 0) {
                    this.playSound(SoundEvents.ITEM_TRIDENT_RETURN, 10.0F, 1.0F);
                }

                this.returnTimer++;
            }
        }

        super.tick();
    }

    private boolean isOwnerAlive() {
        Entity entity = this.getEntity();
        return entity == null || !entity.isAlive() ? false : !(entity instanceof ServerPlayerEntity) || !((ServerPlayerEntity)entity).isSpectator();
    }

    @Override
    protected ItemStack asItemStack() {
        return this.item.copy();
    }

    @Nullable
    @Override
    protected EntityHitResult getEntityCollision(Vec3d vec3d, Vec3d vec3d2) {
        return this.dealtDamage ? null : super.getEntityCollision(vec3d, vec3d2);
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        Entity entity = entityHitResult.getEntity();
        float f = 8.0F;
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            f += EnchantmentHelper.modifyDamage(this.item, livingEntity.getMobType());
        }

        Entity entity2 = this.getEntity();
        DamageSource damageSource = DamageSource.trident(this, entity2 == null ? this : entity2);
        this.dealtDamage = true;
        SoundEvent soundEvent = SoundEvents.ITEM_TRIDENT_HIT;
        if (entity.takeDamage(damageSource, f) && entity instanceof LivingEntity) {
            LivingEntity livingEntity2 = (LivingEntity)entity;
            if (entity2 instanceof LivingEntity) {
                EnchantmentHelper.applyProtectionWildcard(livingEntity2, entity2);
                EnchantmentHelper.applyDamageWildcard((LivingEntity)entity2, livingEntity2);
            }

            this.onHit(livingEntity2);
        }

        this.velocityX *= -0.01F;
        this.velocityY *= -0.1F;
        this.velocityZ *= -0.01F;
        float g = 1.0F;
        if (this.world instanceof ServerWorld && this.world.isThundering() && EnchantmentHelper.getChannelingLevel(this.item)) {
            BlockPos blockPos = entity.getSourceBlockPos();
            if (this.world.hasSkyAccess(blockPos)) {
                LightningBoltEntity lightningBoltEntity = new LightningBoltEntity(
                    this.world, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, false
                );
                lightningBoltEntity.setChanneller(entity2 instanceof ServerPlayerEntity ? (ServerPlayerEntity)entity2 : null);
                ((ServerWorld)this.world).m_06673757(lightningBoltEntity);
                soundEvent = SoundEvents.ITEM_TRIDENT_THUNDER;
                g = 5.0F;
            }
        }

        this.playSound(soundEvent, g, 1.0F);
    }

    @Override
    protected SoundEvent getHitSound() {
        return SoundEvents.ITEM_TRIDENT_HIT_GROUND;
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        Entity entity = this.getEntity();
        if (entity == null || entity.getUuid() == playerEntity.getUuid()) {
            super.onPlayerCollision(playerEntity);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Trident", 10)) {
            this.item = ItemStack.fromNbt(nbtCompound.getCompound("Trident"));
        }

        this.dealtDamage = nbtCompound.getBoolean("DealtDamage");
        this.syncedData.set(LOYALTY, (byte)EnchantmentHelper.getLoyaltyLevel(this.item));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.put("Trident", this.item.writeNbt(new NbtCompound()));
        nbtCompound.putBoolean("DealtDamage", this.dealtDamage);
    }

    @Override
    protected void age() {
        int i = this.syncedData.get(LOYALTY);
        if (this.pickup != AbstractArrowEntity.Pickup.ALLOWED || i <= 0) {
            super.age();
        }
    }

    @Override
    protected float getDragInWater() {
        return 0.99F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d, double e, double f) {
        return true;
    }
}

