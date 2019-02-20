package net.minecraft.entity;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.tag.FluidTags;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

public class ItemEntity extends Entity {
    private static final DataAttribute<ItemStack> ITEM = SyncedData.registerSerializer(ItemEntity.class, DataSerializers.ITEM_STACK);
    private int age;
    private int pickUpDelay;
    private int health = 5;
    private UUID thrower;
    private UUID owner;
    public final float bobOffset = (float)(Math.random() * Math.PI * 2.0);

    public ItemEntity(EntityType<? extends ItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public ItemEntity(World world, double d, double e, double f) {
        this(EntityType.ITEM, world);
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
            if (this.isSubmergedIn(FluidTags.WATER)) {
                this.m_17168261();
            } else if (!this.isNoGravity()) {
                this.velocityY -= 0.04F;
            }

            if (this.world.isClient) {
                this.noClip = false;
            } else {
                this.noClip = !this.world.m_96742420(this);
                if (this.noClip) {
                    this.pushAwayFrom(this.x, (this.getShape().minY + this.getShape().maxY) / 2.0, this.z);
                }
            }

            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            boolean bl = (int)this.lastX != (int)this.x || (int)this.lastY != (int)this.y || (int)this.lastZ != (int)this.z;
            if (bl || this.ticks % 25 == 0) {
                if (this.world.getFluidState(new BlockPos(this)).is(FluidTags.LAVA)) {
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
                g = this.world.getBlockState(new BlockPos(this.x, this.getShape().minY - 1.0, this.z)).getBlock().getSlipperiness() * 0.98F;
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

            this.velocityDirty = this.velocityDirty | this.checkWaterState();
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

    private void m_17168261() {
        if (this.velocityY < 0.06F) {
            this.velocityY += 5.0E-4F;
        }

        this.velocityX *= 0.99F;
        this.velocityZ *= 0.99F;
    }

    private void mergeWithNearbyItems() {
        List<ItemEntity> list = this.world.m_64906942(ItemEntity.class, this.getShape().grown(0.5, 0.0, 0.5));
        if (!list.isEmpty()) {
            for (ItemEntity itemEntity : list) {
                this.mergeWith(itemEntity);
            }
        }
    }

    private boolean mergeWith(ItemEntity itemEntity) {
        if (itemEntity == this) {
            return false;
        }

        if (!itemEntity.isAlive() || !this.isAlive()) {
            return false;
        }

        if (this.pickUpDelay == 32767 || itemEntity.pickUpDelay == 32767) {
            return false;
        }

        if (this.age != -32768 && itemEntity.age != -32768) {
            ItemStack itemStack = this.getItem();
            if (itemStack.getSize() == itemStack.getMaxSize()) {
                return false;
            }

            ItemStack itemStack2 = itemEntity.getItem();
            if (itemStack2.getItem() != itemStack.getItem()) {
                return false;
            }

            if (itemStack2.getSize() + itemStack.getSize() > itemStack2.getMaxSize()) {
                return false;
            }

            if (itemStack2.hasNbt() ^ itemStack.hasNbt()) {
                return false;
            }

            if (itemStack2.hasNbt() && !itemStack2.getNbt().equals(itemStack.getNbt())) {
                return false;
            }

            if (itemStack2.getSize() < itemStack.getSize()) {
                m_89438877(this, itemStack, itemEntity, itemStack2);
            } else {
                m_89438877(itemEntity, itemStack2, this, itemStack);
            }

            return true;
        } else {
            return false;
        }
    }

    private static void m_89438877(ItemEntity itemEntity, ItemStack itemStack, ItemEntity itemEntity2, ItemStack itemStack2) {
        ItemStack itemStack3 = itemStack.copy();
        itemStack3.increase(itemStack2.getSize());
        itemEntity.setItem(itemStack3);
        itemEntity.pickUpDelay = Math.max(itemEntity.pickUpDelay, itemEntity2.pickUpDelay);
        itemEntity.age = Math.min(itemEntity.age, itemEntity2.age);
        itemEntity2.remove();
    }

    public void resetAge() {
        this.age = 4800;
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

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putShort("Health", (short)this.health);
        nbtCompound.putShort("Age", (short)this.age);
        nbtCompound.putShort("PickupDelay", (short)this.pickUpDelay);
        if (this.getThrower() != null) {
            nbtCompound.put("Thrower", NbtUtils.writeUuid(this.getThrower()));
        }

        if (this.getOwner() != null) {
            nbtCompound.put("Owner", NbtUtils.writeUuid(this.getOwner()));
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

        if (nbtCompound.contains("Owner", 10)) {
            this.owner = NbtUtils.readUuid(nbtCompound.getCompound("Owner"));
        }

        if (nbtCompound.contains("Thrower", 10)) {
            this.thrower = NbtUtils.readUuid(nbtCompound.getCompound("Thrower"));
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("Item");
        this.setItem(ItemStack.fromNbt(nbtCompound2));
        if (this.getItem().isEmpty()) {
            this.remove();
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (!this.world.isClient) {
            ItemStack itemStack = this.getItem();
            Item item = itemStack.getItem();
            int i = itemStack.getSize();
            if (this.pickUpDelay == 0
                && (this.owner == null || 6000 - this.age <= 200 || this.owner.equals(playerEntity.getUuid()))
                && playerEntity.inventory.addItem(itemStack)) {
                playerEntity.sendPickup(this, i);
                if (itemStack.isEmpty()) {
                    this.remove();
                    itemStack.setSize(i);
                }

                playerEntity.incrementStat(Stats.PICKED_UP.get(item), i);
            }
        }
    }

    @Override
    public Text getName() {
        Text text = this.getCustomName();
        return text != null ? text : new TranslatableText(this.getItem().getTranslationKey());
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Nullable
    @Override
    public Entity changeDimension(DimensionType dimensionType) {
        Entity entity = super.changeDimension(dimensionType);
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
    }

    @Nullable
    public UUID getOwner() {
        return this.owner;
    }

    public void setOwner(@Nullable UUID uUID) {
        this.owner = uUID;
    }

    @Nullable
    public UUID getThrower() {
        return this.thrower;
    }

    public void setThrower(@Nullable UUID uUID) {
        this.thrower = uUID;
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

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }
}

