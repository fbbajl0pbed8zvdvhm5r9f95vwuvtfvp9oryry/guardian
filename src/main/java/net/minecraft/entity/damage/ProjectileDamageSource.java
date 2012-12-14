package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.locale.I18n;

public class ProjectileDamageSource extends EntityDamageSource {
    private Entity shooter;

    public ProjectileDamageSource(String var1, Entity var2, Entity var3) {
        super(var1, var2);
        this.shooter = var3;
    }

    @Override
    public Entity getSource() {
        return this.source;
    }

    @Override
    public Entity getAttacker() {
        return this.shooter;
    }

    @Override
    public String getDeathMessage(PlayerEntity var1) {
        return I18n.translate("death." + this.name, var1.name, this.shooter == null ? this.source.getName() : this.shooter.getName());
    }
}

