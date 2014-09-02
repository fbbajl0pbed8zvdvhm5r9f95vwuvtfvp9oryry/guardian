package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemEntity extends Entity {
    private static final Logger LOGGER = LogManager.getLogger();
    private int age;
    private int pickupDelay;
    private int health = 5;
    private String thrower;
    private String owner;
    public float hoverHeight = (float)(Math.random() * Math.PI * 2.0);

    public ItemEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
        this.updatePosition(var2, var4, var6);
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F);
        this.velocityY = 0.2F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F);
    }

    public ItemEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        this(var1, var2, var4, var6);
        this.setItemStack(var8);
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    public ItemEntity(World var1) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
        this.setItemStack(new ItemStack(Blocks.AIR, 0));
    }

    @Override
    protected void initDataTracker() {
        this.getDataTracker().addEntry(10, 5);
    }

    @Override
    public void tick() {
        if (this.getItemStack() == null) {
            this.remove();
        } else {
            super.tick();
            if (this.pickupDelay > 0 && this.pickupDelay != 32767) {
                this.pickupDelay--;
            }

            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.velocityY -= 0.04F;
            this.noClip = this.pushOutOfBlocks(this.x, (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.z);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            boolean var1 = (int)this.prevX != (int)this.x || (int)this.prevY != (int)this.y || (int)this.prevZ != (int)this.z;
            if (var1 || this.ticksAlive % 25 == 0) {
                if (this.world.getBlockState(new BlockPos(this)).getBlock().getMaterial() == Material.LAVA) {
                    this.velocityY = 0.2F;
                    this.velocityX = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                    this.velocityZ = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                    this.playSound("random.fizz", 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
                }

                if (!this.world.isClient) {
                    this.tryMerge();
                }
            }

            float var2 = 0.98F;
            if (this.onGround) {
                var2 = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getBoundingBox().minY) - 1, MathHelper.floor(this.z)))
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

            this.updateWaterState();
            if (!this.world.isClient && this.age >= 6000) {
                this.remove();
            }
        }
    }

    private void tryMerge() {
        for (ItemEntity var2 : this.world.getEntitiesInBox(ItemEntity.class, this.getBoundingBox().expand(0.5, 0.0, 0.5))) {
            this.tryMerge(var2);
        }
    }

    private boolean tryMerge(ItemEntity var1) {
        if (var1 == this) {
            return false;
        }

        if (var1.isAlive() && this.isAlive()) {
            ItemStack var2 = this.getItemStack();
            ItemStack var3 = var1.getItemStack();
            if (this.pickupDelay == 32767 || var1.pickupDelay == 32767) {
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

                if (var3.getItem().isUnbreakable() && var3.getData() != var2.getData()) {
                    return false;
                }

                if (var3.count < var2.count) {
                    return var1.tryMerge(this);
                }

                if (var3.count + var2.count > var3.getMaxCount()) {
                    return false;
                }

                var3.count = var3.count + var2.count;
                var1.pickupDelay = Math.max(var1.pickupDelay, this.pickupDelay);
                var1.age = Math.min(var1.age, this.age);
                var1.setItemStack(var3);
                this.remove();
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void method_3058() {
        this.age = 4800;
    }

    @Override
    public boolean updateWaterState() {
        if (this.world.method_3610(this.getBoundingBox(), Material.WATER, this)) {
            if (!this.touchingWater && !this.firstUpdate) {
                this.onSwimmingStart();
            }

            this.touchingWater = true;
        } else {
            this.touchingWater = false;
        }

        return this.touchingWater;
    }

    @Override
    protected void burn(int var1) {
        this.damage(DamageSource.FIRE, var1);
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (this.getItemStack() != null && this.getItemStack().getItem() == Items.NETHER_STAR && var1.isExplosive()) {
            return false;
        }

        this.scheduleVelocityUpdate();
        this.health = (int)(this.health - var2);
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("Health", (byte)this.health);
        var1.putShort("Age", (short)this.age);
        var1.putShort("PickupDelay", (short)this.pickupDelay);
        if (this.getThrower() != null) {
            var1.putString("Thrower", this.thrower);
        }

        if (this.getOwner() != null) {
            var1.putString("Owner", this.owner);
        }

        if (this.getItemStack() != null) {
            var1.put("Item", this.getItemStack().toNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.health = var1.getShort("Health") & 255;
        this.age = var1.getShort("Age");
        if (var1.contains("PickupDelay")) {
            this.pickupDelay = var1.getShort("PickupDelay");
        }

        if (var1.contains("Owner")) {
            this.owner = var1.getString("Owner");
        }

        if (var1.contains("Thrower")) {
            this.thrower = var1.getString("Thrower");
        }

        NbtCompound var2 = var1.getCompound("Item");
        this.setItemStack(ItemStack.fromNbt(var2));
        if (this.getItemStack() == null) {
            this.remove();
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (!this.world.isClient) {
            ItemStack var2 = this.getItemStack();
            int var3 = var2.count;
            if (this.pickupDelay == 0
                && (this.owner == null || 6000 - this.age <= 200 || this.owner.equals(var1.getTranslationKey()))
                && var1.inventory.insertStack(var2)) {
                if (var2.getItem() == Item.fromBlock(Blocks.LOG)) {
                    var1.incrementStat(AchievementsAndCriterions.GETTING_WOOD);
                }

                if (var2.getItem() == Item.fromBlock(Blocks.LOG2)) {
                    var1.incrementStat(AchievementsAndCriterions.GETTING_WOOD);
                }

                if (var2.getItem() == Items.LEATHER) {
                    var1.incrementStat(AchievementsAndCriterions.KILL_COW);
                }

                if (var2.getItem() == Items.DIAMOND) {
                    var1.incrementStat(AchievementsAndCriterions.DIAMONDS);
                }

                if (var2.getItem() == Items.BLAZE_ROD) {
                    var1.incrementStat(AchievementsAndCriterions.BLAZE_ROD);
                }

                if (var2.getItem() == Items.DIAMOND && this.getThrower() != null) {
                    PlayerEntity var4 = this.world.getPlayerByName(this.getThrower());
                    if (var4 != null && var4 != var1) {
                        var4.incrementStat(AchievementsAndCriterions.DIAMONDS_TO_YOU);
                    }
                }

                if (!this.isSilent()) {
                    this.world.playSound((Entity)var1, "random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                }

                var1.sendPickup(this, var3);
                if (var2.count <= 0) {
                    this.remove();
                }
            }
        }
    }

    @Override
    public String getTranslationKey() {
        return this.hasCustomName() ? this.getCustomName() : CommonI18n.translate("item." + this.getItemStack().getTranslationKey());
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public void teleportToDimension(int var1) {
        super.teleportToDimension(var1);
        if (!this.world.isClient) {
            this.tryMerge();
        }
    }

    public ItemStack getItemStack() {
        ItemStack var1 = this.getDataTracker().getStack(10);
        if (var1 == null) {
            if (this.world != null) {
                LOGGER.error("Item entity " + this.getEntityId() + " has no item?!");
            }

            return new ItemStack(Blocks.STONE);
        } else {
            return var1;
        }
    }

    public void setItemStack(ItemStack var1) {
        this.getDataTracker().setProperty(10, var1);
        this.getDataTracker().markDirty(10);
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

    public void setToDefaultPickupDelay() {
        this.pickupDelay = 10;
    }

    public void resetPickupDelay() {
        this.pickupDelay = 0;
    }

    public void setPickupDelayInfinite() {
        this.pickupDelay = 32767;
    }

    public void setPickupDelay(int var1) {
        this.pickupDelay = var1;
    }

    public boolean cannotPickup() {
        return this.pickupDelay > 0;
    }

    public void setCovetedItem() {
        this.age = -6000;
    }

    public void setDespawnImmediately() {
        this.setPickupDelayInfinite();
        this.age = 5999;
    }
}

