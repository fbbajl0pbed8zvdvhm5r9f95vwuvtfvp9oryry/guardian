package net.minecraft.entity.mob;

import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EndermanEntity extends HostileEntity {
    private static final UUID ATTACKING_SPEED_BOOST_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier endermanAttributeModifier = new AttributeModifier(ATTACKING_SPEED_BOOST_UUID, "Attacking speed boost", 6.2F, 0)
        .setSerialized(false);
    private static boolean[] field_3919 = new boolean[256];
    private int field_3920;
    private int field_3921;
    private Entity field_6913;
    private boolean field_6155;

    public EndermanEntity(World var1) {
        super(var1);
        this.setBounds(0.6F, 2.9F);
        this.stepHeight = 1.0F;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(40.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3F);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(7.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)0));
        this.dataTracker.track(17, new Byte((byte)0));
        this.dataTracker.track(18, new Byte((byte)0));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putShort("carried", (short)Block.getIdByBlock(this.method_8412()));
        var1.putShort("carriedData", (short)this.method_3084());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.method_8411(Block.getById(var1.getShort("carried")));
        this.method_3077(var1.getShort("carriedData"));
    }

    @Override
    protected Entity method_2689() {
        PlayerEntity var1 = this.world.getClosestVisiblePlayer(this, 64.0);
        if (var1 != null) {
            if (this.isPlayerStaring(var1)) {
                this.field_6155 = true;
                if (this.field_3921 == 0) {
                    this.world.playSound(var1.x, var1.y, var1.z, "mob.endermen.stare", 1.0F, 1.0F);
                }

                if (this.field_3921++ == 5) {
                    this.field_3921 = 0;
                    this.method_3080(true);
                    return var1;
                }
            } else {
                this.field_3921 = 0;
            }
        }

        return null;
    }

    private boolean isPlayerStaring(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.armor[3];
        if (var2 != null && var2.getItem() == Item.fromBlock(Blocks.PUMPKIN)) {
            return false;
        }

        Vec3d var3 = var1.method_6146(1.0F).normalize();
        Vec3d var4 = this.world
            .method_22399()
            .method_22408(this.x - var1.x, this.boundingBox.minY + this.height / 2.0F - (var1.y + var1.getEyeHeight()), this.z - var1.z);
        double var5 = var4.length();
        var4 = var4.normalize();
        double var7 = var3.dotProduct(var4);
        return var7 > 1.0 - 0.025 / var5 ? var1.canSee(this) : false;
    }

    @Override
    public void tickMovement() {
        if (this.tickFire()) {
            this.damage(DamageSource.DROWN, 1.0F);
        }

        if (this.field_6913 != this.field_3415) {
            EntityAttributeInstance var1 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            var1.method_6193(endermanAttributeModifier);
            if (this.field_3415 != null) {
                var1.addModifier(endermanAttributeModifier);
            }
        }

        this.field_6913 = this.field_3415;
        if (!this.world.isClient && this.world.getGameRules().getBoolean("mobGriefing")) {
            if (this.method_8412().getMaterial() == Material.AIR) {
                if (this.random.nextInt(20) == 0) {
                    int var6 = MathHelper.floor(this.x - 2.0 + this.random.nextDouble() * 4.0);
                    int var2 = MathHelper.floor(this.y + this.random.nextDouble() * 3.0);
                    int var3 = MathHelper.floor(this.z - 2.0 + this.random.nextDouble() * 4.0);
                    Block var4 = this.world.getBlock(var6, var2, var3);
                    if (field_3919[Block.getIdByBlock(var4)]) {
                        this.method_8411(var4);
                        this.method_3077(this.world.getBlockData(var6, var2, var3));
                        this.world.method_4719(var6, var2, var3, Blocks.AIR);
                    }
                }
            } else if (this.random.nextInt(2000) == 0) {
                int var7 = MathHelper.floor(this.x - 1.0 + this.random.nextDouble() * 2.0);
                int var10 = MathHelper.floor(this.y + this.random.nextDouble() * 2.0);
                int var11 = MathHelper.floor(this.z - 1.0 + this.random.nextDouble() * 2.0);
                Block var12 = this.world.getBlock(var7, var10, var11);
                Block var5 = this.world.getBlock(var7, var10 - 1, var11);
                if (var12.getMaterial() == Material.AIR && var5.getMaterial() != Material.AIR && var5.renderAsNormalBlock()) {
                    this.world.setBlock(var7, var10, var11, this.method_8412(), this.method_3084(), 3);
                    this.method_8411(Blocks.AIR);
                }
            }
        }

        for (int var8 = 0; var8 < 2; var8++) {
            this.world
                .spawnParticle(
                    "portal",
                    this.x + (this.random.nextDouble() - 0.5) * this.width,
                    this.y + this.random.nextDouble() * this.height - 0.25,
                    this.z + (this.random.nextDouble() - 0.5) * this.width,
                    (this.random.nextDouble() - 0.5) * 2.0,
                    -this.random.nextDouble(),
                    (this.random.nextDouble() - 0.5) * 2.0
                );
        }

        if (this.world.isDay() && !this.world.isClient) {
            float var9 = this.getBrightnessAtEyes(1.0F);
            if (var9 > 0.5F
                && this.world.isAboveHighestBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
                && this.random.nextFloat() * 30.0F < (var9 - 0.4F) * 2.0F) {
                this.field_3415 = null;
                this.method_3080(false);
                this.field_6155 = false;
                this.teleportRandomly();
            }
        }

        if (this.tickFire() || this.isOnFire()) {
            this.field_3415 = null;
            this.method_3080(false);
            this.field_6155 = false;
            this.teleportRandomly();
        }

        if (this.isAngry() && !this.field_6155 && this.random.nextInt(100) == 0) {
            this.method_3080(false);
        }

        this.jumping = false;
        if (this.field_3415 != null) {
            this.lookAtEntity(this.field_3415, 100.0F, 100.0F);
        }

        if (!this.world.isClient && this.isAlive()) {
            if (this.field_3415 != null) {
                if (this.field_3415 instanceof PlayerEntity && this.isPlayerStaring((PlayerEntity)this.field_3415)) {
                    if (this.field_3415.squaredDistanceTo(this) < 16.0) {
                        this.teleportRandomly();
                    }

                    this.field_3920 = 0;
                } else if (this.field_3415.squaredDistanceTo(this) > 256.0 && this.field_3920++ >= 30 && this.teleportTo(this.field_3415)) {
                    this.field_3920 = 0;
                }
            } else {
                this.method_3080(false);
                this.field_3920 = 0;
            }
        }

        super.tickMovement();
    }

    protected boolean teleportRandomly() {
        double var1 = this.x + (this.random.nextDouble() - 0.5) * 64.0;
        double var3 = this.y + (this.random.nextInt(64) - 32);
        double var5 = this.z + (this.random.nextDouble() - 0.5) * 64.0;
        return this.teleportTo(var1, var3, var5);
    }

    protected boolean teleportTo(Entity var1) {
        Vec3d var2 = this.world
            .method_22399()
            .method_22408(this.x - var1.x, this.boundingBox.minY + this.height / 2.0F - var1.y + var1.getEyeHeight(), this.z - var1.z);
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
        int var14 = MathHelper.floor(this.x);
        int var15 = MathHelper.floor(this.y);
        int var16 = MathHelper.floor(this.z);
        if (this.world.isPosLoaded(var14, var15, var16)) {
            boolean var17 = false;

            while (!var17 && var15 > 0) {
                Block var18 = this.world.getBlock(var14, var15 - 1, var16);
                if (var18.getMaterial().blocksMovement()) {
                    var17 = true;
                } else {
                    this.y--;
                    var15--;
                }
            }

            if (var17) {
                this.updatePosition(this.x, this.y, this.z);
                if (this.world.doesBoxCollide(this, this.boundingBox).isEmpty() && !this.world.containsFluid(this.boundingBox)) {
                    var13 = true;
                }
            }
        }

        if (!var13) {
            this.updatePosition(var7, var9, var11);
            return false;
        }

        short var30 = 128;

        for (int var31 = 0; var31 < var30; var31++) {
            double var19 = var31 / (var30 - 1.0);
            float var21 = (this.random.nextFloat() - 0.5F) * 0.2F;
            float var22 = (this.random.nextFloat() - 0.5F) * 0.2F;
            float var23 = (this.random.nextFloat() - 0.5F) * 0.2F;
            double var24 = var7 + (this.x - var7) * var19 + (this.random.nextDouble() - 0.5) * this.width * 2.0;
            double var26 = var9 + (this.y - var9) * var19 + this.random.nextDouble() * this.height;
            double var28 = var11 + (this.z - var11) * var19 + (this.random.nextDouble() - 0.5) * this.width * 2.0;
            this.world.spawnParticle("portal", var24, var26, var28, var21, var22, var23);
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

    public void method_8411(Block var1) {
        this.dataTracker.setProperty(16, (byte)(Block.getIdByBlock(var1) & 0xFF));
    }

    public Block method_8412() {
        return Block.getById(this.dataTracker.getByte(16));
    }

    public void method_3077(int var1) {
        this.dataTracker.setProperty(17, (byte)(var1 & 0xFF));
    }

    public int method_3084() {
        return this.dataTracker.getByte(17);
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        this.method_3080(true);
        if (var1 instanceof EntityDamageSource && var1.getAttacker() instanceof PlayerEntity) {
            this.field_6155 = true;
        }

        if (var1 instanceof ProjectileDamageSource) {
            this.field_6155 = false;

            for (int var3 = 0; var3 < 64; var3++) {
                if (this.teleportRandomly()) {
                    return true;
                }
            }

            return false;
        } else {
            return super.damage(var1, var2);
        }
    }

    public boolean isAngry() {
        return this.dataTracker.getByte(18) > 0;
    }

    public void method_3080(boolean var1) {
        this.dataTracker.setProperty(18, (byte)(var1 ? 1 : 0));
    }

    static {
        field_3919[Block.getIdByBlock(Blocks.GRASS)] = true;
        field_3919[Block.getIdByBlock(Blocks.DIRT)] = true;
        field_3919[Block.getIdByBlock(Blocks.field_7431)] = true;
        field_3919[Block.getIdByBlock(Blocks.GRAVEL)] = true;
        field_3919[Block.getIdByBlock(Blocks.YELLOW_FLOWER)] = true;
        field_3919[Block.getIdByBlock(Blocks.RED_FLOWER)] = true;
        field_3919[Block.getIdByBlock(Blocks.BROWN_MUSHROOM)] = true;
        field_3919[Block.getIdByBlock(Blocks.RED_MUSHROOM)] = true;
        field_3919[Block.getIdByBlock(Blocks.TNT)] = true;
        field_3919[Block.getIdByBlock(Blocks.CACTUS)] = true;
        field_3919[Block.getIdByBlock(Blocks.CLAY)] = true;
        field_3919[Block.getIdByBlock(Blocks.PUMPKIN)] = true;
        field_3919[Block.getIdByBlock(Blocks.MELON_BLOCK)] = true;
        field_3919[Block.getIdByBlock(Blocks.MYCELIUM)] = true;
    }
}

