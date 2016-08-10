package net.minecraft.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemEntity extends Entity {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DataAttribute<ItemStack> ITEM = SyncedData.registerSerializer(ItemEntity.class, DataSerializers.ITEM_STACK);
    private int age;
    private int pickUpDelay;
    private int health = 5;
    private String thrower;
    private String owner;
    public float bobOffset = (float)(Math.random() * Math.PI * 2.0);

    public ItemEntity(World world, double d, double e, double f) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.setPosition(d, e, f);
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F);
        this.velocityY = 0.2F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F);
    }

    public ItemEntity(World world, double d, double e, double f, ItemStack itemStack) {
        this(world, d, e, f);
        this.setItem(itemStack);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    public ItemEntity(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.setItem(ItemStack.EMPTY);
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(ITEM, ItemStack.EMPTY);
    }

    @Override
    public void tick() {
        if (this.getItem().isEmpty()) {
            this.remove();
        } else {
            super.tick();
            if (this.pickUpDelay > 0 && this.pickUpDelay != 32767) {
                this.pickUpDelay--;
            }

            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            double d = this.velocityX;
            double e = this.velocityY;
            double f = this.velocityZ;
            if (!this.isNoGravity()) {
                this.velocityY -= 0.04F;
            }

            if (!this.world.isClient) {
                this.noClip = this.pushAwayFrom(this.x, (this.getShape().minY + this.getShape().maxY) / 2.0, this.z);
            } else {
                this.noClip = false;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            boolean bl = (int)this.lastX != (int)this.x || (int)this.lastY != (int)this.y || (int)this.lastZ != (int)this.z;
            if (bl || this.ticks % 25 == 0) {
                if (this.world.getBlockState(new BlockPos(this)).getMaterial() == Material.LAVA) {
                    this.velocityY = 0.2F;
                    this.velocityX = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                    this.velocityZ = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                    this.playSound(SoundEvents.ENTITY_GENERIC_BURN, 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
                }

                if (!this.world.isClient) {
                    this.mergeWithNearbyItems();
                }
            }

            float g = 0.98F;
            if (this.onGround) {
                g = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .slipperiness
                    * 0.98F;
            }

            this.velocityX *= g;
            this.velocityY *= 0.98F;
            this.velocityZ *= g;
            if (this.onGround) {
                this.velocityY *= -0.5;
            }

            if (this.age != -32768) {
                this.age++;
            }

            this.checkWaterCollisions();
            if (!this.world.isClient) {
                double h = this.velocityX - d;
                double i = this.velocityY - e;
                double j = this.velocityZ - f;
                double k = h * h + i * i + j * j;
                if (k > 0.01) {
                    this.velocityDirty = true;
                }
            }

            if (!this.world.isClient && this.age >= 6000) {
                this.remove();
            }
        }
    }

    private void mergeWithNearbyItems() {
        for (ItemEntity itemEntity : this.world.getEntitiesOfType(ItemEntity.class, this.getShape().grown(0.5, 0.0, 0.5))) {
            this.mergeWith(itemEntity);
        }
    }

    private boolean mergeWith(ItemEntity itemEntity) {
        if (itemEntity == this) {
            return false;
        }

        if (itemEntity.isAlive() && this.isAlive()) {
            ItemStack itemStack = this.getItem();
            ItemStack itemStack2 = itemEntity.getItem();
            if (this.pickUpDelay == 32767 || itemEntity.pickUpDelay == 32767) {
                return false;
            }

            if (this.age != -32768 && itemEntity.age != -32768) {
                if (itemStack2.getItem() != itemStack.getItem()) {
                    return false;
                }

                if (itemStack2.hasNbt() ^ itemStack.hasNbt()) {
                    return false;
                }

                if (itemStack2.hasNbt() && !itemStack2.getNbt().equals(itemStack.getNbt())) {
                    return false;
                }

                if (itemStack2.getItem() == null) {
                    return false;
                }

                if (itemStack2.getItem().hasCustomData() && itemStack2.getMetadata() != itemStack.getMetadata()) {
                    return false;
                }

                if (itemStack2.getSize() < itemStack.getSize()) {
                    return itemEntity.mergeWith(this);
                }

                if (itemStack2.getSize() + itemStack.getSize() > itemStack2.getMaxSize()) {
                    return false;
                }

                itemStack2.increase(itemStack.getSize());
                itemEntity.pickUpDelay = Math.max(itemEntity.pickUpDelay, this.pickUpDelay);
                itemEntity.age = Math.min(itemEntity.age, this.age);
                itemEntity.setItem(itemStack2);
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
    protected void takeFireDamage(int i) {
        this.takeDamage(DamageSource.FIRE, i);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (!this.getItem().isEmpty() && this.getItem().getItem() == Items.NETHER_STAR && damageSource.isExplosive()) {
            return false;
        }

        this.markDamaged();
        this.health = (int)(this.health - f);
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix(ItemEntity.class, "Item"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putShort("Health", (short)this.health);
        nbtCompound.putShort("Age", (short)this.age);
        nbtCompound.putShort("PickupDelay", (short)this.pickUpDelay);
        if (this.getThrower() != null) {
            nbtCompound.putString("Thrower", this.thrower);
        }

        if (this.getOwner() != null) {
            nbtCompound.putString("Owner", this.owner);
        }

        if (!this.getItem().isEmpty()) {
            nbtCompound.put("Item", this.getItem().writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.health = nbtCompound.getShort("Health");
        this.age = nbtCompound.getShort("Age");
        if (nbtCompound.contains("PickupDelay")) {
            this.pickUpDelay = nbtCompound.getShort("PickupDelay");
        }

        if (nbtCompound.contains("Owner")) {
            this.owner = nbtCompound.getString("Owner");
        }

        if (nbtCompound.contains("Thrower")) {
            this.thrower = nbtCompound.getString("Thrower");
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("Item");
        this.setItem(new ItemStack(nbtCompound2));
        if (this.getItem().isEmpty()) {
            this.remove();
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (!this.world.isClient) {
            ItemStack itemStack = this.getItem();
            int i = itemStack.getSize();
            if (this.pickUpDelay == 0
                && (this.owner == null || 6000 - this.age <= 200 || this.owner.equals(playerEntity.getName()))
                && playerEntity.inventory.addItem(itemStack)) {
                if (itemStack.getItem() == Item.byBlock(Blocks.LOG)) {
                    playerEntity.incrementStat(Achievements.GET_LOG);
                }

                if (itemStack.getItem() == Item.byBlock(Blocks.LOG2)) {
                    playerEntity.incrementStat(Achievements.GET_LOG);
                }

                if (itemStack.getItem() == Items.LEATHER) {
                    playerEntity.incrementStat(Achievements.KILL_COW);
                }

                if (itemStack.getItem() == Items.DIAMOND) {
                    playerEntity.incrementStat(Achievements.GET_DIAMOND);
                }

                if (itemStack.getItem() == Items.BLAZE_ROD) {
                    playerEntity.incrementStat(Achievements.GET_BLAZE_ROD);
                }

                if (itemStack.getItem() == Items.DIAMOND && this.getThrower() != null) {
                    PlayerEntity playerEntity2 = this.world.getPlayer(this.getThrower());
                    if (playerEntity2 != null && playerEntity2 != playerEntity) {
                        playerEntity2.incrementStat(Achievements.GIVE_DIAMOND);
                    }
                }

                if (!this.isSilent()) {
                    this.world
                        .playSound(
                            null,
                            playerEntity.x,
                            playerEntity.y,
                            playerEntity.z,
                            SoundEvents.ENTITY_ITEM_PICKUP,
                            SoundCategory.PLAYERS,
                            0.2F,
                            ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F
                        );
                }

                playerEntity.sendPickup(this, i);
                if (itemStack.isEmpty()) {
                    this.remove();
                    itemStack.setSize(i);
                }

                playerEntity.incrementStat(Stats.itemPickedUp(itemStack.getItem()), i);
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

    @Nullable
    @Override
    public Entity changeDimension(int i) {
        Entity entity = super.changeDimension(i);
        if (!this.world.isClient && entity instanceof ItemEntity) {
            ((ItemEntity)entity).mergeWithNearbyItems();
        }

        return entity;
    }

    public ItemStack getItem() {
        return this.getSyncedData().get(ITEM);
    }

    public void setItem(ItemStack itemStack) {
        this.getSyncedData().set(ITEM, itemStack);
        this.getSyncedData().markDirty(ITEM);
    }

    public String getOwner() {
        return this.owner;
    }

    public void setOwner(String string) {
        this.owner = string;
    }

    public String getThrower() {
        return this.thrower;
    }

    public void setThrower(String string) {
        this.thrower = string;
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

    public void setPickUpDelay(int i) {
        this.pickUpDelay = i;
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

