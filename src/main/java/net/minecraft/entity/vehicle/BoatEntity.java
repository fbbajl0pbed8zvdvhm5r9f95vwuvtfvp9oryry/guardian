package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.c2s.play.BoatPaddleC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class BoatEntity extends Entity {
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_TICKS = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_SIDE = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Float> DAMAGE_WOBBLE_STRENGTH = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Integer> BOAT_TYPE = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Float>[] LEFT_PADDLE_MOVING = new DataAttribute[]{
        SyncedData.registerSerializer(BoatEntity.class, DataSerializers.FLOAT), SyncedData.registerSerializer(BoatEntity.class, DataSerializers.FLOAT)
    };
    private final BoatEntity.C_67966905[] f_83852625 = new BoatEntity.C_67966905[]{new BoatEntity.C_67966905(), new BoatEntity.C_67966905()};
    private float f_58323565;
    private float f_32524362;
    private float f_43151486;
    private float f_41439879;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;

    public BoatEntity(World world) {
        super(world);
        this.blocksBuilding = true;
        this.setSize(1.375F, 0.455F);
    }

    public BoatEntity(World world, double d, double e, double f) {
        this(world);
        this.setPosition(d, e, f);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(DAMAGE_WOBBLE_TICKS, 0);
        this.syncedData.register(DAMAGE_WOBBLE_SIDE, 1);
        this.syncedData.register(DAMAGE_WOBBLE_STRENGTH, 0.0F);
        this.syncedData.register(BOAT_TYPE, BoatEntity.Type.OAK.ordinal());

        for (int i = 0; i < LEFT_PADDLE_MOVING.length; i++) {
            this.syncedData.register(LEFT_PADDLE_MOVING[i], 0.0F);
        }
    }

    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.getShape();
    }

    @Override
    public Box getCollisionShape() {
        return this.getShape();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public double getMountHeight() {
        return -0.3;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (this.world.isClient || this.removed) {
            return true;
        }

        if (damageSource instanceof ProjectileDamageSource && damageSource.getAttacker() != null && this.hasPassenger(damageSource.getAttacker())) {
            return false;
        }

        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() + f * 10.0F);
        this.markDamaged();
        boolean bl = damageSource.getAttacker() instanceof PlayerEntity && ((PlayerEntity)damageSource.getAttacker()).abilities.creativeMode;
        if (bl || this.getDamage() > 40.0F) {
            if (!bl && this.world.getGameRules().getBoolean("doEntityDrops")) {
                this.dropItem(this.asItem(), 1, 0.0F);
            }

            this.remove();
        }

        return true;
    }

    @Override
    public void push(Entity entity) {
        if (entity instanceof BoatEntity) {
            super.push(entity);
        }
    }

    private Item asItem() {
        switch (this.getType()) {
            case OAK:
            default:
                return Items.BOAT;
            case SPRUCE:
                return Items.SPRUCE_BOAT;
            case BIRCH:
                return Items.BIRCH_BOAT;
            case JUNGLE:
                return Items.JUNGLE_BOAT;
            case ACACIA:
                return Items.ACACIA_BOAT;
            case DARK_OAK:
                return Items.DARK_OAK_BOAT;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() * 11.0F);
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public Direction getMovementDirection() {
        return this.getHorizontalFacing().clockwiseY();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYaw = g;
        this.lerpPitch = h;
        this.lerpSteps = i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
    }

    @Override
    public void tick() {
        if (this.getDamagedTimer() > 0) {
            this.setDamagedTimer(this.getDamagedTimer() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.m_68253188(Arm.LEFT).f_04816949 = this.m_60775344(Arm.LEFT);
        this.m_68253188(Arm.RIGHT).f_04816949 = this.m_60775344(Arm.RIGHT);
        super.tick();
        if (this.isLogicalSideForUpdatingMovement()) {
            this.lerpSteps = 0;
        } else {
            this.updatePositionAndRotation();
        }

        this.m_65515977();
        this.m_70830755();
        if (this.isLogicalSideForUpdatingMovement()) {
            if (this.world.isClient) {
                this.world.sendPacketToServer(new BoatPaddleC2SPacket(this.m_60775344(Arm.LEFT), this.m_60775344(Arm.RIGHT)));
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
        }

        this.checkBlockCollisions();
        List<Entity> list = this.world.getEntities(this, this.getShape().grown(0.2F, 0.05F, 0.2F), EntityFilter.canBePushedBy(this));
        if (!list.isEmpty()) {
            double d = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ + 5.0;
            boolean bl = !this.world.isClient && d > 0.01F;

            for (int i = 0; i < list.size(); i++) {
                Entity entity = list.get(i);
                if (bl && entity instanceof MobEntity && !entity.isRiding() && this.getPassengers().size() < 2) {
                    entity.startRiding(this);
                } else {
                    this.push(entity);
                }
            }
        }
    }

    private void updatePositionAndRotation() {
        if (this.lerpSteps > 0) {
            double d = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double e = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double f = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double g = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
            this.yaw = (float)(this.yaw + g / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(d, e, f);
            this.setRotation(this.yaw, this.pitch);
        }
    }

    private void m_65515977() {
        Vec3d vec3d = new Vec3d(this.velocityX, 0.0, this.velocityZ);
        float f = 1.0F + (float)vec3d.length() * 30.0F;
        if (this.world.random.nextInt(30) == 0) {
            f *= 10.0F;
        }

        this.f_32524362 += 0.05F * f;
        float g = 0.1F;
        float h = 0.0F;
        float i = 0.0F;
        BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
        BlockState blockState = this.world.getBlockState(blockPos);
        BlockState blockState2 = this.world.getBlockState(blockPos.up());
        if (blockState.getMaterial() == Material.WATER && blockState2.getMaterial() != Material.WATER) {
            i = (1.0F - ((float)this.y - blockPos.getY() - 0.85F)) * 0.9F + g;
            h = 1.0F + MathHelper.sin(this.f_32524362) * 0.035F;
            this.f_58323565 = 0.9F;
            this.f_43151486 = 0.0F;
        } else if (blockState.getMaterial() == Material.WATER && blockState2.getMaterial() == Material.WATER) {
            i = 0.01F;
            this.f_58323565 = 0.9F;
            this.f_43151486++;
        } else if (blockState.getMaterial() == Material.AIR) {
            BlockState blockState3 = this.world.getBlockState(blockPos.down());
            if (blockState3.getMaterial() == Material.WATER) {
                this.f_58323565 = 0.9F;
            } else if (blockState3.getMaterial().blocksMovement()) {
                this.f_58323565 = 0.35F;
            } else {
                this.f_58323565 = 1.0F;
            }
        }

        this.velocityY -= 0.04F;
        this.velocityX = this.velocityX * this.f_58323565;
        this.velocityZ = this.velocityZ * this.f_58323565;
        this.f_41439879 = this.f_41439879 * this.f_58323565;
        if (i != 0.0F) {
            this.velocityY *= 0.7F;
            float j = (i - h - g) * 0.15F;
            this.velocityY = Math.min(this.velocityY + 0.05F, j);
        }
    }

    private void m_70830755() {
        if (this.hasPassengers()) {
            if (this.f_43151486 >= 25.0F) {
                this.yeetPassengers();
            } else {
                Vec3d vec3d = new Vec3d(3.0, 0.0, 0.0);
                Vec3d vec3d2 = Vec3d.ZERO;
                Vec3d vec3d3 = Vec3d.ZERO;
                float f = this.m_56594162(Arm.LEFT);
                float g = this.m_56594162(Arm.RIGHT);
                if (f > 0.0F) {
                    if (!this.m_01131979()) {
                        Vec3d vec3d4 = new Vec3d(0.0, 0.0, f);
                        vec3d2 = vec3d2.add(0.0, 0.0, f);
                        vec3d3 = vec3d3.add(vec3d.scale(-1.0).cross(vec3d4));
                    }

                    this.m_48057385(Arm.LEFT, f);
                }

                if (g > 0.0F) {
                    if (!this.m_01131979()) {
                        Vec3d vec3d5 = new Vec3d(0.0, 0.0, g);
                        vec3d2 = vec3d2.add(0.0, 0.0, g);
                        vec3d3 = vec3d3.add(vec3d.cross(vec3d5));
                    }

                    this.m_48057385(Arm.RIGHT, g);
                }

                Vec3d vec3d6 = new Vec3d(this.velocityX, 0.0, this.velocityZ);
                if (vec3d6.length() < 0.1F && vec3d3.m_65908990() > 0.0) {
                    vec3d2 = vec3d2.scale(0.35F);
                    vec3d3 = vec3d3.scale(1.6F);
                }

                this.f_41439879 = (float)(this.f_41439879 + vec3d3.y * 10.0);
                this.yaw = this.yaw + this.f_41439879;
                vec3d2 = vec3d2.rotateY((-this.yaw + 90.0F) * (float) (Math.PI / 180.0));
                this.velocityX = this.velocityX + vec3d2.x;
                this.velocityY = this.velocityY + vec3d2.y;
                this.velocityZ = this.velocityZ + vec3d2.z;
            }
        }
    }

    public boolean m_01131979() {
        return this.f_58323565 >= 1.0F;
    }

    public float m_56594162(Arm arm) {
        return 0.01375F * this.m_68253188(arm).f_13786645;
    }

    public void m_48057385(Arm arm, float f) {
        float g = this.m_60775344(arm) + f;
        float h = 1000.0F;
        if (g > h) {
            g -= h;
        }

        this.syncedData.set(LEFT_PADDLE_MOVING[arm.ordinal()], g);
    }

    @Override
    public void updateRiderPositon(Entity entity) {
        if (this.hasPassenger(entity)) {
            float f = 0.0F;
            float g = (float)((this.removed ? 0.01F : this.getMountHeight()) + entity.getRideHeight());
            if (this.getPassengers().size() > 1) {
                int i = this.getPassengers().indexOf(entity);
                if (i == 0) {
                    f = 0.2F;
                } else {
                    f = -0.6F;
                }
            }

            Vec3d vec3d = new Vec3d(f, 0.0, 0.0).rotateY(-this.yaw * (float) (Math.PI / 180.0));
            entity.setPosition(this.x + vec3d.x, this.y + g, this.z + vec3d.z);
            entity.yaw = entity.yaw + this.f_41439879;
            entity.setHeadYaw(entity.getHeadYaw() + this.f_41439879);
            this.copyEntityData(entity);
        }
    }

    protected void copyEntityData(Entity entity) {
        entity.setBodyYaw(this.yaw - 90.0F);
        float f = MathHelper.wrapDegrees(entity.yaw - this.yaw + 90.0F);
        float g = MathHelper.clamp(f, -90.0F, 90.0F);
        entity.lastYaw += g - f;
        entity.yaw += g - f;
        entity.setHeadYaw(entity.yaw);
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putString("Type", this.getType().getKey());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void onPassengerLookAround(Entity entity) {
        this.copyEntityData(entity);
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Type", 8)) {
            this.setType(BoatEntity.Type.byKey(nbtCompound.getString("Type")));
        }
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, ItemStack itemStack, InteractionHand interactionHand) {
        if (!this.world.isClient) {
            playerEntity.startRiding(this);
        }

        return true;
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        if (bl) {
            if (this.fallDistance > 3.0F) {
                this.takeFallDamage(this.fallDistance, 1.0F);
                if (!this.world.isClient && !this.removed) {
                    this.remove();
                    if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                        for (int i = 0; i < 3; i++) {
                            this.dropItem(new ItemStack(Item.byBlock(Blocks.PLANKS), 1, this.getType().getId()), 0.0F);
                        }

                        for (int j = 0; j < 2; j++) {
                            this.dropItem(Items.STICK, 1, 0.0F);
                        }
                    }
                }

                this.fallDistance = 0.0F;
            }
        } else if (this.world.getBlockState(new BlockPos(this).down()).getMaterial() != Material.WATER && d < 0.0) {
            this.fallDistance = (float)(this.fallDistance - d);
        }
    }

    public float m_60775344(Arm arm) {
        return this.syncedData.get(LEFT_PADDLE_MOVING[arm.ordinal()]);
    }

    @Environment(EnvType.CLIENT)
    public float interpolatePaddlePhase(Arm arm, float f) {
        float g = this.m_68253188(arm).f_04816949;
        float h = this.m_60775344(arm);
        return (float)MathHelper.clampedLerp(g, h, f);
    }

    public void setDamage(float f) {
        this.syncedData.set(DAMAGE_WOBBLE_STRENGTH, f);
    }

    public float getDamage() {
        return this.syncedData.get(DAMAGE_WOBBLE_STRENGTH);
    }

    public void setDamagedTimer(int i) {
        this.syncedData.set(DAMAGE_WOBBLE_TICKS, i);
    }

    public int getDamagedTimer() {
        return this.syncedData.get(DAMAGE_WOBBLE_TICKS);
    }

    public void setDamagedSwingDirection(int i) {
        this.syncedData.set(DAMAGE_WOBBLE_SIDE, i);
    }

    public int getDamagedSwingDirection() {
        return this.syncedData.get(DAMAGE_WOBBLE_SIDE);
    }

    public void setType(BoatEntity.Type type) {
        this.syncedData.set(BOAT_TYPE, type.ordinal());
    }

    public BoatEntity.Type getType() {
        return BoatEntity.Type.byId(this.syncedData.get(BOAT_TYPE));
    }

    public void setPaddleMovings(float f, float g) {
        this.syncedData.set(LEFT_PADDLE_MOVING[0], f);
        this.syncedData.set(LEFT_PADDLE_MOVING[1], g);
    }

    @Override
    protected boolean canAddPassenger(Entity entity) {
        return this.getPassengers().size() < 2;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_40618970(Arm arm, boolean bl) {
        BoatEntity.C_67966905 c_67966905 = this.m_68253188(arm);
        boolean bl2 = c_67966905.f_58050122 >= 0;
        boolean bl3;
        if (bl) {
            if (bl2) {
                int i = this.ticks - c_67966905.f_58050122;
                if (i < 10) {
                    c_67966905.f_13786645 = 1.5F;
                } else {
                    c_67966905.f_13786645 = Math.max(c_67966905.f_13786645 - 0.05F, 1.0F);
                }
            } else {
                int j = this.ticks - c_67966905.f_13674652;
                if (j < 10) {
                    c_67966905.f_13786645 = Math.max(c_67966905.f_13786645 - 0.05F, 1.0F);
                } else {
                    c_67966905.f_13786645 = 1.5F;
                }

                this.syncedData.set(LEFT_PADDLE_MOVING[arm.ordinal()], 0.0F);
                c_67966905.f_58050122 = this.ticks;
            }

            bl3 = true;
        } else {
            if (bl2) {
                c_67966905.f_13674652 = c_67966905.f_58050122;
                c_67966905.f_58050122 = -1;
            }

            if (c_67966905.f_13786645 > 0.01F) {
                c_67966905.f_13786645 /= 2.0F;
            } else {
                c_67966905.f_13786645 = 0.0F;
            }

            bl3 = c_67966905.f_13674652 > this.ticks - 10;
        }

        return bl3;
    }

    @Override
    public Entity getControllingPassenger() {
        List<Entity> list = this.getPassengers();
        return list.isEmpty() ? null : list.get(0);
    }

    protected BoatEntity.C_67966905 m_68253188(Arm arm) {
        return this.f_83852625[arm.ordinal()];
    }

    public static class C_67966905 {
        @Environment(EnvType.CLIENT)
        private int f_13674652;
        @Environment(EnvType.CLIENT)
        private int f_58050122;
        private float f_04816949;
        private float f_13786645;

        protected C_67966905() {
        }
    }

    public enum Type {
        OAK(PlanksBlock.Variant.OAK.getId(), "oak"),
        SPRUCE(PlanksBlock.Variant.SPRUCE.getId(), "spruce"),
        BIRCH(PlanksBlock.Variant.BIRCH.getId(), "birch"),
        JUNGLE(PlanksBlock.Variant.JUNGLE.getId(), "jungle"),
        ACACIA(PlanksBlock.Variant.ACACIA.getId(), "acacia"),
        DARK_OAK(PlanksBlock.Variant.DARK_OAK.getId(), "dark_oak");

        private final String key;
        private final int id;

        Type(int i, String string) {
            this.key = string;
            this.id = i;
        }

        public String getKey() {
            return this.key;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static BoatEntity.Type byId(int i) {
            if (i < 0 || i >= values().length) {
                i = 0;
            }

            return values()[i];
        }

        public static BoatEntity.Type byKey(String string) {
            for (int i = 0; i < values().length; i++) {
                if (values()[i].getKey().equals(string)) {
                    return values()[i];
                }
            }

            return values()[0];
        }
    }
}

