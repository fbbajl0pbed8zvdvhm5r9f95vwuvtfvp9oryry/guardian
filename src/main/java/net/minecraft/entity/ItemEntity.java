package net.minecraft.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ItemEntity extends Entity {
    public ItemStack item;
    public int age = 0;
    public int pickUpDelay;
    private int health = 5;
    public float bobOffset = (float)(Math.random() * Math.PI * 2.0);

    public ItemEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        super(var1);
        this.setSize(0.25F, 0.25F);
        this.eyeHeight = this.height / 2.0F;
        this.setPosition(var2, var4, var6);
        this.item = var8;
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F);
        this.velocityY = 0.2F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    public ItemEntity(World var1) {
        super(var1);
        this.setSize(0.25F, 0.25F);
        this.eyeHeight = this.height / 2.0F;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.pickUpDelay > 0) {
            this.pickUpDelay--;
        }

        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY -= 0.04F;
        this.noClip = this.pushAwayFrom(this.x, (this.shape.minY + this.shape.maxY) / 2.0, this.z);
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        boolean var1 = (int)this.lastX != (int)this.x || (int)this.lastY != (int)this.y || (int)this.lastZ != (int)this.z;
        if (var1) {
            if (this.world.getMaterial(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)) == Material.LAVA) {
                this.velocityY = 0.2F;
                this.velocityX = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                this.velocityZ = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
                this.playSound("random.fizz", 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
            }

            if (!this.world.isMultiplayer) {
                this.mergeWithNearbyItems();
            }
        }

        float var2 = 0.98F;
        if (this.onGround) {
            var2 = 0.58800006F;
            int var3 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.shape.minY) - 1, MathHelper.floor(this.z));
            if (var3 > 0) {
                var2 = Block.BY_ID[var3].slipperiness * 0.98F;
            }
        }

        this.velocityX *= var2;
        this.velocityY *= 0.98F;
        this.velocityZ *= var2;
        if (this.onGround) {
            this.velocityY *= -0.5;
        }

        this.age++;
        if (!this.world.isMultiplayer && this.age >= 6000) {
            this.remove();
        }
    }

    private void mergeWithNearbyItems() {
        for (ItemEntity var2 : this.world.getEntitiesOfType(ItemEntity.class, this.shape.grown(0.5, 0.0, 0.5))) {
            this.mergeWith(var2);
        }
    }

    public boolean mergeWith(ItemEntity var1) {
        if (var1 == this) {
            return false;
        }

        if (var1.isAlive() && this.isAlive()) {
            if (var1.item.getItem() != this.item.getItem()) {
                return false;
            }

            if (var1.item.hasNbt() ^ this.item.hasNbt()) {
                return false;
            }

            if (var1.item.hasNbt() && !var1.item.getNbt().equals(this.item.getNbt())) {
                return false;
            }

            if (var1.item.getItem().hasCustomData() && var1.item.getMetadata() != this.item.getMetadata()) {
                return false;
            }

            if (var1.item.size < this.item.size) {
                return var1.mergeWith(this);
            }

            if (var1.item.size + this.item.size > var1.item.getMaxSize()) {
                return false;
            }

            var1.item.size = var1.item.size + this.item.size;
            var1.pickUpDelay = Math.max(var1.pickUpDelay, this.pickUpDelay);
            var1.age = Math.min(var1.age, this.age);
            this.remove();
            return true;
        } else {
            return false;
        }
    }

    public void resetAge() {
        this.age = 4800;
    }

    @Override
    public boolean checkWaterCollisions() {
        return this.world.applyLiquidDrag(this.shape, Material.WATER, this);
    }

    @Override
    protected void takeFireDamage(int var1) {
        this.takeDamage(DamageSource.FIRE, var1);
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        if (this.item != null && this.item.id == Item.NETHER_STAR.id && var1 == DamageSource.EXPLOSION_SCALED) {
            return false;
        }

        this.markDamaged();
        this.health -= var2;
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putShort("Health", (byte)this.health);
        var1.putShort("Age", (short)this.age);
        if (this.item != null) {
            var1.putCompound("Item", this.item.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.health = var1.getShort("Health") & 255;
        this.age = var1.getShort("Age");
        NbtCompound var2 = var1.getCompound("Item");
        this.item = ItemStack.fromNbt(var2);
        if (this.item == null) {
            this.remove();
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (!this.world.isMultiplayer) {
            int var2 = this.item.size;
            if (this.pickUpDelay == 0 && var1.inventory.addItem(this.item)) {
                if (this.item.id == Block.LOG.id) {
                    var1.incrementStat(Achievements.GET_LOG);
                }

                if (this.item.id == Item.LEATHER.id) {
                    var1.incrementStat(Achievements.KILL_COW);
                }

                if (this.item.id == Item.DIAMOND.id) {
                    var1.incrementStat(Achievements.GET_DIAMOND);
                }

                if (this.item.id == Item.BLAZE_ROD.id) {
                    var1.incrementStat(Achievements.GET_BLAZE_ROD);
                }

                this.playSound("random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                var1.sendPickup(this, var2);
                if (this.item.size <= 0) {
                    this.remove();
                }
            }
        }
    }

    @Override
    public String getName() {
        return I18n.translate("item." + this.item.getTranslationKey());
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Override
    public void changeDimension(int var1) {
        super.changeDimension(var1);
        if (!this.world.isMultiplayer) {
            this.mergeWithNearbyItems();
        }
    }
}

