package net.minecraft.entity.living.mob.water;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;

class SquidEntity__SwimAroundGoal extends Goal {
    private SquidEntity squid;

    public SquidEntity__SwimAroundGoal(SquidEntity var1) {
        this.squid = var1;
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public void tick() {
        int var1 = this.squid.getDespawnTimer();
        if (var1 > 100) {
            this.squid.setTarget(0.0F, 0.0F, 0.0F);
        } else if (this.squid.getRandom().nextInt(50) == 0 || !SquidEntity.m_47070956(this.squid) || !this.squid.hasTarget()) {
            float var2 = this.squid.getRandom().nextFloat() * (float) Math.PI * 2.0F;
            float var3 = MathHelper.cos(var2) * 0.2F;
            float var4 = -0.1F + this.squid.getRandom().nextFloat() * 0.2F;
            float var5 = MathHelper.sin(var2) * 0.2F;
            this.squid.setTarget(var3, var4, var5);
        }
    }
}

