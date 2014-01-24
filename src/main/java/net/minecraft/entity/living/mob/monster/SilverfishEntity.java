package net.minecraft.entity.living.mob.monster;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.ImmutablePair;

public class SilverfishEntity extends MonsterEntity {
    private int delay;

    public SilverfishEntity(World var1) {
        super(var1);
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
        if (this.isInvulnerable(var1)) {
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
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.silverfish.step", 0.15F, 1.0F);
    }

    @Override
    protected Item getDropItem() {
        return Item.byId(0);
    }

    @Override
    public void tick() {
        this.bodyYaw = this.yaw;
        super.tick();
    }

    @Override
    protected void aiTick() {
        super.aiTick();
        if (!this.world.isClient) {
            if (this.delay > 0) {
                this.delay--;
                if (this.delay == 0) {
                    BlockPos var1 = new BlockPos(this);
                    boolean var2 = false;

                    for (byte var3 = 0; !var2 && var3 <= 5 && var3 >= -5; var3 = (byte)(var3 <= 0 ? 1 - var3 : 0 - var3)) {
                        for (byte var4 = 0; !var2 && var4 <= 10 && var4 >= -10; var4 = (byte)(var4 <= 0 ? 1 - var4 : 0 - var4)) {
                            for (byte var5 = 0; !var2 && var5 <= 10 && var5 >= -10; var5 = (byte)(var5 <= 0 ? 1 - var5 : 0 - var5)) {
                                BlockPos var6 = var1.add(var4, var3, var5);
                                if (this.world.getBlock(var6) == Blocks.MONSTER_EGG) {
                                    if (!this.world.getGameRules().getBoolean("mobGriefing")) {
                                        int var7 = this.world.getBlockMetadata(var6);
                                        ImmutablePair var8 = InfestedBlock.getHostBlock(var7);
                                        this.world.setBlockWithMetadata(var6, (Block)var8.getLeft(), (Integer)var8.getRight(), 3);
                                    } else {
                                        this.world.breakBlock(var6, false);
                                    }

                                    Blocks.MONSTER_EGG.onBroken(this.world, var6, 0);
                                    if (this.random.nextBoolean()) {
                                        var2 = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (this.walkTarget == null && !this.hasPath()) {
                BlockPos var9 = new BlockPos(this.x, this.y + 0.5, this.z).offset(Direction.pick(this.random));
                Block var10 = this.world.getBlock(var9);
                int var11 = this.world.getBlockMetadata(var9);
                if (InfestedBlock.canBeInfested(var10, var11)) {
                    this.world.setBlockWithMetadata(var9, Blocks.MONSTER_EGG, InfestedBlock.getVariant(var10, var11), 3);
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
    public float getPathfindingFavor(BlockPos var1) {
        return this.world.getBlock(var1.down()) == Blocks.STONE ? 10.0F : super.getPathfindingFavor(var1);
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

