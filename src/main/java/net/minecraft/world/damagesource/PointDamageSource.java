package net.minecraft.world.damagesource;

import net.minecraft.world.phys.Vec3;

public class PointDamageSource extends DamageSource {
    private final Vec3 damageSourcePosition;

    public PointDamageSource(String msgId, Vec3 damageSourcePosition) {
        super(msgId);
        this.damageSourcePosition = damageSourcePosition;
    }

    /**
     * Gets the location from which the damage originates.
     */
    @Override
    public Vec3 getSourcePosition() {
        return this.damageSourcePosition;
    }
}

