package net.minecraft.entity.damage;

import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.text.Text;

public class DamageRecord {
    private final DamageSource source;
    private final int time;
    private final float damage;
    private final float health;
    private final String fallLocation;
    private final float fallDistance;

    public DamageRecord(DamageSource damageSource, int i, float f, float g, String string, float h) {
        this.source = damageSource;
        this.time = i;
        this.damage = g;
        this.health = f;
        this.fallLocation = string;
        this.fallDistance = h;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public float getDamage() {
        return this.damage;
    }

    public boolean isCombat() {
        return this.source.getAttacker() instanceof LivingEntity;
    }

    @Nullable
    public String getFallLocation() {
        return this.fallLocation;
    }

    @Nullable
    public Text getAttackerName() {
        return this.getSource().getAttacker() == null ? null : this.getSource().getAttacker().getDisplayName();
    }

    public float getFallDistance() {
        return this.source == DamageSource.OUT_OF_WORLD ? Float.MAX_VALUE : this.fallDistance;
    }
}

