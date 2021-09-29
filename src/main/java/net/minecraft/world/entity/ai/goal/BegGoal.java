package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class BegGoal extends Goal {
    private final Wolf wolf;
    @Nullable
    private Player player;
    private final Level level;
    private final float lookDistance;
    private int lookTime;
    private final TargetingConditions begTargeting;

    public BegGoal(Wolf wolf, float f) {
        this.wolf = wolf;
        this.level = wolf.level;
        this.lookDistance = f;
        this.begTargeting = TargetingConditions.forNonCombat().range((double)f);
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    public boolean canUse() {
        this.player = this.level.getNearestPlayer(this.begTargeting, this.wolf);
        return this.player == null ? false : this.playerHoldingInteresting(this.player);
    }

    public boolean canContinueToUse() {
        if (!this.player.isAlive()) {
            return false;
        } else if (this.wolf.distanceToSqr(this.player) > (double)(this.lookDistance * this.lookDistance)) {
            return false;
        } else {
            return this.lookTime > 0 && this.playerHoldingInteresting(this.player);
        }
    }

    public void start() {
        this.wolf.setIsInterested(true);
        this.lookTime = 40 + this.wolf.getRandom().nextInt(40);
    }

    public void stop() {
        this.wolf.setIsInterested(false);
        this.player = null;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        this.wolf.getLookControl().setLookAt(this.player.getX(), this.player.getEyeY(), this.player.getZ(), 10.0F, (float)this.wolf.getMaxHeadXRot());
        --this.lookTime;
    }

    private boolean playerHoldingInteresting(Player player) {
        InteractionHand[] var2 = InteractionHand.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            InteractionHand interactionHand = var2[var4];
            ItemStack itemStack = player.getItemInHand(interactionHand);
            if (this.wolf.isTame() && itemStack.is(Items.BONE)) {
                return true;
            }

            if (this.wolf.isFood(itemStack)) {
                return true;
            }
        }

        return false;
    }
}

