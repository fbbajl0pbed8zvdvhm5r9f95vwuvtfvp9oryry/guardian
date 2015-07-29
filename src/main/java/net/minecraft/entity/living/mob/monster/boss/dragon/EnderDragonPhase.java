package net.minecraft.entity.living.mob.monster.boss.dragon;

public enum EnderDragonPhase {
    HOLDING_PATTERN,
    STRAFE_PLAYER,
    LANDING_APPROACH,
    LANDING,
    TAKEOFF,
    SITTING_FLAMING,
    SITTING_SCANNING,
    SITTING_ATTACKING;

    public int m_48471741() {
        return this.ordinal();
    }

    public boolean m_51960293() {
        return this == SITTING_FLAMING || this == SITTING_ATTACKING || this == SITTING_SCANNING;
    }

    public static EnderDragonPhase byId(int i) {
        return i >= 0 && i < values().length ? values()[i] : HOLDING_PATTERN;
    }
}

