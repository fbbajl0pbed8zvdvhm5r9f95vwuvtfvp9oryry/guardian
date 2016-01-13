package net.minecraft.entity.living.mob.monster.boss.dragon;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;

public class EnderDragonPhase<T extends EnderDragonPhaseInstance> {
    private static EnderDragonPhase<?>[] ALL = new EnderDragonPhase[0];
    public static final EnderDragonPhase<HoldingPatternPhase> HOLDING_PATTERN = register(HoldingPatternPhase.class, "HoldingPattern");
    public static final EnderDragonPhase<StrafePlayerPhase> STRAFE_PLAYER = register(StrafePlayerPhase.class, "StrafePlayer");
    public static final EnderDragonPhase<LandingApproachPhase> LANDING_APPROACH = register(LandingApproachPhase.class, "LandingApproach");
    public static final EnderDragonPhase<LandingPhase> LANDING = register(LandingPhase.class, "Landing");
    public static final EnderDragonPhase<TakeoffPhase> TAKEOFF = register(TakeoffPhase.class, "Takeoff");
    public static final EnderDragonPhase<SittingFlamingPhase> SITTING_FLAMING = register(SittingFlamingPhase.class, "SittingFlaming");
    public static final EnderDragonPhase<SittingScanningPhase> SITTING_SCANNING = register(SittingScanningPhase.class, "SittingScanning");
    public static final EnderDragonPhase<SittingAttackingPhase> SITTING_ATTACKING = register(SittingAttackingPhase.class, "SittingAttacking");
    public static final EnderDragonPhase<ChargingPlayerPhase> CHARGING_PLAYER = register(ChargingPlayerPhase.class, "ChargingPlayer");
    public static final EnderDragonPhase<DyingPhase> DYING = register(DyingPhase.class, "Dying");
    public static final EnderDragonPhase<HoverPhase> HOVER = register(HoverPhase.class, "Hover");
    private final Class<? extends EnderDragonPhaseInstance> type;
    private final int id;
    private final String key;

    private EnderDragonPhase(int i, Class<? extends EnderDragonPhaseInstance> class_, String string) {
        this.id = i;
        this.type = class_;
        this.key = string;
    }

    public EnderDragonPhaseInstance create(EnderDragonEntity enderDragonEntity) {
        try {
            Constructor<? extends EnderDragonPhaseInstance> constructor = this.getConstructor();
            return constructor.newInstance(enderDragonEntity);
        } catch (Exception exception) {
            throw new Error(exception);
        }
    }

    protected Constructor<? extends EnderDragonPhaseInstance> getConstructor() throws NoSuchMethodException {
        return this.type.getConstructor(EnderDragonEntity.class);
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.key + " (#" + this.id + ")";
    }

    public static EnderDragonPhase<?> byId(int i) {
        return i >= 0 && i < ALL.length ? ALL[i] : HOLDING_PATTERN;
    }

    public static int getCount() {
        return ALL.length;
    }

    private static <T extends EnderDragonPhaseInstance> EnderDragonPhase<T> register(Class<T> class_, String string) {
        EnderDragonPhase<T> enderDragonPhase = new EnderDragonPhase<>(ALL.length, class_, string);
        ALL = Arrays.copyOf(ALL, ALL.length + 1);
        ALL[enderDragonPhase.getId()] = enderDragonPhase;
        return enderDragonPhase;
    }
}

