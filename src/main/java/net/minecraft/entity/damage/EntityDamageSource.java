package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;

public class EntityDamageSource extends DamageSource {
    protected Entity source;

    public EntityDamageSource(String var1, Entity var2) {
        super(var1);
        this.source = var2;
    }

    @Override
    public Entity getAttacker() {
        return this.source;
    }

    @Override
    public String getDeathMessage(PlayerEntity var1) {
        ItemStack var2 = this.source instanceof MobEntity ? ((MobEntity)this.source).getDisplayItemInHand() : null;
        return var2 != null && var2.hasCustomHoverName()
            ? I18n.translate("death.fancyItem", var1.name, this.source.getName(), var2.getHoverName())
            : I18n.translate("death." + this.name, var1.name, this.source.getName());
    }

    @Override
    public boolean isScaledWithDifficulty() {
        return this.source != null && this.source instanceof MobEntity && !(this.source instanceof PlayerEntity);
    }
}

