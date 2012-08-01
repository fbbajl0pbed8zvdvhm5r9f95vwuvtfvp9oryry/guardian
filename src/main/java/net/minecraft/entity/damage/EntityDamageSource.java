package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.CommonI18n;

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
    public String method_2420(PlayerEntity var1) {
        return CommonI18n.translate("death." + this.name, var1.username, this.source.getTranslationKey());
    }

    @Override
    public boolean isScaledWithDifficulty() {
        return this.source != null && this.source instanceof MobEntity && !(this.source instanceof PlayerEntity);
    }
}

