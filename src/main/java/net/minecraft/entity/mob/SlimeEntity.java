package net.minecraft.entity.mob;

import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.level.LevelGeneratorType;

public class SlimeEntity extends MobEntity implements Monster {
    public float targetStretch;
    public float stretch;
    public float lastStretch;
    private int field_3939;

    public SlimeEntity(World var1) {
        super(var1);
        int var2 = 1 << this.random.nextInt(3);
        this.heightOffset = 0.0F;
        this.field_3939 = this.random.nextInt(20) + 10;
        this.setSize(var2);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)1));
    }

    protected void setSize(int var1) {
        this.dataTracker.setProperty(16, new Byte((byte)var1));
        this.setBounds(0.6F * var1, 0.6F * var1);
        this.updatePosition(this.x, this.y, this.z);
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(var1 * var1);
        this.setHealth(this.getMaxHealth());
        this.experiencePoints = var1;
    }

    public int getSize() {
        return this.dataTracker.getByte(16);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("Size", this.getSize() - 1);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        int var2 = var1.getInt("Size");
        if (var2 < 0) {
            var2 = 0;
        }

        this.setSize(var2 + 1);
    }

    protected String method_3090() {
        return "slime";
    }

    protected String getSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.world.difficulty == Difficulty.PEACEFUL && this.getSize() > 0) {
            this.removed = true;
        }

        this.stretch = this.stretch + (this.targetStretch - this.stretch) * 0.5F;
        this.lastStretch = this.stretch;
        boolean var1 = this.onGround;
        super.tick();
        if (this.onGround && !var1) {
            int var2 = this.getSize();

            for (int var3 = 0; var3 < var2 * 8; var3++) {
                float var4 = this.random.nextFloat() * (float) Math.PI * 2.0F;
                float var5 = this.random.nextFloat() * 0.5F + 0.5F;
                float var6 = MathHelper.sin(var4) * var2 * 0.5F * var5;
                float var7 = MathHelper.cos(var4) * var2 * 0.5F * var5;
                this.world.spawnParticle(this.method_3090(), this.x + var6, this.boundingBox.minY, this.z + var7, 0.0, 0.0, 0.0);
            }

            if (this.method_3097()) {
                this.playSound(this.getSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            }

            this.targetStretch = -0.5F;
        } else if (!this.onGround && var1) {
            this.targetStretch = 1.0F;
        }

        this.updateStretch();
        if (this.world.isClient) {
            int var8 = this.getSize();
            this.setBounds(0.6F * var8, 0.6F * var8);
        }
    }

    @Override
    protected void tickNewAi() {
        this.checkDespawn();
        PlayerEntity var1 = this.world.getClosestVisiblePlayer(this, 16.0);
        if (var1 != null) {
            this.lookAtEntity(var1, 10.0F, 20.0F);
        }

        if (this.onGround && this.field_3939-- <= 0) {
            this.field_3939 = this.getTicksUntilNextJump();
            if (var1 != null) {
                this.field_3939 /= 3;
            }

            this.jumping = true;
            if (this.makesJumpSound()) {
                this.playSound(this.getSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
            }

            this.sidewaysSpeed = 1.0F - this.random.nextFloat() * 2.0F;
            this.forwardSpeed = 1 * this.getSize();
        } else {
            this.jumping = false;
            if (this.onGround) {
                this.sidewaysSpeed = this.forwardSpeed = 0.0F;
            }
        }
    }

    protected void updateStretch() {
        this.targetStretch *= 0.6F;
    }

    protected int getTicksUntilNextJump() {
        return this.random.nextInt(20) + 10;
    }

    protected SlimeEntity method_3091() {
        return new SlimeEntity(this.world);
    }

    @Override
    public void remove() {
        int var1 = this.getSize();
        if (!this.world.isClient && var1 > 1 && this.getHealth() <= 0.0F) {
            int var2 = 2 + this.random.nextInt(3);

            for (int var3 = 0; var3 < var2; var3++) {
                float var4 = (var3 % 2 - 0.5F) * var1 / 4.0F;
                float var5 = (var3 / 2 - 0.5F) * var1 / 4.0F;
                SlimeEntity var6 = this.method_3091();
                var6.setSize(var1 / 2);
                var6.refreshPositionAndAngles(this.x + var4, this.y + 0.5, this.z + var5, this.random.nextFloat() * 360.0F, 0.0F);
                this.world.spawnEntity(var6);
            }
        }

        super.remove();
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (this.isBig()) {
            int var2 = this.getSize();
            if (this.canSee(var1) && this.squaredDistanceTo(var1) < 0.6 * var2 * (0.6 * var2) && var1.damage(DamageSource.mob(this), this.getDamageAmount())) {
                this.playSound("mob.attack", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }
        }
    }

    protected boolean isBig() {
        return this.getSize() > 1;
    }

    protected int getDamageAmount() {
        return this.getSize();
    }

    @Override
    protected String getHurtSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    protected String getDeathSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    protected Item getDefaultDrop() {
        return this.getSize() == 1 ? Items.SLIME_BALL : Item.byRawId(0);
    }

    @Override
    public boolean canSpawn() {
        Chunk var1 = this.world.getChunkFromPos(MathHelper.floor(this.x), MathHelper.floor(this.z));
        if (this.world.getLevelProperties().getGeneratorType() == LevelGeneratorType.FLAT && this.random.nextInt(4) != 1) {
            return false;
        }

        if (this.getSize() == 1 || this.world.difficulty != Difficulty.PEACEFUL) {
            Biome var2 = this.world.getBiome(MathHelper.floor(this.x), MathHelper.floor(this.z));
            if (var2 == Biome.SWAMPLAND
                && this.y > 50.0
                && this.y < 70.0
                && this.random.nextFloat() < 0.5F
                && this.random.nextFloat() < this.world.getMoonSize()
                && this.world.method_3720(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)) <= this.random.nextInt(8)) {
                return super.canSpawn();
            }

            if (this.random.nextInt(10) == 0 && var1.getRandom(987234911L).nextInt(10) == 0 && this.y < 40.0) {
                return super.canSpawn();
            }
        }

        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F * this.getSize();
    }

    @Override
    public int getLookPitchSpeed() {
        return 0;
    }

    protected boolean makesJumpSound() {
        return this.getSize() > 0;
    }

    protected boolean method_3097() {
        return this.getSize() > 2;
    }
}

