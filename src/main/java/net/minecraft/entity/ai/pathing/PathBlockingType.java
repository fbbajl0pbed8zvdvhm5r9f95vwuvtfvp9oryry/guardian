package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;

public enum PathBlockingType {
    BLOCKED(-1.0F),
    OPEN(1.0F),
    WALKABLE(1.0F),
    TRAPDOOR(1.0F),
    FENCE(-1.0F),
    LAVA(-1.0F),
    WATER(8.0F),
    DANGER_FIRE(8.0F),
    DAMAGE_FIRE(16.0F),
    DANGER_OTHER(8.0F),
    DAMAGE_OTHER(16.0F);

    private float penalty;

    PathBlockingType(float f) {
        this.penalty = f;
    }

    public float getPenalty() {
        return this.penalty;
    }

    public float m_39387981(Entity entity) {
        Float float_ = ((PathFinderMobEntity)entity).m_36678812(this);
        return float_ == null ? this.penalty : float_;
    }

    public void m_24987633(Entity entity, float f) {
        ((PathFinderMobEntity)entity).m_76502419(this, f);
    }
}

