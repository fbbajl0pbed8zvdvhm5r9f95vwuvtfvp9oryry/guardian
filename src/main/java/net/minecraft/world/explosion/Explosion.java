package net.minecraft.world.explosion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class Explosion {
    public boolean createFire;
    public boolean destructive = true;
    private int field_4516 = 16;
    private Random random = new Random();
    private World world;
    public double x;
    public double y;
    public double z;
    public Entity causingEntity;
    public float power;
    public List affectedBlocks = new ArrayList();
    private Map affectedPlayers = new HashMap();

    public Explosion(World var1, Entity var2, double var3, double var5, double var7, float var9) {
        this.world = var1;
        this.causingEntity = var2;
        this.power = var9;
        this.x = var3;
        this.y = var5;
        this.z = var7;
    }

    public void collectBlocksAndDamageEntities() {
        float var1 = this.power;
        HashSet var2 = new HashSet();

        for (int var3 = 0; var3 < this.field_4516; var3++) {
            for (int var4 = 0; var4 < this.field_4516; var4++) {
                for (int var5 = 0; var5 < this.field_4516; var5++) {
                    if (var3 == 0 || var3 == this.field_4516 - 1 || var4 == 0 || var4 == this.field_4516 - 1 || var5 == 0 || var5 == this.field_4516 - 1) {
                        double var6 = var3 / (this.field_4516 - 1.0F) * 2.0F - 1.0F;
                        double var8 = var4 / (this.field_4516 - 1.0F) * 2.0F - 1.0F;
                        double var10 = var5 / (this.field_4516 - 1.0F) * 2.0F - 1.0F;
                        double var12 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
                        var6 /= var12;
                        var8 /= var12;
                        var10 /= var12;
                        float var14 = this.power * (0.7F + this.world.random.nextFloat() * 0.6F);
                        double var15 = this.x;
                        double var17 = this.y;
                        double var19 = this.z;

                        for (float var21 = 0.3F; var14 > 0.0F; var14 -= var21 * 0.75F) {
                            int var22 = MathHelper.floor(var15);
                            int var23 = MathHelper.floor(var17);
                            int var24 = MathHelper.floor(var19);
                            int var25 = this.world.getBlock(var22, var23, var24);
                            if (var25 > 0) {
                                Block var26 = Block.BLOCKS[var25];
                                float var27 = this.causingEntity != null
                                    ? this.causingEntity.method_4444(this, this.world, var22, var23, var24, var26)
                                    : var26.getBlastResistance(this.causingEntity);
                                var14 -= (var27 + 0.3F) * var21;
                            }

                            if (var14 > 0.0F
                                && (this.causingEntity == null || this.causingEntity.method_5379(this, this.world, var22, var23, var24, var25, var14))) {
                                var2.add(new Vec3i(var22, var23, var24));
                            }

                            var15 += var6 * var21;
                            var17 += var8 * var21;
                            var19 += var10 * var21;
                        }
                    }
                }
            }
        }

        this.affectedBlocks.addAll(var2);
        this.power *= 2.0F;
        int var29 = MathHelper.floor(this.x - this.power - 1.0);
        int var30 = MathHelper.floor(this.x + this.power + 1.0);
        int var31 = MathHelper.floor(this.y - this.power - 1.0);
        int var33 = MathHelper.floor(this.y + this.power + 1.0);
        int var7 = MathHelper.floor(this.z - this.power - 1.0);
        int var35 = MathHelper.floor(this.z + this.power + 1.0);
        List var9 = this.world.getEntitiesIn(this.causingEntity, Box.getLocalPool().getOrCreate(var29, var31, var7, var30, var33, var35));
        Vec3d var37 = this.world.getVectorPool().getOrCreate(this.x, this.y, this.z);

        for (int var11 = 0; var11 < var9.size(); var11++) {
            Entity var38 = (Entity)var9.get(var11);
            double var13 = var38.distanceTo(this.x, this.y, this.z) / this.power;
            if (var13 <= 1.0) {
                double var39 = var38.x - this.x;
                double var41 = var38.y + var38.getEyeHeight() - this.y;
                double var43 = var38.z - this.z;
                double var45 = MathHelper.sqrt(var39 * var39 + var41 * var41 + var43 * var43);
                if (var45 != 0.0) {
                    var39 /= var45;
                    var41 /= var45;
                    var43 /= var45;
                    double var46 = this.world.method_3612(var37, var38.boundingBox);
                    double var47 = (1.0 - var13) * var46;
                    var38.damage(DamageSource.explosion(this), (int)((var47 * var47 + var47) / 2.0 * 8.0 * this.power + 1.0));
                    double var48 = ProtectionEnchantment.method_4658(var38, var47);
                    var38.velocityX += var39 * var48;
                    var38.velocityY += var41 * var48;
                    var38.velocityZ += var43 * var48;
                    if (var38 instanceof PlayerEntity) {
                        this.affectedPlayers.put((PlayerEntity)var38, this.world.getVectorPool().getOrCreate(var39 * var47, var41 * var47, var43 * var47));
                    }
                }
            }
        }

        this.power = var1;
    }

    public void affectWorld(boolean var1) {
        this.world
            .playSound(this.x, this.y, this.z, "random.explode", 4.0F, (1.0F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.2F) * 0.7F);
        if (!(this.power < 2.0F) && this.destructive) {
            this.world.spawnParticle("hugeexplosion", this.x, this.y, this.z, 1.0, 0.0, 0.0);
        } else {
            this.world.spawnParticle("largeexplode", this.x, this.y, this.z, 1.0, 0.0, 0.0);
        }

        if (this.destructive) {
            for (Vec3i var3 : this.affectedBlocks) {
                int var4 = var3.x;
                int var5 = var3.y;
                int var6 = var3.z;
                int var7 = this.world.getBlock(var4, var5, var6);
                if (var1) {
                    double var8 = var4 + this.world.random.nextFloat();
                    double var10 = var5 + this.world.random.nextFloat();
                    double var12 = var6 + this.world.random.nextFloat();
                    double var14 = var8 - this.x;
                    double var16 = var10 - this.y;
                    double var18 = var12 - this.z;
                    double var20 = MathHelper.sqrt(var14 * var14 + var16 * var16 + var18 * var18);
                    var14 /= var20;
                    var16 /= var20;
                    var18 /= var20;
                    double var22 = 0.5 / (var20 / this.power + 0.1);
                    var22 *= this.world.random.nextFloat() * this.world.random.nextFloat() + 0.3F;
                    var14 *= var22;
                    var16 *= var22;
                    var18 *= var22;
                    this.world
                        .spawnParticle("explode", (var8 + this.x * 1.0) / 2.0, (var10 + this.y * 1.0) / 2.0, (var12 + this.z * 1.0) / 2.0, var14, var16, var18);
                    this.world.spawnParticle("smoke", var8, var10, var12, var14, var16, var18);
                }

                if (var7 > 0) {
                    Block var30 = Block.BLOCKS[var7];
                    if (var30.shouldDropItemsOnExplosion(this)) {
                        var30.method_410(this.world, var4, var5, var6, this.world.getBlockData(var4, var5, var6), 1.0F / this.power, 0);
                    }

                    this.world.method_4721(var4, var5, var6, 0, 0, 3);
                    var30.method_468(this.world, var4, var5, var6, this);
                }
            }
        }

        if (this.createFire) {
            for (Vec3i var25 : this.affectedBlocks) {
                int var26 = var25.x;
                int var27 = var25.y;
                int var28 = var25.z;
                int var29 = this.world.getBlock(var26, var27, var28);
                int var31 = this.world.getBlock(var26, var27 - 1, var28);
                if (var29 == 0 && Block.field_493[var31] && this.random.nextInt(3) == 0) {
                    this.world.method_4719(var26, var27, var28, Block.FIRE.id);
                }
            }
        }
    }

    public Map getAffectedPlayers() {
        return this.affectedPlayers;
    }

    public LivingEntity getCausingEntity() {
        if (this.causingEntity == null) {
            return null;
        } else if (this.causingEntity instanceof TntEntity) {
            return ((TntEntity)this.causingEntity).getIgniter();
        } else {
            return this.causingEntity instanceof LivingEntity ? (LivingEntity)this.causingEntity : null;
        }
    }
}

