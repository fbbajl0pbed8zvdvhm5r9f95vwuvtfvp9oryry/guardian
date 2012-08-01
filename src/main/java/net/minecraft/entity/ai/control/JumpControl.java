package net.minecraft.entity.ai.control;

import net.minecraft.entity.mob.MobEntity;

public class JumpControl {
    private MobEntity mob;
    private boolean active = false;

    public JumpControl(MobEntity var1) {
        this.mob = var1;
    }

    public void setActive() {
        this.active = true;
    }

    public void tick() {
        this.mob.method_2655(this.active);
        this.active = false;
    }
}

