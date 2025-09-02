package net.minecraft.entity;

import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PlayerLikeEntity extends LivingEntity {
    public static final Arm MAIN_ARM = Arm.RIGHT;
    public static final int MODEL_CUSTOMIZATION = 0;
    public static final float EYE_HEIGHT = 1.62F;
    public static final Vec3d VEHICLE_ATTACHMENT = new Vec3d(0.0, 0.6, 0.0);
    protected static final TrackedData<Byte> MAIN_ARM_ID = DataTracker.registerData(PlayerLikeEntity.class, TrackedDataHandlerRegistry.BYTE);
    protected static final TrackedData<Byte> PLAYER_MODE_CUSTOMIZATION_ID = DataTracker.registerData(PlayerLikeEntity.class, TrackedDataHandlerRegistry.BYTE);

    protected PlayerLikeEntity(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(MAIN_ARM_ID, (byte)MAIN_ARM.getId());
        builder.add(PLAYER_MODE_CUSTOMIZATION_ID, (byte)0);
    }

    @Override
    public Arm getMainArm() {
        return this.dataTracker.get(MAIN_ARM_ID) == 0 ? Arm.LEFT : Arm.RIGHT;
    }

    public void setMainArm(Arm arm) {
        this.dataTracker.set(MAIN_ARM_ID, (byte)(arm == Arm.LEFT ? 0 : 1));
    }

    public boolean isModelPartVisible(PlayerModelPart part) {
        return (this.getDataTracker().get(PLAYER_MODE_CUSTOMIZATION_ID) & part.getBitFlag()) == part.getBitFlag();
    }
}

