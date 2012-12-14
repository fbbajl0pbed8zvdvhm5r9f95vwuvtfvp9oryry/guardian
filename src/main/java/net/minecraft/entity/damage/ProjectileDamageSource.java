package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.CommonI18n;

public class ProjectileDamageSource extends EntityDamageSource {
    private Entity attacker;

    public ProjectileDamageSource(String var1, Entity var2, Entity var3) {
        super(var1, var2);
        this.attacker = var3;
    }

    @Override
    public Entity getSource() {
        return this.source;
    }

    @Override
    public Entity getAttacker() {
        return this.attacker;
    }

    @Override
    public String method_2420(PlayerEntity var1) {
        return CommonI18n.translate(
            "death." + this.name, var1.username, this.attacker == null ? this.source.getTranslationKey() : this.attacker.getTranslationKey()
        );
    }
}

