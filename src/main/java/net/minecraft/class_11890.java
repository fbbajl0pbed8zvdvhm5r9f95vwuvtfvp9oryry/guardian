package net.minecraft;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class class_11890 extends LivingEntity {
    public static final Arm field_62509 = Arm.RIGHT;
    public static final int field_62510 = 0;
    public static final float field_62511 = 1.62F;
    public static final Vec3d field_62512 = new Vec3d(0.0, 0.6, 0.0);
    protected static final TrackedData<Byte> field_62513 = DataTracker.registerData(class_11890.class, TrackedDataHandlerRegistry.BYTE);
    protected static final TrackedData<Byte> field_62514 = DataTracker.registerData(class_11890.class, TrackedDataHandlerRegistry.BYTE);

    protected class_11890(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(field_62513, (byte)field_62509.getId());
        builder.add(field_62514, (byte)0);
    }

    @Override
    public Arm getMainArm() {
        return this.dataTracker.get(field_62513) == 0 ? Arm.LEFT : Arm.RIGHT;
    }

    public void method_74090(Arm arm) {
        this.dataTracker.set(field_62513, (byte)(arm == Arm.LEFT ? 0 : 1));
    }

    public boolean method_74091(PlayerModelPart playerModelPart) {
        return (this.getDataTracker().get(field_62514) & playerModelPart.getBitFlag()) == playerModelPart.getBitFlag();
    }
}

