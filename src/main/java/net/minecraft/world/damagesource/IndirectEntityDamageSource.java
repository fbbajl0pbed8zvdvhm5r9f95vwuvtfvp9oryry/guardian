package net.minecraft.world.damagesource;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class IndirectEntityDamageSource extends EntityDamageSource {
    @Nullable
    private final Entity owner;

    public IndirectEntityDamageSource(String damageTypeId, Entity source, @Nullable Entity indirectEntity) {
        super(damageTypeId, source);
        this.owner = indirectEntity;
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
        return this.owner;
    }

    /**
     * Gets the death message that is displayed when the player dies
     */
    @Override
    public Component getLocalizedDeathMessage(LivingEntity livingEntity) {
        Component component = this.owner == null ? this.entity.getDisplayName() : this.owner.getDisplayName();
        ItemStack itemStack = this.owner instanceof LivingEntity ? ((LivingEntity)this.owner).getMainHandItem() : ItemStack.EMPTY;
        String string = "death.attack." + this.msgId;
        String string2 = string + ".item";
        return !itemStack.isEmpty() && itemStack.hasCustomHoverName()
            ? new TranslatableComponent(string2, livingEntity.getDisplayName(), component, itemStack.getDisplayName())
            : new TranslatableComponent(string, livingEntity.getDisplayName(), component);
    }
}

