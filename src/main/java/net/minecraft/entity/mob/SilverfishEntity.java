package net.minecraft.entity.mob;

import net.minecraft.block.Block;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.class_830;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SilverfishEntity extends HostileEntity {
    private int field_3934;

    public SilverfishEntity(World var1) {
        super(var1);
        this.setBounds(0.3F, 0.7F);
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.6F);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(1.0);
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected Entity method_2689() {
        double var1 = 8.0;
        return this.world.getClosestVisiblePlayer(this, var1);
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
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        if (this.field_3934 <= 0 && (var1 instanceof EntityDamageSource || var1 == DamageSource.MAGIC)) {
            this.field_3934 = 20;
        }

        return super.damage(var1, var2);
    }

    @Override
    protected void method_2685(Entity var1, float var2) {
        if (this.field_6745 <= 0 && var2 < 1.2F && var1.boundingBox.maxY > this.boundingBox.minY && var1.boundingBox.minY < this.boundingBox.maxY) {
            this.field_6745 = 20;
            this.tryAttack(var1);
        }
    }

    @Override
    protected void method_2494(int var1, int var2, int var3, int var4) {
        this.playSound("mob.silverfish.step", 0.15F, 1.0F);
    }

    @Override
    protected int dropOnDeathItemId() {
        return 0;
    }

    @Override
    public void tick() {
        this.bodyYaw = this.yaw;
        super.tick();
    }

    @Override
    protected void tickNewAi() {
        super.tickNewAi();
        if (!this.world.isClient) {
            if (this.field_3934 > 0) {
                this.field_3934--;
                if (this.field_3934 == 0) {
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
                                        int var9 = this.world.getBlockData(var1 + var6, var2 + var5, var3 + var7);
                                        Block var10 = Block.STONE_BLOCK;
                                        if (var9 == 1) {
                                            var10 = Block.STONE_BRICKS;
                                        }

                                        if (var9 == 2) {
                                            var10 = Block.STONE_BRICK;
                                        }

                                        this.world.method_4721(var1 + var6, var2 + var5, var3 + var7, var10.id, 0, 3);
                                    } else {
                                        this.world.method_4715(var1 + var6, var2 + var5, var3 + var7, false);
                                    }

                                    Block.MONSTER_EGG.onDestroyed(this.world, var1 + var6, var2 + var5, var3 + var7, 0);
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

            if (this.field_3415 == null && !this.shouldContinue()) {
                int var11 = MathHelper.floor(this.x);
                int var12 = MathHelper.floor(this.y + 0.5);
                int var13 = MathHelper.floor(this.z);
                int var14 = this.random.nextInt(6);
                int var15 = this.world.getBlock(var11 + class_830.field_3062[var14], var12 + class_830.field_3063[var14], var13 + class_830.field_3064[var14]);
                if (InfestedBlock.method_387(var15)) {
                    this.world
                        .method_4721(
                            var11 + class_830.field_3062[var14],
                            var12 + class_830.field_3063[var14],
                            var13 + class_830.field_3064[var14],
                            Block.MONSTER_EGG.id,
                            InfestedBlock.method_388(var15),
                            3
                        );
                    this.playSpawnEffects();
                    this.remove();
                } else {
                    this.method_2688();
                }
            } else if (this.field_3415 != null && !this.shouldContinue()) {
                this.field_3415 = null;
            }
        }
    }

    @Override
    public float method_2683(int var1, int var2, int var3) {
        return this.world.getBlock(var1, var2 - 1, var3) == Block.STONE_BLOCK.id ? 10.0F : super.method_2683(var1, var2, var3);
    }

    @Override
    protected boolean method_3087() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        if (super.canSpawn()) {
            PlayerEntity var1 = this.world.getClosestPlayer(this, 5.0);
            return var1 == null;
        } else {
            return false;
        }
    }

    @Override
    public EntityGroup getGroup() {
        return EntityGroup.ARTHROPOD;
    }
}

