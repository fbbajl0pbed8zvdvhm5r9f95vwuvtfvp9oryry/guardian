package net.minecraft.world.damagesource;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class IndirectEntityDamageSource extends EntityDamageSource {
    @Nullable
    private final Entity cause;

    public IndirectEntityDamageSource(String damageTypeId, Entity source, @Nullable Entity indirectEntity) {
        super(damageTypeId, source);
        this.cause = indirectEntity;
    }

    /**
     * Retrieves the immediate causer of the damage, e.g. the arrow entity, not its shooter
     */
    @Nullable
    @Override
    public Entity getDirectEntity() {
        return this.entity;
    }

    /**
     * Retrieves the true causer of the damage, e.g. the player who fired an arrow, the shulker who fired the bullet, etc.
     */
    @Nullable
    @Override
    public Entity getEntity() {
        return this.cause;
    }

    /**
     * Gets the death message that is displayed when the player dies
     */
    @Override
    public Component getLocalizedDeathMessage(LivingEntity livingEntity) {
        Component component = this.cause == null ? this.entity.getDisplayName() : this.cause.getDisplayName();
        ItemStack itemStack = this.cause instanceof LivingEntity livingEntity2 ? livingEntity2.getMainHandItem() : ItemStack.EMPTY;
        String string = "death.attack." + this.msgId;
        if (!itemStack.isEmpty() && itemStack.hasCustomHoverName()) {
            String string2 = string + ".item";
            return Component.translatable(string2, livingEntity.getDisplayName(), component, itemStack.getDisplayName());
        } else {
            return Component.translatable(string, livingEntity.getDisplayName(), component);
        }
    }
}

