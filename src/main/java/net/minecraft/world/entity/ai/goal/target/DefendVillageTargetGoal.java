package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class DefendVillageTargetGoal extends TargetGoal {
    private final IronGolem golem;
    @Nullable
    private LivingEntity potentialTarget;
    private final TargetingConditions attackTargeting = TargetingConditions.forCombat().range(64.0);

    public DefendVillageTargetGoal(IronGolem ironGolem) {
        super(ironGolem, false, true);
        this.golem = ironGolem;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    public boolean canUse() {
        AABB aABB = this.golem.getBoundingBox().inflate(10.0, 8.0, 10.0);
        List<? extends LivingEntity> list = this.golem.level().getNearbyEntities(Villager.class, this.attackTargeting, this.golem, aABB);
        List<Player> list2 = this.golem.level().getNearbyPlayers(this.attackTargeting, this.golem, aABB);
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            LivingEntity livingEntity = (LivingEntity)var4.next();
            Villager villager = (Villager)livingEntity;
            Iterator var7 = list2.iterator();

            while(var7.hasNext()) {
                Player player = (Player)var7.next();
                int i = villager.getPlayerReputation(player);
                if (i <= -100) {
                    this.potentialTarget = player;
                }
            }
        }

        if (this.potentialTarget == null) {
            return false;
        } else if (!(this.potentialTarget instanceof Player) || !this.potentialTarget.isSpectator() && !((Player)this.potentialTarget).isCreative()) {
            return true;
        } else {
            return false;
        }
    }

    public void start() {
        this.golem.setTarget(this.potentialTarget);
        super.start();
    }
}

