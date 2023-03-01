package net.minecraft.world.damagesource;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class DamageSource {
    private final Holder<DamageType> type;
    @Nullable
    private final Entity causingEntity;
    @Nullable
    private final Entity directEntity;
    @Nullable
    private final Vec3 damageSourcePosition;

    public String toString() {
        return "DamageSource (" + this.type().msgId() + ")";
    }

    public float getFoodExhaustion() {
        return this.type().exhaustion();
    }

    public boolean isIndirect() {
        return this.causingEntity != this.directEntity;
    }

    private DamageSource(Holder<DamageType> holder, @Nullable Entity entity, @Nullable Entity entity2, @Nullable Vec3 vec3) {
        this.type = holder;
        this.causingEntity = entity2;
        this.directEntity = entity;
        this.damageSourcePosition = vec3;
    }

    public DamageSource(Holder<DamageType> holder, @Nullable Entity entity, @Nullable Entity entity2) {
        this(holder, entity, entity2, (Vec3)null);
    }

    public DamageSource(Holder<DamageType> holder, Vec3 vec3) {
        this(holder, (Entity)null, (Entity)null, vec3);
    }

    public DamageSource(Holder<DamageType> holder, @Nullable Entity entity) {
        this(holder, entity, entity);
    }

    public DamageSource(Holder<DamageType> holder) {
        this(holder, (Entity)null, (Entity)null, (Vec3)null);
    }

    @Nullable
    public Entity getDirectEntity() {
        return this.directEntity;
    }

    @Nullable
    public Entity getEntity() {
        return this.causingEntity;
    }

    public Component getLocalizedDeathMessage(LivingEntity livingEntity) {
        String string = "death.attack." + this.type().msgId();
        if (this.causingEntity == null && this.directEntity == null) {
            LivingEntity livingEntity3 = livingEntity.getKillCredit();
            String string2 = string + ".player";
            return livingEntity3 != null ? Component.translatable(string2, livingEntity.getDisplayName(), livingEntity3.getDisplayName()) : Component.translatable(string, livingEntity.getDisplayName());
        } else {
            Component component = this.causingEntity == null ? this.directEntity.getDisplayName() : this.causingEntity.getDisplayName();
            Entity var6 = this.causingEntity;
            ItemStack var10000;
            if (var6 instanceof LivingEntity) {
                LivingEntity livingEntity2 = (LivingEntity)var6;
                var10000 = livingEntity2.getMainHandItem();
            } else {
                var10000 = ItemStack.EMPTY;
            }

            ItemStack itemStack = var10000;
            return !itemStack.isEmpty() && itemStack.hasCustomHoverName() ? Component.translatable(string + ".item", livingEntity.getDisplayName(), component, itemStack.getDisplayName()) : Component.translatable(string, livingEntity.getDisplayName(), component);
        }
    }

    public String getMsgId() {
        return this.type().msgId();
    }

    public boolean scalesWithDifficulty() {
        boolean var10000;
        switch (this.type().scaling()) {
            case NEVER:
                var10000 = false;
                break;
            case WHEN_CAUSED_BY_LIVING_NON_PLAYER:
                var10000 = this.causingEntity instanceof LivingEntity && !(this.causingEntity instanceof Player);
                break;
            case ALWAYS:
                var10000 = true;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public boolean isCreativePlayer() {
        Entity var2 = this.getEntity();
        boolean var10000;
        if (var2 instanceof Player player) {
            if (player.getAbilities().instabuild) {
                var10000 = true;
                return var10000;
            }
        }

        var10000 = false;
        return var10000;
    }

    @Nullable
    public Vec3 getSourcePosition() {
        if (this.damageSourcePosition != null) {
            return this.damageSourcePosition;
        } else {
            return this.causingEntity != null ? this.causingEntity.position() : null;
        }
    }

    @Nullable
    public Vec3 sourcePositionRaw() {
        return this.damageSourcePosition;
    }

    public boolean is(TagKey<DamageType> tagKey) {
        return this.type.is(tagKey);
    }

    public boolean is(ResourceKey<DamageType> resourceKey) {
        return this.type.is(resourceKey);
    }

    public DamageType type() {
        return (DamageType)this.type.value();
    }

    public Holder<DamageType> typeHolder() {
        return this.type;
    }
}

