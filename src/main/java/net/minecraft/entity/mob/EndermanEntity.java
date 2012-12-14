package net.minecraft.entity.mob;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EndermanEntity extends HostileEntity {
    private static boolean[] field_3919 = new boolean[256];
    private int field_3920 = 0;
    private int field_3921 = 0;

    public EndermanEntity(World var1) {
        super(var1);
        this.texture = "/mob/enderman.png";
        this.field_3352 = 0.2F;
        this.setBounds(0.6F, 2.9F);
        this.stepHeight = 1.0F;
    }

    @Override
    public int method_2599() {
        return 40;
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
        var1.putShort("carried", (short)this.method_3083());
        var1.putShort("carriedData", (short)this.method_3084());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.method_3076(var1.getShort("carried"));
        this.method_3077(var1.getShort("carriedData"));
    }

    @Override
    protected Entity method_2689() {
        PlayerEntity var1 = this.world.getClosestVisiblePlayer(this, 64.0);
        if (var1 != null) {
            if (this.isPlayerStaring(var1)) {
                if (this.field_3921 == 0) {
                    this.world.playSound((Entity)var1, "mob.endermen.stare", 1.0F, 1.0F);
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
        if (var2 != null && var2.id == Block.PUMPKIN.id) {
            return false;
        }

        Vec3d var3 = var1.method_2666(1.0F).normalize();
        Vec3d var4 = this.world
            .getVectorPool()
            .getOrCreate(this.x - var1.x, this.boundingBox.minY + this.height / 2.0F - (var1.y + var1.getEyeHeight()), this.z - var1.z);
        double var5 = var4.length();
        var4 = var4.normalize();
        double var7 = var3.dotProduct(var4);
        return var7 > 1.0 - 0.025 / var5 ? var1.method_2673(this) : false;
    }

    @Override
    public void method_2651() {
        if (this.tickFire()) {
            this.damage(DamageSource.DROWN, 1);
        }

        this.field_3352 = this.field_3415 != null ? 6.5F : 0.3F;
        if (!this.world.isClient && this.world.getGameRules().getBoolean("mobGriefing")) {
            if (this.method_3083() == 0) {
                if (this.random.nextInt(20) == 0) {
                    int var1 = MathHelper.floor(this.x - 2.0 + this.random.nextDouble() * 4.0);
                    int var2 = MathHelper.floor(this.y + this.random.nextDouble() * 3.0);
                    int var3 = MathHelper.floor(this.z - 2.0 + this.random.nextDouble() * 4.0);
                    int var4 = this.world.getBlock(var1, var2, var3);
                    if (field_3919[var4]) {
                        this.method_3076(this.world.getBlock(var1, var2, var3));
                        this.method_3077(this.world.getBlockData(var1, var2, var3));
                        this.world.method_3690(var1, var2, var3, 0);
                    }
                }
            } else if (this.random.nextInt(2000) == 0) {
                int var6 = MathHelper.floor(this.x - 1.0 + this.random.nextDouble() * 2.0);
                int var9 = MathHelper.floor(this.y + this.random.nextDouble() * 2.0);
                int var10 = MathHelper.floor(this.z - 1.0 + this.random.nextDouble() * 2.0);
                int var11 = this.world.getBlock(var6, var9, var10);
                int var5 = this.world.getBlock(var6, var9 - 1, var10);
                if (var11 == 0 && var5 > 0 && Block.BLOCKS[var5].renderAsNormalBlock()) {
                    this.world.method_3683(var6, var9, var10, this.method_3083(), this.method_3084());
                    this.method_3076(0);
                }
            }
        }

        for (int var7 = 0; var7 < 2; var7++) {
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
            float var8 = this.getBrightnessAtEyes(1.0F);
            if (var8 > 0.5F
                && this.world.isAboveHighestBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
                && this.random.nextFloat() * 30.0F < (var8 - 0.4F) * 2.0F) {
                this.field_3415 = null;
                this.method_3080(false);
                this.teleportRandomly();
            }
        }

        if (this.tickFire()) {
            this.field_3415 = null;
            this.method_3080(false);
            this.teleportRandomly();
        }

        this.field_3350 = false;
        if (this.field_3415 != null) {
            this.lookAtEntity(this.field_3415, 100.0F, 100.0F);
        }

        if (!this.world.isClient && this.isAlive()) {
            if (this.field_3415 != null) {
                if (this.field_3415 instanceof PlayerEntity && this.isPlayerStaring((PlayerEntity)this.field_3415)) {
                    this.field_3347 = this.field_3348 = 0.0F;
                    this.field_3352 = 0.0F;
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

        super.method_2651();
    }

    protected boolean teleportRandomly() {
        double var1 = this.x + (this.random.nextDouble() - 0.5) * 64.0;
        double var3 = this.y + (this.random.nextInt(64) - 32);
        double var5 = this.z + (this.random.nextDouble() - 0.5) * 64.0;
        return this.teleportTo(var1, var3, var5);
    }

    protected boolean teleportTo(Entity var1) {
        Vec3d var2 = this.world
            .getVectorPool()
            .getOrCreate(this.x - var1.x, this.boundingBox.minY + this.height / 2.0F - var1.y + var1.getEyeHeight(), this.z - var1.z);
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
                int var18 = this.world.getBlock(var14, var15 - 1, var16);
                if (var18 != 0 && Block.BLOCKS[var18].material.blocksMovement()) {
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
    protected int dropOnDeathItemId() {
        return Item.ENDER_PEARL.id;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        int var3 = this.dropOnDeathItemId();
        if (var3 > 0) {
            int var4 = this.random.nextInt(2 + var2);

            for (int var5 = 0; var5 < var4; var5++) {
                this.method_2526(var3, 1);
            }
        }
    }

    public void method_3076(int var1) {
        this.dataTracker.setProperty(16, (byte)(var1 & 0xFF));
    }

    public int method_3083() {
        return this.dataTracker.getByte(16);
    }

    public void method_3077(int var1) {
        this.dataTracker.setProperty(17, (byte)(var1 & 0xFF));
    }

    public int method_3084() {
        return this.dataTracker.getByte(17);
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.method_4447()) {
            return false;
        }

        if (var1 instanceof ProjectileDamageSource) {
            for (int var3 = 0; var3 < 64; var3++) {
                if (this.teleportRandomly()) {
                    return true;
                }
            }

            return false;
        } else {
            if (var1.getAttacker() instanceof PlayerEntity) {
                this.method_3080(true);
            }

            return super.damage(var1, var2);
        }
    }

    public boolean isAngry() {
        return this.dataTracker.getByte(18) > 0;
    }

    public void method_3080(boolean var1) {
        this.dataTracker.setProperty(18, (byte)(var1 ? 1 : 0));
    }

    @Override
    public int method_4551(Entity var1) {
        return 7;
    }

    static {
        field_3919[Block.GRASS_BLOCK.id] = true;
        field_3919[Block.DIRT.id] = true;
        field_3919[Block.SAND_BLOCK.id] = true;
        field_3919[Block.GRAVEL_BLOCK.id] = true;
        field_3919[Block.YELLOW_FLOWER.id] = true;
        field_3919[Block.RED_FLOWER.id] = true;
        field_3919[Block.BROWN_MUSHROOM.id] = true;
        field_3919[Block.RED_MUSHROOM.id] = true;
        field_3919[Block.TNT.id] = true;
        field_3919[Block.CACTUS.id] = true;
        field_3919[Block.CLAY.id] = true;
        field_3919[Block.PUMPKIN.id] = true;
        field_3919[Block.MELON.id] = true;
        field_3919[Block.MYCELIUM.id] = true;
    }
}

