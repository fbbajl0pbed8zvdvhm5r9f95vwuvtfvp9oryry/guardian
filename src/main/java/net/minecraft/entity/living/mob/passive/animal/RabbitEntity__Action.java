package net.minecraft.entity.living.mob.passive.animal;

enum RabbitEntity__Action {
    NONE(0.0F, 0.0F, 30, 1),
    HOP(0.8F, 0.2F, 20, 10),
    STEP(1.0F, 0.45F, 14, 14),
    SPRINT(1.75F, 0.2F, 7, 8),
    ATTACK(1.0F, 0.45F, 7, 8);

    private final float speed;
    private final float jumpStrength;
    private final int jumpDelay;
    private final int jumpDuration;

    RabbitEntity__Action(float var3, float var4, int var5, int var6) {
        this.speed = var3;
        this.jumpStrength = var4;
        this.jumpDelay = var5;
        this.jumpDuration = var6;
    }

    public float getSpeed() {
        return this.speed;
    }

    public float getJumpStrength() {
        return this.jumpStrength;
    }

    public int getJumpDelay() {
        return this.jumpDelay;
    }

    public int getJumpDuration() {
        return this.jumpDuration;
    }
}

