package net.minecraft.entity.living.mob.passive.animal;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class AnimalEntity extends PassiveEntity implements SpawnableEntity {
    private int inLoveTimer;
    private int breedingTicks;
    private PlayerEntity loveCausingPlayer;

    public AnimalEntity(World var1) {
        super(var1);
    }

    @Override
    protected void mobAiTick() {
        if (this.getBreedingAge() != 0) {
            this.inLoveTimer = 0;
        }

        super.mobAiTick();
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.getBreedingAge() != 0) {
            this.inLoveTimer = 0;
        }

        if (this.inLoveTimer > 0) {
            this.inLoveTimer--;
            String var1 = "heart";
            if (this.inLoveTimer % 10 == 0) {
                double var2 = this.random.nextGaussian() * 0.02;
                double var4 = this.random.nextGaussian() * 0.02;
                double var6 = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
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
            this.breedingTicks = 0;
        }
    }

    @Override
    protected void targetInSight(Entity var1, float var2) {
        if (var1 instanceof PlayerEntity) {
            if (var2 < 3.0F) {
                double var3 = var1.x - this.x;
                double var5 = var1.z - this.z;
                this.yaw = (float)(Math.atan2(var5, var3) * 180.0 / (float) Math.PI) - 90.0F;
                this.stoppedMoving = true;
            }

            PlayerEntity var7 = (PlayerEntity)var1;
            if (var7.getItemInHand() == null || !this.isBreedingItem(var7.getItemInHand())) {
                this.walkTarget = null;
            }
        } else if (var1 instanceof AnimalEntity) {
            AnimalEntity var8 = (AnimalEntity)var1;
            if (this.getBreedingAge() > 0 && var8.getBreedingAge() < 0) {
                if (var2 < 2.5) {
                    this.stoppedMoving = true;
                }
            } else if (this.inLoveTimer > 0 && var8.inLoveTimer > 0) {
                if (var8.walkTarget == null) {
                    var8.walkTarget = this;
                }

                if (var8.walkTarget == this && var2 < 3.5) {
                    var8.inLoveTimer++;
                    this.inLoveTimer++;
                    this.breedingTicks++;
                    if (this.breedingTicks % 4 == 0) {
                        this.world
                            .addParticle(
                                "heart",
                                this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                                this.y + 0.5 + this.random.nextFloat() * this.height,
                                this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                                0.0,
                                0.0,
                                0.0
                            );
                    }

                    if (this.breedingTicks == 60) {
                        this.breed((AnimalEntity)var1);
                    }
                } else {
                    this.breedingTicks = 0;
                }
            } else {
                this.breedingTicks = 0;
                this.walkTarget = null;
            }
        }
    }

    private void breed(AnimalEntity var1) {
        PassiveEntity var2 = this.makeChild(var1);
        if (var2 != null) {
            if (this.loveCausingPlayer == null && var1.getLoveCausingPlayer() != null) {
                this.loveCausingPlayer = var1.getLoveCausingPlayer();
            }

            if (this.loveCausingPlayer != null) {
                this.loveCausingPlayer.incrementStat(Stats.ANIMALS_BRED);
                if (this instanceof CowEntity) {
                    this.loveCausingPlayer.incrementStat(Achievements.BREED_COW);
                }
            }

            this.setBreedingAge(6000);
            var1.setBreedingAge(6000);
            this.inLoveTimer = 0;
            this.breedingTicks = 0;
            this.walkTarget = null;
            var1.walkTarget = null;
            var1.breedingTicks = 0;
            var1.inLoveTimer = 0;
            var2.setBreedingAge(-24000);
            var2.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);

            for (int var3 = 0; var3 < 7; var3++) {
                double var4 = this.random.nextGaussian() * 0.02;
                double var6 = this.random.nextGaussian() * 0.02;
                double var8 = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        "heart",
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + 0.5 + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        var4,
                        var6,
                        var8
                    );
            }

            this.world.addEntity(var2);
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        this.fastMovementCooldown = 60;
        if (!this.aiEnabled()) {
            EntityAttributeInstance var3 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
            if (var3.getModifier(FLEEING_SPEED_BONUS_UUID) == null) {
                var3.addModifier(FLEEING_SPEED_BONUS);
            }
        }

        this.walkTarget = null;
        this.inLoveTimer = 0;
        return super.takeDamage(var1, var2);
    }

    @Override
    public float getPathfindingFavor(BlockPos var1) {
        return this.world.getBlock(var1.down()) == Blocks.GRASS ? 10.0F : this.world.getBrightness(var1) - 0.5F;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("InLove", this.inLoveTimer);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.inLoveTimer = var1.getInt("InLove");
    }

    @Override
    protected Entity findTarget() {
        if (this.fastMovementCooldown > 0) {
            return null;
        }

        float var1 = 8.0F;
        if (this.inLoveTimer > 0) {
            List var2 = this.world.getEntitiesOfType(this.getClass(), this.shape.grown(var1, var1, var1));

            for (int var3 = 0; var3 < var2.size(); var3++) {
                AnimalEntity var4 = (AnimalEntity)var2.get(var3);
                if (var4 != this && var4.inLoveTimer > 0) {
                    return var4;
                }
            }
        } else if (this.getBreedingAge() == 0) {
            List var5 = this.world.getEntitiesOfType(PlayerEntity.class, this.shape.grown(var1, var1, var1));

            for (int var7 = 0; var7 < var5.size(); var7++) {
                PlayerEntity var9 = (PlayerEntity)var5.get(var7);
                if (var9.getItemInHand() != null && this.isBreedingItem(var9.getItemInHand())) {
                    return var9;
                }
            }
        } else if (this.getBreedingAge() > 0) {
            List var6 = this.world.getEntitiesOfType(this.getClass(), this.shape.grown(var1, var1, var1));

            for (int var8 = 0; var8 < var6.size(); var8++) {
                AnimalEntity var10 = (AnimalEntity)var6.get(var8);
                if (var10 != this && var10.getBreedingAge() < 0) {
                    return var10;
                }
            }
        }

        return null;
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.shape.minY);
        int var3 = MathHelper.floor(this.z);
        BlockPos var4 = new BlockPos(var1, var2, var3);
        return this.world.getBlock(var4.down()) == Blocks.GRASS && this.world.getActualLight(var4) > 8 && super.canSpawn();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected int getXpDrop(PlayerEntity var1) {
        return 1 + this.world.random.nextInt(3);
    }

    public boolean isBreedingItem(ItemStack var1) {
        return var1 == null ? false : var1.getItem() == Items.WHEAT;
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null) {
            if (this.isBreedingItem(var2) && this.getBreedingAge() == 0 && this.inLoveTimer <= 0) {
                if (!var1.abilities.creativeMode) {
                    var2.size--;
                    if (var2.size <= 0) {
                        var1.inventory.setItem(var1.inventory.selectedSlot, null);
                    }
                }

                this.lovePlayer(var1);
                return true;
            }

            if (this.isBaby() && this.isBreedingItem(var2)) {
                this.growUp((int)(-this.getBreedingAge() / 20 * 0.1F), true);
                return true;
            }
        }

        return super.interactMob(var1);
    }

    public void lovePlayer(PlayerEntity var1) {
        this.inLoveTimer = 600;
        this.loveCausingPlayer = var1;
        this.walkTarget = null;
        this.world.doEntityEvent(this, (byte)18);
    }

    public PlayerEntity getLoveCausingPlayer() {
        return this.loveCausingPlayer;
    }

    public boolean isInLove() {
        return this.inLoveTimer > 0;
    }

    public void resetLoveTicks() {
        this.inLoveTimer = 0;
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
    public void doEvent(byte var1) {
        if (var1 == 18) {
            for (int var2 = 0; var2 < 7; var2++) {
                double var3 = this.random.nextGaussian() * 0.02;
                double var5 = this.random.nextGaussian() * 0.02;
                double var7 = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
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
            super.doEvent(var1);
        }
    }
}

