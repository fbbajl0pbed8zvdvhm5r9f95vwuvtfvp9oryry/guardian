package net.minecraft.entity.passive;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCategoryProvider;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class AnimalEntity extends PassiveEntity implements EntityCategoryProvider {
    private int loveTicks;
    private int field_3697;
    private PlayerEntity lovingPlayer;

    public AnimalEntity(World var1) {
        super(var1);
    }

    @Override
    protected void method_2634() {
        if (this.age() != 0) {
            this.loveTicks = 0;
        }

        super.method_2634();
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.age() != 0) {
            this.loveTicks = 0;
        }

        if (this.loveTicks > 0) {
            this.loveTicks--;
            String var1 = "heart";
            if (this.loveTicks % 10 == 0) {
                double var2 = this.random.nextGaussian() * 0.02;
                double var4 = this.random.nextGaussian() * 0.02;
                double var6 = this.random.nextGaussian() * 0.02;
                this.world
                    .spawnParticle(
                        var1,
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + 0.5 + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        var2,
                        var4,
                        var6
                    );
            }
        } else {
            this.field_3697 = 0;
        }
    }

    @Override
    protected void method_2685(Entity var1, float var2) {
        if (var1 instanceof PlayerEntity) {
            if (var2 < 3.0F) {
                double var3 = var1.x - this.x;
                double var5 = var1.z - this.z;
                this.yaw = (float)(Math.atan2(var5, var3) * 180.0 / (float) Math.PI) - 90.0F;
                this.field_3416 = true;
            }

            PlayerEntity var7 = (PlayerEntity)var1;
            if (var7.getMainHandStack() == null || !this.isBreedingItem(var7.getMainHandStack())) {
                this.field_3415 = null;
            }
        } else if (var1 instanceof AnimalEntity) {
            AnimalEntity var8 = (AnimalEntity)var1;
            if (this.age() > 0 && var8.age() < 0) {
                if (var2 < 2.5) {
                    this.field_3416 = true;
                }
            } else if (this.loveTicks > 0 && var8.loveTicks > 0) {
                if (var8.field_3415 == null) {
                    var8.field_3415 = this;
                }

                if (var8.field_3415 == this && var2 < 3.5) {
                    var8.loveTicks++;
                    this.loveTicks++;
                    this.field_3697++;
                    if (this.field_3697 % 4 == 0) {
                        this.world
                            .spawnParticle(
                                "heart",
                                this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                                this.y + 0.5 + this.random.nextFloat() * this.height,
                                this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                                0.0,
                                0.0,
                                0.0
                            );
                    }

                    if (this.field_3697 == 60) {
                        this.method_2854((AnimalEntity)var1);
                    }
                } else {
                    this.field_3697 = 0;
                }
            } else {
                this.field_3697 = 0;
                this.field_3415 = null;
            }
        }
    }

    private void method_2854(AnimalEntity var1) {
        PassiveEntity var2 = this.breed(var1);
        if (var2 != null) {
            if (this.lovingPlayer == null && var1.getLovingPlayer() != null) {
                this.lovingPlayer = var1.getLovingPlayer();
            }

            if (this.lovingPlayer != null) {
                this.lovingPlayer.incrementStat(Stats.ANIMALS_BRED);
                if (this instanceof CowEntity) {
                    this.lovingPlayer.incrementStat(AchievementsAndCriterions.BREED_COW);
                }
            }

            this.setAge(6000);
            var1.setAge(6000);
            this.loveTicks = 0;
            this.field_3697 = 0;
            this.field_3415 = null;
            var1.field_3415 = null;
            var1.field_3697 = 0;
            var1.loveTicks = 0;
            var2.setAge(-24000);
            var2.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);

            for (int var3 = 0; var3 < 7; var3++) {
                double var4 = this.random.nextGaussian() * 0.02;
                double var6 = this.random.nextGaussian() * 0.02;
                double var8 = this.random.nextGaussian() * 0.02;
                this.world
                    .spawnParticle(
                        "heart",
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + 0.5 + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        var4,
                        var6,
                        var8
                    );
            }

            this.world.spawnEntity(var2);
        }
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        this.field_3417 = 60;
        if (!this.method_2608()) {
            EntityAttributeInstance var3 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            if (var3.getByUuid(FLEEING_SPEED_BONUS_ID) == null) {
                var3.addModifier(FLEEING_SPEED_MODIFIER);
            }
        }

        this.field_3415 = null;
        this.loveTicks = 0;
        return super.damage(var1, var2);
    }

    @Override
    public float method_2683(int var1, int var2, int var3) {
        return this.world.getBlock(var1, var2 - 1, var3) == Blocks.GRASS ? 10.0F : this.world.method_3780(var1, var2, var3) - 0.5F;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("InLove", this.loveTicks);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.loveTicks = var1.getInt("InLove");
    }

    @Override
    protected Entity method_2689() {
        if (this.field_3417 > 0) {
            return null;
        }

        float var1 = 8.0F;
        if (this.loveTicks > 0) {
            List var2 = this.world.getEntitiesInBox(this.getClass(), this.boundingBox.expand(var1, var1, var1));

            for (int var3 = 0; var3 < var2.size(); var3++) {
                AnimalEntity var4 = (AnimalEntity)var2.get(var3);
                if (var4 != this && var4.loveTicks > 0) {
                    return var4;
                }
            }
        } else if (this.age() == 0) {
            List var5 = this.world.getEntitiesInBox(PlayerEntity.class, this.boundingBox.expand(var1, var1, var1));

            for (int var7 = 0; var7 < var5.size(); var7++) {
                PlayerEntity var9 = (PlayerEntity)var5.get(var7);
                if (var9.getMainHandStack() != null && this.isBreedingItem(var9.getMainHandStack())) {
                    return var9;
                }
            }
        } else if (this.age() > 0) {
            List var6 = this.world.getEntitiesInBox(this.getClass(), this.boundingBox.expand(var1, var1, var1));

            for (int var8 = 0; var8 < var6.size(); var8++) {
                AnimalEntity var10 = (AnimalEntity)var6.get(var8);
                if (var10 != this && var10.age() < 0) {
                    return var10;
                }
            }
        }

        return null;
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.boundingBox.minY);
        int var3 = MathHelper.floor(this.z);
        return this.world.getBlock(var1, var2 - 1, var3) == Blocks.GRASS && this.world.method_3718(var1, var2, var3) > 8 && super.canSpawn();
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 120;
    }

    @Override
    protected boolean canImmediatelyDespawn() {
        return false;
    }

    @Override
    protected int getXpToDrop(PlayerEntity var1) {
        return 1 + this.world.random.nextInt(3);
    }

    public boolean isBreedingItem(ItemStack var1) {
        return var1.getItem() == Items.WHEAT;
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && this.isBreedingItem(var2) && this.age() == 0 && this.loveTicks <= 0) {
            if (!var1.abilities.creativeMode) {
                var2.count--;
                if (var2.count <= 0) {
                    var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                }
            }

            this.lovePlayer(var1);
            return true;
        } else {
            return super.method_2537(var1);
        }
    }

    public void lovePlayer(PlayerEntity var1) {
        this.loveTicks = 600;
        this.lovingPlayer = var1;
        this.field_3415 = null;
        this.world.sendEntityStatus(this, (byte)18);
    }

    public PlayerEntity getLovingPlayer() {
        return this.lovingPlayer;
    }

    public boolean isInLove() {
        return this.loveTicks > 0;
    }

    public void resetLoveTicks() {
        this.loveTicks = 0;
    }

    public boolean canBreedWith(AnimalEntity var1) {
        if (var1 == this) {
            return false;
        } else {
            return var1.getClass() != this.getClass() ? false : this.isInLove() && var1.isInLove();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 18) {
            for (int var2 = 0; var2 < 7; var2++) {
                double var3 = this.random.nextGaussian() * 0.02;
                double var5 = this.random.nextGaussian() * 0.02;
                double var7 = this.random.nextGaussian() * 0.02;
                this.world
                    .spawnParticle(
                        "heart",
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + 0.5 + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        var3,
                        var5,
                        var7
                    );
            }
        } else {
            super.handleStatus(var1);
        }
    }
}

