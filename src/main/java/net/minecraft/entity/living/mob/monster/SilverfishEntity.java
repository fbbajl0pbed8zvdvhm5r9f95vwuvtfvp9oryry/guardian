package net.minecraft.entity.living.mob.monster;

import net.minecraft.block.Block;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Directions;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SilverfishEntity extends MonsterEntity {
    private int delay;

    public SilverfishEntity(World var1) {
        super(var1);
        this.texture = "mob/silverfish.png";
        this.setSize(0.3F, 0.7F);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.6F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(1.0);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected Entity findTarget() {
        double var1 = 8.0;
        return this.world.getNearestPlayerToAttack(this, var1);
    }

    @Override
    protected String getAmbientSound() {
        return "mob.silverfish.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.silverfish.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.silverfish.kill";
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        if (this.delay <= 0 && (var1 instanceof EntityDamageSource || var1 == DamageSource.MAGIC)) {
            this.delay = 20;
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    protected void targetInSight(Entity var1, float var2) {
        if (this.attackTimer <= 0 && var2 < 1.2F && var1.shape.maxY > this.shape.minY && var1.shape.minY < this.shape.maxY) {
            this.attackTimer = 20;
            this.tryDamage(var1);
        }
    }

    @Override
    protected void playStepSound(int var1, int var2, int var3, int var4) {
        this.playSound("mob.silverfish.step", 0.15F, 1.0F);
    }

    @Override
    protected int getDropItem() {
        return 0;
    }

    @Override
    public void tick() {
        this.bodyYaw = this.yaw;
        super.tick();
    }

    @Override
    protected void aiTick() {
        super.aiTick();
        if (!this.world.isMultiplayer) {
            if (this.delay > 0) {
                this.delay--;
                if (this.delay == 0) {
                    int var1 = MathHelper.floor(this.x);
                    int var2 = MathHelper.floor(this.y);
                    int var3 = MathHelper.floor(this.z);
                    boolean var4 = false;

                    for (byte var5 = 0; !var4 && var5 <= 5 && var5 >= -5; var5 = (byte)(var5 <= 0 ? 1 - var5 : 0 - var5)) {
                        for (byte var6 = 0; !var4 && var6 <= 10 && var6 >= -10; var6 = (byte)(var6 <= 0 ? 1 - var6 : 0 - var6)) {
                            for (byte var7 = 0; !var4 && var7 <= 10 && var7 >= -10; var7 = (byte)(var7 <= 0 ? 1 - var7 : 0 - var7)) {
                                int var8 = this.world.getBlock(var1 + var6, var2 + var5, var3 + var7);
                                if (var8 == Block.MONSTER_EGG.id) {
                                    if (!this.world.getGameRules().getBoolean("mobGriefing")) {
                                        int var9 = this.world.getBlockMetadata(var1 + var6, var2 + var5, var3 + var7);
                                        Block var10 = Block.STONE;
                                        if (var9 == 1) {
                                            var10 = Block.COBBLESTONE;
                                        }

                                        if (var9 == 2) {
                                            var10 = Block.STONE_BRICKS;
                                        }

                                        this.world.setBlockWithMetadata(var1 + var6, var2 + var5, var3 + var7, var10.id, 0, 3);
                                    } else {
                                        this.world.breakBlock(var1 + var6, var2 + var5, var3 + var7, false);
                                    }

                                    Block.MONSTER_EGG.onBroken(this.world, var1 + var6, var2 + var5, var3 + var7, 0);
                                    if (this.random.nextBoolean()) {
                                        var4 = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (this.walkTarget == null && !this.hasPath()) {
                int var11 = MathHelper.floor(this.x);
                int var12 = MathHelper.floor(this.y + 0.5);
                int var13 = MathHelper.floor(this.z);
                int var14 = this.random.nextInt(6);
                int var15 = this.world.getBlock(var11 + Directions.X_OFFSET[var14], var12 + Directions.Y_OFFSET[var14], var13 + Directions.Z_OFFSET[var14]);
                if (InfestedBlock.canBeInfested(var15)) {
                    this.world
                        .setBlockWithMetadata(
                            var11 + Directions.X_OFFSET[var14],
                            var12 + Directions.Y_OFFSET[var14],
                            var13 + Directions.Z_OFFSET[var14],
                            Block.MONSTER_EGG.id,
                            InfestedBlock.getVariant(var15),
                            3
                        );
                    this.animateSpawn();
                    this.remove();
                } else {
                    this.updateWanderingPath();
                }
            } else if (this.walkTarget != null && !this.hasPath()) {
                this.walkTarget = null;
            }
        }
    }

    @Override
    public float getPathfindingFavor(int var1, int var2, int var3) {
        return this.world.getBlock(var1, var2 - 1, var3) == Block.STONE.id ? 10.0F : super.getPathfindingFavor(var1, var2, var3);
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        if (super.canSpawn()) {
            PlayerEntity var1 = this.world.getNearestPlayer(this, 5.0);
            return var1 == null;
        } else {
            return false;
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }
}

