package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemEntity extends Entity {
    private static final Logger LOGGER = LogManager.getLogger();
    private int age;
    private int pickUpDelay;
    private int health = 5;
    private String thrower;
    private String owner;
    public float bobOffset = (float)(Math.random() * Math.PI * 2.0);

    public ItemEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.setSize(0.25F, 0.25F);
        this.setPosition(var2, var4, var6);
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F);
        this.velocityY = 0.2F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F);
    }

    public ItemEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        this(var1, var2, var4, var6);
        this.setItem(var8);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    public ItemEntity(World var1) {
        super(var1);
        this.setSize(0.25F, 0.25F);
        this.setItem(new ItemStack(Blocks.AIR, 0));
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().add(10, 5);
    }

    @Override
    public void tick() {
        if (this.getItem() == null) {
            this.remove();
        } else {
            super.tick();
            if (this.pickUpDelay > 0 && this.pickUpDelay != 32767) {
                this.pickUpDelay--;
            }

            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            this.velocityY -= 0.04F;
            this.noClip = this.pushAwayFrom(this.x, (this.getShape().minY + this.getShape().maxY) / 2.0, this.z);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            boolean var1 = (int)this.lastX != (int)this.x || (int)this.lastY != (int)this.y || (int)this.lastZ != (int)this.z;
            if (var1 || this.ticks % 25 == 0) {
                if (this.world.getBlockState(new BlockPos(this)).getBlock().getMaterial() == Material.LAVA) {
                    this.velocityY = 0.2F;
                    this.velocityX = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                    this.velocityZ = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                    this.playSound("random.fizz", 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
                }

                if (!this.world.isClient) {
                    this.mergeWithNearbyItems();
                }
            }

            float var2 = 0.98F;
            if (this.onGround) {
                var2 = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .slipperiness
                    * 0.98F;
            }

            this.velocityX *= var2;
            this.velocityY *= 0.98F;
            this.velocityZ *= var2;
            if (this.onGround) {
                this.velocityY *= -0.5;
            }

            if (this.age != -32768) {
                this.age++;
            }

            this.checkWaterCollisions();
            if (!this.world.isClient && this.age >= 6000) {
                this.remove();
            }
        }
    }

    private void mergeWithNearbyItems() {
        for (ItemEntity var2 : this.world.getEntitiesOfType(ItemEntity.class, this.getShape().grown(0.5, 0.0, 0.5))) {
            this.mergeWith(var2);
        }
    }

    private boolean mergeWith(ItemEntity var1) {
        if (var1 == this) {
            return false;
        }

        if (var1.isAlive() && this.isAlive()) {
            ItemStack var2 = this.getItem();
            ItemStack var3 = var1.getItem();
            if (this.pickUpDelay == 32767 || var1.pickUpDelay == 32767) {
                return false;
            }

            if (this.age != -32768 && var1.age != -32768) {
                if (var3.getItem() != var2.getItem()) {
                    return false;
                }

                if (var3.hasNbt() ^ var2.hasNbt()) {
                    return false;
                }

                if (var3.hasNbt() && !var3.getNbt().equals(var2.getNbt())) {
                    return false;
                }

                if (var3.getItem() == null) {
                    return false;
                }

                if (var3.getItem().hasCustomData() && var3.getMetadata() != var2.getMetadata()) {
                    return false;
                }

                if (var3.size < var2.size) {
                    return var1.mergeWith(this);
                }

                if (var3.size + var2.size > var3.getMaxSize()) {
                    return false;
                }

                var3.size = var3.size + var2.size;
                var1.pickUpDelay = Math.max(var1.pickUpDelay, this.pickUpDelay);
                var1.age = Math.min(var1.age, this.age);
                var1.setItem(var3);
                this.remove();
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void resetAge() {
        this.age = 4800;
    }

    @Override
    public boolean checkWaterCollisions() {
        if (this.world.applyLiquidDrag(this.getShape(), Material.WATER, this)) {
            if (!this.inWater && !this.firstTick) {
                this.doSplashEffect();
            }

            this.inWater = true;
        } else {
            this.inWater = false;
        }

        return this.inWater;
    }

    @Override
    protected void takeFireDamage(int var1) {
        this.takeDamage(DamageSource.FIRE, var1);
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (this.getItem() != null && this.getItem().getItem() == Items.NETHER_STAR && var1.isExplosive()) {
            return false;
        }

        this.markDamaged();
        this.health = (int)(this.health - var2);
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putShort("Health", (byte)this.health);
        var1.putShort("Age", (short)this.age);
        var1.putShort("PickupDelay", (short)this.pickUpDelay);
        if (this.getThrower() != null) {
            var1.putString("Thrower", this.thrower);
        }

        if (this.getOwner() != null) {
            var1.putString("Owner", this.owner);
        }

        if (this.getItem() != null) {
            var1.put("Item", this.getItem().writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.health = var1.getShort("Health") & 255;
        this.age = var1.getShort("Age");
        if (var1.contains("PickupDelay")) {
            this.pickUpDelay = var1.getShort("PickupDelay");
        }

        if (var1.contains("Owner")) {
            this.owner = var1.getString("Owner");
        }

        if (var1.contains("Thrower")) {
            this.thrower = var1.getString("Thrower");
        }

        NbtCompound var2 = var1.getCompound("Item");
        this.setItem(ItemStack.fromNbt(var2));
        if (this.getItem() == null) {
            this.remove();
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (!this.world.isClient) {
            ItemStack var2 = this.getItem();
            int var3 = var2.size;
            if (this.pickUpDelay == 0 && (this.owner == null || 6000 - this.age <= 200 || this.owner.equals(var1.getName())) && var1.inventory.addItem(var2)) {
                if (var2.getItem() == Item.byBlock(Blocks.LOG)) {
                    var1.incrementStat(Achievements.GET_LOG);
                }

                if (var2.getItem() == Item.byBlock(Blocks.LOG2)) {
                    var1.incrementStat(Achievements.GET_LOG);
                }

                if (var2.getItem() == Items.LEATHER) {
                    var1.incrementStat(Achievements.KILL_COW);
                }

                if (var2.getItem() == Items.DIAMOND) {
                    var1.incrementStat(Achievements.GET_DIAMOND);
                }

                if (var2.getItem() == Items.BLAZE_ROD) {
                    var1.incrementStat(Achievements.GET_BLAZE_ROD);
                }

                if (var2.getItem() == Items.DIAMOND && this.getThrower() != null) {
                    PlayerEntity var4 = this.world.getPlayer(this.getThrower());
                    if (var4 != null && var4 != var1) {
                        var4.incrementStat(Achievements.GIVE_DIAMOND);
                    }
                }

                if (!this.isSilent()) {
                    this.world.playSound((Entity)var1, "random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                }

                var1.sendPickup(this, var3);
                if (var2.size <= 0) {
                    this.remove();
                }
            }
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.getCustomName() : I18n.translate("item." + this.getItem().getTranslationKey());
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Override
    public void changeDimension(int var1) {
        super.changeDimension(var1);
        if (!this.world.isClient) {
            this.mergeWithNearbyItems();
        }
    }

    public ItemStack getItem() {
        ItemStack var1 = this.getSyncedData().getItem(10);
        if (var1 == null) {
            if (this.world != null) {
                LOGGER.error("Item entity " + this.getNetworkId() + " has no item?!");
            }

            return new ItemStack(Blocks.STONE);
        } else {
            return var1;
        }
    }

    public void setItem(ItemStack var1) {
        this.getSyncedData().update(10, var1);
        this.getSyncedData().markDirty(10);
    }

    public String getOwner() {
        return this.owner;
    }

    public void setOwner(String var1) {
        this.owner = var1;
    }

    public String getThrower() {
        return this.thrower;
    }

    public void setThrower(String var1) {
        this.thrower = var1;
    }

    @Environment(EnvType.CLIENT)
    public int getAge() {
        return this.age;
    }

    public void setDefaultPickUpDelay() {
        this.pickUpDelay = 10;
    }

    public void setNoPickUpDelay() {
        this.pickUpDelay = 0;
    }

    public void setNeverPickUp() {
        this.pickUpDelay = 32767;
    }

    public void setPickUpDelay(int var1) {
        this.pickUpDelay = var1;
    }

    public boolean hasPickUpDelay() {
        return this.pickUpDelay > 0;
    }

    public void setNeverDespawn() {
        this.age = -6000;
    }

    public void makeFakeItem() {
        this.setNeverPickUp();
        this.age = 5999;
    }
}

