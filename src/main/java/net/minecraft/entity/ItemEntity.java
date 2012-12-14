package net.minecraft.entity;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ItemEntity extends Entity {
    public ItemStack field_23087;
    public int age = 0;
    public int pickupDelay;
    private int health = 5;
    public float hoverHeight = (float)(Math.random() * Math.PI * 2.0);

    public ItemEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
        this.heightOffset = this.height / 2.0F;
        this.updatePosition(var2, var4, var6);
        this.field_23087 = var8;
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F);
        this.velocityY = 0.2F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F);
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    public ItemEntity(World var1) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
        this.heightOffset = this.height / 2.0F;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.pickupDelay > 0) {
            this.pickupDelay--;
        }

        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.velocityY -= 0.04F;
        this.noClip = this.pushOutOfBlocks(this.x, (this.boundingBox.minY + this.boundingBox.maxY) / 2.0, this.z);
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        boolean var1 = (int)this.prevX != (int)this.x || (int)this.prevY != (int)this.y || (int)this.prevZ != (int)this.z;
        if (var1) {
            if (this.world.getMaterial(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)) == Material.LAVA) {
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
            var2 = 0.58800006F;
            int var3 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.boundingBox.minY) - 1, MathHelper.floor(this.z));
            if (var3 > 0) {
                var2 = Block.BLOCKS[var3].slipperiness * 0.98F;
            }
        }

        this.velocityX *= var2;
        this.velocityY *= 0.98F;
        this.velocityZ *= var2;
        if (this.onGround) {
            this.velocityY *= -0.5;
        }

        this.age++;
        if (!this.world.isClient && this.age >= 6000) {
            this.remove();
        }
    }

    private void tryMerge() {
        for (ItemEntity var2 : this.world.getEntitiesInBox(ItemEntity.class, this.boundingBox.expand(0.5, 0.0, 0.5))) {
            this.tryMerge(var2);
        }
    }

    public boolean tryMerge(ItemEntity var1) {
        if (var1 == this) {
            return false;
        }

        if (var1.isAlive() && this.isAlive()) {
            if (var1.field_23087.getItem() != this.field_23087.getItem()) {
                return false;
            }

            if (var1.field_23087.hasNbt() ^ this.field_23087.hasNbt()) {
                return false;
            }

            if (var1.field_23087.hasNbt() && !var1.field_23087.getNbt().equals(this.field_23087.getNbt())) {
                return false;
            }

            if (var1.field_23087.getItem().isUnbreakable() && var1.field_23087.getData() != this.field_23087.getData()) {
                return false;
            }

            if (var1.field_23087.count < this.field_23087.count) {
                return var1.tryMerge(this);
            }

            if (var1.field_23087.count + this.field_23087.count > var1.field_23087.getMaxCount()) {
                return false;
            }

            var1.field_23087.count = var1.field_23087.count + this.field_23087.count;
            var1.pickupDelay = Math.max(var1.pickupDelay, this.pickupDelay);
            var1.age = Math.min(var1.age, this.age);
            this.remove();
            return true;
        } else {
            return false;
        }
    }

    public void method_3058() {
        this.age = 4800;
    }

    @Override
    public boolean updateWaterState() {
        return this.world.method_3610(this.boundingBox, Material.WATER, this);
    }

    @Override
    protected void burn(int var1) {
        this.damage(DamageSource.FIRE, var1);
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.method_4447()) {
            return false;
        }

        this.scheduleVelocityUpdate();
        this.health -= var2;
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("Health", (byte)this.health);
        var1.putShort("Age", (short)this.age);
        if (this.field_23087 != null) {
            var1.put("Item", this.field_23087.toNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.health = var1.getShort("Health") & 255;
        this.age = var1.getShort("Age");
        NbtCompound var2 = var1.getCompound("Item");
        this.field_23087 = ItemStack.fromNbt(var2);
        if (this.field_23087 == null) {
            this.remove();
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (!this.world.isClient) {
            int var2 = this.field_23087.count;
            if (this.pickupDelay == 0 && var1.inventory.insertStack(this.field_23087)) {
                if (this.field_23087.id == Block.LOG.id) {
                    var1.incrementStat(AchievementsAndCriterions.GETTING_WOOD);
                }

                if (this.field_23087.id == Item.LEATHER.id) {
                    var1.incrementStat(AchievementsAndCriterions.KILL_COW);
                }

                if (this.field_23087.id == Item.DIAMOND.id) {
                    var1.incrementStat(AchievementsAndCriterions.DIAMONDS);
                }

                if (this.field_23087.id == Item.BLAZE_ROD.id) {
                    var1.incrementStat(AchievementsAndCriterions.BLAZE_ROD);
                }

                this.playSound("random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                var1.method_3162(this, var2);
                if (this.field_23087.count <= 0) {
                    this.remove();
                }
            }
        }
    }

    @Override
    public String getTranslationKey() {
        return CommonI18n.translate("item." + this.field_23087.getTranslationKey());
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
}

