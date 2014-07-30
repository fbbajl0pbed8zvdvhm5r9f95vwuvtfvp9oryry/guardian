package net.minecraft.entity.living.mob.monster;

import com.google.common.collect.Sets;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EndermanEntity extends MonsterEntity {
    private static final UUID ATTACK_SPEED_BOOST_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier ATTACK_SPEED_BOOST = new AttributeModifier(ATTACK_SPEED_BOOST_UUID, "Attacking speed boost", 0.15F, 0)
        .setSerialized(false);
    private static final Set HOLDABLE_BLOCKS = Sets.newIdentityHashSet();
    private boolean attackedByPlayer;

    public EndermanEntity(World var1) {
        super(var1);
        this.setSize(0.6F, 2.9F);
        this.stepHeight = 1.0F;
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.goalSelector.addGoal(10, new EndermanEntity__PlaceBlockGoal(this));
        this.goalSelector.addGoal(11, new EndermanEntity__PickUpBlockGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, false));
        this.targetSelector.addGoal(2, new EndermanEntity__LookAtPlayerGoal(this));
        this.targetSelector.addGoal(3, new ActiveTargetGoal(this, EndermiteEntity.class, 10, true, false, new EndermanEntity__47257802(this)));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(40.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(7.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(64.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, new Short((short)0));
        this.syncedData.register(17, new Byte((byte)0));
        this.syncedData.register(18, new Byte((byte)0));
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        BlockState var2 = this.getCarriedBlock();
        var1.putShort("carried", (short)Block.getId(var2.getBlock()));
        var1.putShort("carriedData", (short)var2.getBlock().getMetadataFromState(var2));
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        BlockState var2;
        if (var1.contains("carried", 8)) {
            var2 = Block.byKey(var1.getString("carried")).getStateFromMetadata(var1.getShort("carriedData") & 65535);
        } else {
            var2 = Block.byId(var1.getShort("carried")).getStateFromMetadata(var1.getShort("carriedData") & 65535);
        }

        this.setCarriedBlock(var2);
    }

    private boolean isLookedAtBy(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.armor[3];
        if (var2 != null && var2.getItem() == Item.byBlock(Blocks.PUMPKIN)) {
            return false;
        }

        Vec3d var3 = var1.getRotationVec(1.0F).normalize();
        Vec3d var4 = new Vec3d(this.x - var1.x, this.getShape().minY + this.height / 2.0F - (var1.y + var1.getEyeHeight()), this.z - var1.z);
        double var5 = var4.length();
        var4 = var4.normalize();
        double var7 = var3.dot(var4);
        return var7 > 1.0 - 0.025 / var5 ? var1.canSee(this) : false;
    }

    @Override
    public float getEyeHeight() {
        return 2.55F;
    }

    @Override
    public void mobTick() {
        if (this.world.isClient) {
            for (int var1 = 0; var1 < 2; var1++) {
                this.world
                    .addParticle(
                        ParticleType.PORTAL,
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
        super.mobTick();
    }

    @Override
    protected void mobAiTick() {
        if (this.isInWaterOrRain()) {
            this.takeDamage(DamageSource.DROWN, 1.0F);
        }

        if (this.isAngry() && !this.attackedByPlayer && this.random.nextInt(100) == 0) {
            this.setAngry(false);
        }

        if (this.world.isSunny()) {
            float var1 = this.getBrightness(1.0F);
            if (var1 > 0.5F && this.world.hasSkyAccess(new BlockPos(this)) && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F) {
                this.setAttackTarget(null);
                this.setAngry(false);
                this.attackedByPlayer = false;
                this.teleport();
            }
        }

        super.mobAiTick();
    }

    protected boolean teleport() {
        double var1 = this.x + (this.random.nextDouble() - 0.5) * 64.0;
        double var3 = this.y + (this.random.nextInt(64) - 32);
        double var5 = this.z + (this.random.nextDouble() - 0.5) * 64.0;
        return this.teleportTo(var1, var3, var5);
    }

    protected boolean teleportTo(Entity var1) {
        Vec3d var2 = new Vec3d(this.x - var1.x, this.getShape().minY + this.height / 2.0F - var1.y + var1.getEyeHeight(), this.z - var1.z);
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
        if (this.world.isChunkLoaded(var14)) {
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
                super.teleport(this.x, this.y, this.z);
                if (this.world.getCollisions(this, this.getShape()).isEmpty() && !this.world.containsLiquid(this.getShape())) {
                    var13 = true;
                }
            }
        }

        if (!var13) {
            this.setPosition(var7, var9, var11);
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
            this.world.addParticle(ParticleType.PORTAL, var22, var24, var26, var19, var20, var21);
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
    protected Item getDropItem() {
        return Items.ENDER_PEARL;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        Item var3 = this.getDropItem();
        if (var3 != null) {
            int var4 = this.random.nextInt(2 + var2);

            for (int var5 = 0; var5 < var4; var5++) {
                this.dropItem(var3, 1);
            }
        }
    }

    public void setCarriedBlock(BlockState var1) {
        this.syncedData.update(16, (short)(Block.serialize(var1) & 65535));
    }

    public BlockState getCarriedBlock() {
        return Block.deserialize(this.syncedData.getShort(16) & 65535);
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (var1.getAttacker() == null || !(var1.getAttacker() instanceof EndermiteEntity)) {
            if (!this.world.isClient) {
                this.setAngry(true);
            }

            if (var1 instanceof EntityDamageSource && var1.getAttacker() instanceof PlayerEntity) {
                if (var1.getAttacker() instanceof ServerPlayerEntity && ((ServerPlayerEntity)var1.getAttacker()).interactionManager.isCreative()) {
                    this.setAngry(false);
                } else {
                    this.attackedByPlayer = true;
                }
            }

            if (var1 instanceof ProjectileDamageSource) {
                this.attackedByPlayer = false;

                for (int var4 = 0; var4 < 64; var4++) {
                    if (this.teleport()) {
                        return true;
                    }
                }

                return false;
            }
        }

        boolean var3 = super.takeDamage(var1, var2);
        if (var1.bypassesArmor() && this.random.nextInt(10) != 0) {
            this.teleport();
        }

        return var3;
    }

    public boolean isAngry() {
        return this.syncedData.getByte(18) > 0;
    }

    public void setAngry(boolean var1) {
        this.syncedData.update(18, (byte)(var1 ? 1 : 0));
    }

    static {
        HOLDABLE_BLOCKS.add(Blocks.GRASS);
        HOLDABLE_BLOCKS.add(Blocks.DIRT);
        HOLDABLE_BLOCKS.add(Blocks.SAND);
        HOLDABLE_BLOCKS.add(Blocks.GRAVEL);
        HOLDABLE_BLOCKS.add(Blocks.YELLOW_FLOWER);
        HOLDABLE_BLOCKS.add(Blocks.RED_FLOWER);
        HOLDABLE_BLOCKS.add(Blocks.BROWN_MUSHROOM);
        HOLDABLE_BLOCKS.add(Blocks.RED_MUSHROOM);
        HOLDABLE_BLOCKS.add(Blocks.TNT);
        HOLDABLE_BLOCKS.add(Blocks.CACTUS);
        HOLDABLE_BLOCKS.add(Blocks.CLAY);
        HOLDABLE_BLOCKS.add(Blocks.PUMPKIN);
        HOLDABLE_BLOCKS.add(Blocks.MELON_BLOCK);
        HOLDABLE_BLOCKS.add(Blocks.MYCELIUM);
    }
}

