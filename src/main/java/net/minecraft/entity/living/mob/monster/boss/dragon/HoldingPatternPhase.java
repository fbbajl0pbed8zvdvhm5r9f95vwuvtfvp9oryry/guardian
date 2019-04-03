package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.EndExitPortalFeature;

public class HoldingPatternPhase extends AbstractEnderDragonPhaseInstance {
    private static final C_33411697 f_13674694 = new C_33411697().m_19840068(64.0);
    private Path path;
    private Vec3d target;
    private boolean clockwise;

    public HoldingPatternPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public EnderDragonPhase<HoldingPatternPhase> getPhase() {
        return EnderDragonPhase.HOLDING_PATTERN;
    }

    @Override
    public void serverTick() {
        double d = this.target == null ? 0.0 : this.target.squaredDistanceTo(this.dragon.x, this.dragon.y, this.dragon.z);
        if (d < 100.0 || d > 22500.0 || this.dragon.collidingHorizontally || this.dragon.collidingVertically) {
            this.findTarget();
        }
    }

    @Override
    public void start() {
        this.path = null;
        this.target = null;
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return this.target;
    }

    private void findTarget() {
        if (this.path != null && this.path.isDone()) {
            BlockPos blockPos = this.dragon.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(EndExitPortalFeature.PORTAL_POS));
            int i = this.dragon.getFight() == null ? 0 : this.dragon.getFight().getAliveCrystalCount();
            if (this.dragon.getRandom().nextInt(i + 3) == 0) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING_APPROACH);
                return;
            }

            double d = 64.0;
            PlayerEntity playerEntity = this.dragon.world.m_74058616(f_13674694, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            if (playerEntity != null) {
                d = blockPos.m_63886749(playerEntity.m_91583273(), true) / 512.0;
            }

            if (playerEntity != null
                && !playerEntity.abilities.invulnerable
                && (this.dragon.getRandom().nextInt(MathHelper.abs((int)d) + 2) == 0 || this.dragon.getRandom().nextInt(i + 2) == 0)) {
                this.strafePlayer(playerEntity);
                return;
            }
        }

        if (this.path == null || this.path.isDone()) {
            int j = this.dragon.getNearestPathNodeIndex();
            int k = j;
            if (this.dragon.getRandom().nextInt(8) == 0) {
                this.clockwise = !this.clockwise;
                k += 6;
            }

            if (this.clockwise) {
                k++;
            } else {
                k--;
            }

            if (this.dragon.getFight() != null && this.dragon.getFight().getAliveCrystalCount() >= 0) {
                k %= 12;
                if (k < 0) {
                    k += 12;
                }
            } else {
                k -= 12;
                k &= 7;
                k += 12;
            }

            this.path = this.dragon.findPath(j, k, null);
            if (this.path != null) {
                this.path.advance();
            }
        }

        this.followPath();
    }

    private void strafePlayer(PlayerEntity playerEntity) {
        this.dragon.getPhaseManager().setPhase(EnderDragonPhase.STRAFE_PLAYER);
        this.dragon.getPhaseManager().getPhase(EnderDragonPhase.STRAFE_PLAYER).setTarget(playerEntity);
    }

    private void followPath() {
        if (this.path != null && !this.path.isDone()) {
            Vec3d vec3d = this.path.getCurrentPos();
            this.path.advance();
            double d = vec3d.x;
            double e = vec3d.z;

            double f;
            do {
                f = vec3d.y + this.dragon.getRandom().nextFloat() * 20.0F;
            } while (f < vec3d.y);

            this.target = new Vec3d(d, f, e);
        }
    }

    @Override
    public void onCrystalDestroyed(EnderCrystalEntity enderCrystalEntity, BlockPos blockPos, DamageSource damageSource, @Nullable PlayerEntity playerEntity) {
        if (playerEntity != null && !playerEntity.abilities.invulnerable) {
            this.strafePlayer(playerEntity);
        }
    }
}

