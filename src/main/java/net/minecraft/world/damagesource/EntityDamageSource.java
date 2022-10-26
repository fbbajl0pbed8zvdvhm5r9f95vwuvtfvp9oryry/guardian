package net.minecraft.world.damagesource;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class EntityDamageSource extends DamageSource {
    protected final Entity entity;
    private boolean isThorns;

    public EntityDamageSource(String string, Entity entity) {
        super(string);
        this.entity = entity;
    }

    public EntityDamageSource setThorns() {
        this.isThorns = true;
        return this;
    }

    public boolean isThorns() {
        return this.isThorns;
    }

    public Entity getEntity() {
        return this.entity;
    }

    public Component getLocalizedDeathMessage(LivingEntity livingEntity) {
        Entity var4 = this.entity;
        ItemStack var10000;
        if (var4 instanceof LivingEntity livingEntity2) {
            var10000 = livingEntity2.getMainHandItem();
        } else {
            var10000 = ItemStack.EMPTY;
        }

        ItemStack itemStack = var10000;
        String string = "death.attack." + this.msgId;
        return !itemStack.isEmpty() && itemStack.hasCustomHoverName() ? Component.translatable(string + ".item", livingEntity.getDisplayName(), this.entity.getDisplayName(), itemStack.getDisplayName()) : Component.translatable(string, livingEntity.getDisplayName(), this.entity.getDisplayName());
    }

    public boolean scalesWithDifficulty() {
        return this.entity instanceof LivingEntity && !(this.entity instanceof Player);
    }

    @Nullable
    public Vec3 getSourcePosition() {
        return this.entity.position();
    }

    public String toString() {
        return "EntityDamageSource (" + this.entity + ")";
    }
}

