package net.minecraft.entity.mob;

import com.google.common.collect.Sets;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_2640;
import net.minecraft.class_2641;
import net.minecraft.class_2642;
import net.minecraft.class_4542;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EndermanEntity extends HostileEntity {
    private static final UUID ATTACKING_SPEED_BOOST_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier endermanAttributeModifier = new AttributeModifier(ATTACKING_SPEED_BOOST_UUID, "Attacking speed boost", 0.15F, 0)
        .setSerialized(false);
    private static final Set HOLDABLES = Sets.newIdentityHashSet();
    private boolean field_6155;

    public EndermanEntity(World var1) {
        super(var1);
        this.setBounds(0.6F, 2.9F);
        this.stepHeight = 1.0F;
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goals.add(7, new WanderAroundGoal(this, 1.0));
        this.goals.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(8, new LookAroundGoal(this));
        this.goals.add(10, new class_2640(this));
        this.goals.add(11, new class_2642(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new class_2641(this));
        this.attackGoals.add(3, new FollowTargetGoal(this, EndermiteEntity.class, 10, true, false, new class_4542(this)));
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(40.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3F);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(7.0);
        this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(64.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Short((short)0));
        this.dataTracker.track(17, new Byte((byte)0));
        this.dataTracker.track(18, new Byte((byte)0));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        BlockState var2 = this.getCarriedBlock();
        var1.putShort("carried", (short)Block.getIdByBlock(var2.getBlock()));
        var1.putShort("carriedData", (short)var2.getBlock().getData(var2));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        BlockState var2;
        if (var1.contains("carried", 8)) {
            var2 = Block.get(var1.getString("carried")).stateFromData(var1.getShort("carriedData") & 65535);
        } else {
            var2 = Block.getById(var1.getShort("carried")).stateFromData(var1.getShort("carriedData") & 65535);
        }

        this.setCarriedBlock(var2);
    }

    private boolean isPlayerStaring(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.armor[3];
        if (var2 != null && var2.getItem() == Item.fromBlock(Blocks.PUMPKIN)) {
            return false;
        }

        Vec3d var3 = var1.getRotationVector(1.0F).normalize();
        Vec3d var4 = new Vec3d(this.x - var1.x, this.getBoundingBox().minY + this.height / 2.0F - (var1.y + var1.getEyeHeight()), this.z - var1.z);
        double var5 = var4.length();
        var4 = var4.normalize();
        double var7 = var3.dotProduct(var4);
        return var7 > 1.0 - 0.025 / var5 ? var1.canSee(this) : false;
    }

    @Override
    public float getEyeHeight() {
        return 2.55F;
    }

    @Override
    public void tickMovement() {
        if (this.world.isClient) {
            for (int var1 = 0; var1 < 2; var1++) {
                this.world
                    .addParticle(
                        ParticleType.NETHER_PORTAL,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height - 0.25,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        (this.random.nextDouble() - 0.5) * 2.0,
                        -this.random.nextDouble(),
                        (this.random.nextDouble() - 0.5) * 2.0
                    );
            }
        }

        this.jumping = false;
        super.tickMovement();
    }

    @Override
    protected void creatureTick() {
        if (this.tickFire()) {
            this.damage(DamageSource.DROWN, 1.0F);
        }

        if (this.isAngry() && !this.field_6155 && this.random.nextInt(100) == 0) {
            this.method_3080(false);
        }

        if (this.world.isDay()) {
            float var1 = this.getBrightnessAtEyes(1.0F);
            if (var1 > 0.5F && this.world.hasDirectSunlight(new BlockPos(this)) && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F) {
                this.setTarget(null);
                this.method_3080(false);
                this.field_6155 = false;
                this.teleportRandomly();
            }
        }

        super.creatureTick();
    }

    protected boolean teleportRandomly() {
        double var1 = this.x + (this.random.nextDouble() - 0.5) * 64.0;
        double var3 = this.y + (this.random.nextInt(64) - 32);
        double var5 = this.z + (this.random.nextDouble() - 0.5) * 64.0;
        return this.teleportTo(var1, var3, var5);
    }

    protected boolean teleportTo(Entity var1) {
        Vec3d var2 = new Vec3d(this.x - var1.x, this.getBoundingBox().minY + this.height / 2.0F - var1.y + var1.getEyeHeight(), this.z - var1.z);
        var2 = var2.normalize();
        double var3 = 16.0;
        double var5 = this.x + (this.random.nextDouble() - 0.5) * 8.0 - var2.x * var3;
        double var7 = this.y + (this.random.nextInt(16) - 8) - var2.y * var3;
        double var9 = this.z + (this.random.nextDouble() - 0.5) * 8.0 - var2.z * var3;
        return this.teleportTo(var5, var7, var9);
    }

    protected boolean teleportTo(double var1, double var3, double var5) {
        double var7 = this.x;
        double var9 = this.y;
        double var11 = this.z;
        this.x = var1;
        this.y = var3;
        this.z = var5;
        boolean var13 = false;
        BlockPos var14 = new BlockPos(this.x, this.y, this.z);
        if (this.world.blockExists(var14)) {
            boolean var15 = false;

            while (!var15 && var14.getY() > 0) {
                BlockPos var16 = var14.down();
                Block var17 = this.world.getBlockState(var16).getBlock();
                if (var17.getMaterial().blocksMovement()) {
                    var15 = true;
                } else {
                    this.y--;
                    var14 = var16;
                }
            }

            if (var15) {
                super.refreshPositionAfterTeleport(this.x, this.y, this.z);
                if (this.world.doesBoxCollide(this, this.getBoundingBox()).isEmpty() && !this.world.containsFluid(this.getBoundingBox())) {
                    var13 = true;
                }
            }
        }

        if (!var13) {
            this.updatePosition(var7, var9, var11);
            return false;
        }

        short var28 = 128;

        for (int var29 = 0; var29 < var28; var29++) {
            double var30 = var29 / (var28 - 1.0);
            float var19 = (this.random.nextFloat() - 0.5F) * 0.2F;
            float var20 = (this.random.nextFloat() - 0.5F) * 0.2F;
            float var21 = (this.random.nextFloat() - 0.5F) * 0.2F;
            double var22 = var7 + (this.x - var7) * var30 + (this.random.nextDouble() - 0.5) * this.width * 2.0;
            double var24 = var9 + (this.y - var9) * var30 + this.random.nextDouble() * this.height;
            double var26 = var11 + (this.z - var11) * var30 + (this.random.nextDouble() - 0.5) * this.width * 2.0;
            this.world.addParticle(ParticleType.NETHER_PORTAL, var22, var24, var26, var19, var20, var21);
        }

        this.world.playSound(var7, var9, var11, "mob.endermen.portal", 1.0F, 1.0F);
        this.playSound("mob.endermen.portal", 1.0F, 1.0F);
        return true;
    }

    @Override
    protected String getAmbientSound() {
        return this.isAngry() ? "mob.endermen.scream" : "mob.endermen.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.endermen.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.endermen.death";
    }

    @Override
    protected Item getDefaultDrop() {
        return Items.ENDER_PEARL;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        Item var3 = this.getDefaultDrop();
        if (var3 != null) {
            int var4 = this.random.nextInt(2 + var2);

            for (int var5 = 0; var5 < var4; var5++) {
                this.dropItem(var3, 1);
            }
        }
    }

    public void setCarriedBlock(BlockState var1) {
        this.dataTracker.setProperty(16, (short)(Block.getByBlockState(var1) & 65535));
    }

    public BlockState getCarriedBlock() {
        return Block.getStateFromRawId(this.dataTracker.getShort(16) & 65535);
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (var1.getAttacker() == null || !(var1.getAttacker() instanceof EndermiteEntity)) {
            if (!this.world.isClient) {
                this.method_3080(true);
            }

            if (var1 instanceof EntityDamageSource && var1.getAttacker() instanceof PlayerEntity) {
                if (var1.getAttacker() instanceof ServerPlayerEntity && ((ServerPlayerEntity)var1.getAttacker()).interactionManager.isCreative()) {
                    this.method_3080(false);
                } else {
                    this.field_6155 = true;
                }
            }

            if (var1 instanceof ProjectileDamageSource) {
                this.field_6155 = false;

                for (int var4 = 0; var4 < 64; var4++) {
                    if (this.teleportRandomly()) {
                        return true;
                    }
                }

                return false;
            }
        }

        boolean var3 = super.damage(var1, var2);
        if (var1.bypassesArmor() && this.random.nextInt(10) != 0) {
            this.teleportRandomly();
        }

        return var3;
    }

    public boolean isAngry() {
        return this.dataTracker.getByte(18) > 0;
    }

    public void method_3080(boolean var1) {
        this.dataTracker.setProperty(18, (byte)(var1 ? 1 : 0));
    }

    static {
        HOLDABLES.add(Blocks.GRASS);
        HOLDABLES.add(Blocks.DIRT);
        HOLDABLES.add(Blocks.SAND);
        HOLDABLES.add(Blocks.GRAVEL);
        HOLDABLES.add(Blocks.YELLOW_FLOWER);
        HOLDABLES.add(Blocks.RED_FLOWER);
        HOLDABLES.add(Blocks.BROWN_MUSHROOM);
        HOLDABLES.add(Blocks.RED_MUSHROOM);
        HOLDABLES.add(Blocks.TNT);
        HOLDABLES.add(Blocks.CACTUS);
        HOLDABLES.add(Blocks.CLAY);
        HOLDABLES.add(Blocks.PUMPKIN);
        HOLDABLES.add(Blocks.MELON_BLOCK);
        HOLDABLES.add(Blocks.MYCELIUM);
    }
}

