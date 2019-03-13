package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_8688443;

public class TemptGoal extends Goal {
    private static final C_8688443 f_2367293 = new C_8688443().m_6070274(10.0).m_4883603().m_0961017().m_5465426().m_4720291();
    protected final PathFinderMobEntity mob;
    private final double speed;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double targetPitch;
    private double targetYaw;
    protected PlayerEntity player;
    private int delay;
    private boolean active;
    private final Ingredient temptingItems;
    private final boolean scaredByMovement;

    public TemptGoal(PathFinderMobEntity pathFinderMobEntity, double d, Ingredient ingredient, boolean bl) {
        this(pathFinderMobEntity, d, bl, ingredient);
    }

    public TemptGoal(PathFinderMobEntity pathFinderMobEntity, double d, boolean bl, Ingredient ingredient) {
        this.mob = pathFinderMobEntity;
        this.speed = d;
        this.temptingItems = ingredient;
        this.scaredByMovement = bl;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
        if (!(pathFinderMobEntity.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for TemptGoal");
        }
    }

    @Override
    public boolean canStart() {
        if (this.delay > 0) {
            this.delay--;
            return false;
        } else {
            this.player = this.mob.world.m_2756170(f_2367293, this.mob);
            return this.player == null ? false : this.isTempting(this.player.getItemInMainHand()) || this.isTempting(this.player.getItemInOffHand());
        }
    }

    protected boolean isTempting(ItemStack itemStack) {
        return this.temptingItems.test(itemStack);
    }

    @Override
    public boolean shouldContinue() {
        if (this.m_1041224()) {
            if (this.mob.squaredDistanceTo(this.player) < 36.0) {
                if (this.player.squaredDistanceTo(this.targetX, this.targetY, this.targetZ) > 0.010000000000000002) {
                    return false;
                }

                if (Math.abs(this.player.pitch - this.targetPitch) > 5.0 || Math.abs(this.player.yaw - this.targetYaw) > 5.0) {
                    return false;
                }
            } else {
                this.targetX = this.player.x;
                this.targetY = this.player.y;
                this.targetZ = this.player.z;
            }

            this.targetPitch = this.player.pitch;
            this.targetYaw = this.player.yaw;
        }

        return this.canStart();
    }

    protected boolean m_1041224() {
        return this.scaredByMovement;
    }

    @Override
    public void start() {
        this.targetX = this.player.x;
        this.targetY = this.player.y;
        this.targetZ = this.player.z;
        this.active = true;
    }

    @Override
    public void stop() {
        this.player = null;
        this.mob.getNavigation().stop();
        this.delay = 100;
        this.active = false;
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookatValues(this.player, this.mob.getMaxHeadRotation() + 20, this.mob.getLookPitchSpeed());
        if (this.mob.squaredDistanceTo(this.player) < 6.25) {
            this.mob.getNavigation().stop();
        } else {
            this.mob.getNavigation().moveTo(this.player, this.speed);
        }
    }

    public boolean isActive() {
        return this.active;
    }
}

