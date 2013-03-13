package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    boolean groupRevenge;
    MobEntity field_3625;

    public RevengeGoal(MobEntity var1, boolean var2) {
        super(var1, 16.0F, false);
        this.groupRevenge = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        return this.method_2770(this.field_3640.method_2619(), true);
    }

    @Override
    public boolean shouldContinue() {
        return this.field_3640.method_2619() != null && this.field_3640.method_2619() != this.field_3625;
    }

    @Override
    public void start() {
        this.field_3640.method_2629(this.field_3640.method_2619());
        this.field_3625 = this.field_3640.method_2619();
        if (this.groupRevenge) {
            for (MobEntity var3 : this.field_3640
                .world
                .getEntitiesInBox(
                    this.field_3640.getClass(),
                    Box.getLocalPool()
                        .getOrCreate(
                            this.field_3640.x, this.field_3640.y, this.field_3640.z, this.field_3640.x + 1.0, this.field_3640.y + 1.0, this.field_3640.z + 1.0
                        )
                        .expand(this.field_3641, 10.0, this.field_3641)
                )) {
                if (this.field_3640 != var3 && var3.method_2623() == null) {
                    var3.method_2629(this.field_3640.method_2619());
                }
            }
        }

        super.start();
    }

    @Override
    public void stop() {
        if (this.field_3640.method_2623() != null
            && this.field_3640.method_2623() instanceof PlayerEntity
            && ((PlayerEntity)this.field_3640.method_2623()).abilities.invulnerable) {
            super.stop();
        }
    }
}

