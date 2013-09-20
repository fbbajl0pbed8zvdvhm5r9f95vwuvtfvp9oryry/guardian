package net.minecraft.world.explosion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class Explosion {
    public boolean createFire;
    public boolean destructive = true;
    private int range = 16;
    private Random random = new Random();
    private World world;
    public double x;
    public double y;
    public double z;
    public Entity source;
    public float power;
    public List damagedBlocks = new ArrayList();
    private Map damagedPlayers = new HashMap();

    public Explosion(World var1, Entity var2, double var3, double var5, double var7, float var9) {
        this.world = var1;
        this.source = var2;
        this.power = var9;
        this.x = var3;
        this.y = var5;
        this.z = var7;
    }

    public void damageEntities() {
        float var1 = this.power;
        HashSet var2 = new HashSet();

        for (int var3 = 0; var3 < this.range; var3++) {
            for (int var4 = 0; var4 < this.range; var4++) {
                for (int var5 = 0; var5 < this.range; var5++) {
                    if (var3 == 0 || var3 == this.range - 1 || var4 == 0 || var4 == this.range - 1 || var5 == 0 || var5 == this.range - 1) {
                        double var6 = var3 / (this.range - 1.0F) * 2.0F - 1.0F;
                        double var8 = var4 / (this.range - 1.0F) * 2.0F - 1.0F;
                        double var10 = var5 / (this.range - 1.0F) * 2.0F - 1.0F;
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
                            Block var25 = this.world.getBlock(var22, var23, var24);
                            if (var25.getMaterial() != Material.AIR) {
                                float var26 = this.source != null
                                    ? this.source.getBlastResistance(this, this.world, var22, var23, var24, var25)
                                    : var25.getBlastResistance(this.source);
                                var14 -= (var26 + 0.3F) * var21;
                            }

                            if (var14 > 0.0F && (this.source == null || this.source.canExplodeBlock(this, this.world, var22, var23, var24, var25, var14))) {
                                var2.add(new BlockPos(var22, var23, var24));
                            }

                            var15 += var6 * var21;
                            var17 += var8 * var21;
                            var19 += var10 * var21;
                        }
                    }
                }
            }
        }

        this.damagedBlocks.addAll(var2);
        this.power *= 2.0F;
        int var29 = MathHelper.floor(this.x - this.power - 1.0);
        int var30 = MathHelper.floor(this.x + this.power + 1.0);
        int var31 = MathHelper.floor(this.y - this.power - 1.0);
        int var33 = MathHelper.floor(this.y + this.power + 1.0);
        int var7 = MathHelper.floor(this.z - this.power - 1.0);
        int var35 = MathHelper.floor(this.z + this.power + 1.0);
        List var9 = this.world.getEntities(this.source, Box.getPool().create(var29, var31, var7, var30, var33, var35));
        Vec3d var37 = this.world.getVec3dPool().create(this.x, this.y, this.z);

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
                    double var46 = this.world.getBlockDensity(var37, var38.shape);
                    double var47 = (1.0 - var13) * var46;
                    var38.takeDamage(DamageSource.explosion(this), (int)((var47 * var47 + var47) / 2.0 * 8.0 * this.power + 1.0));
                    double var27 = ProtectionEnchantment.modifyExplosionDamage(var38, var47);
                    var38.velocityX += var39 * var27;
                    var38.velocityY += var41 * var27;
                    var38.velocityZ += var43 * var27;
                    if (var38 instanceof PlayerEntity) {
                        this.damagedPlayers.put((PlayerEntity)var38, this.world.getVec3dPool().create(var39 * var47, var41 * var47, var43 * var47));
                    }
                }
            }
        }

        this.power = var1;
    }

    public void damageBlocks(boolean var1) {
        this.world
            .playSound(
                this.x,
                this.y,
                this.z,
                "random.explode",
                4.0F,
                (1.0F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.2F) * 0.7F,
                SoundCategory.BLOCKS
            );
        if (!(this.power < 2.0F) && this.destructive) {
            this.world.addParticle("hugeexplosion", this.x, this.y, this.z, 1.0, 0.0, 0.0);
        } else {
            this.world.addParticle("largeexplode", this.x, this.y, this.z, 1.0, 0.0, 0.0);
        }

        if (this.destructive) {
            for (BlockPos var3 : this.damagedBlocks) {
                int var4 = var3.x;
                int var5 = var3.y;
                int var6 = var3.z;
                Block var7 = this.world.getBlock(var4, var5, var6);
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
                        .addParticle("explode", (var8 + this.x * 1.0) / 2.0, (var10 + this.y * 1.0) / 2.0, (var12 + this.z * 1.0) / 2.0, var14, var16, var18);
                    this.world.addParticle("smoke", var8, var10, var12, var14, var16, var18);
                }

                if (var7.getMaterial() != Material.AIR) {
                    if (var7.shouldDropItemsOnExplosion(this)) {
                        var7.dropItems(this.world, var4, var5, var6, this.world.getBlockMetadata(var4, var5, var6), 1.0F / this.power, 0);
                    }

                    this.world.setBlockWithMetadata(var4, var5, var6, Block.byId(0), 0, 3);
                    var7.onExploded(this.world, var4, var5, var6, this);
                }
            }
        }

        if (this.createFire) {
            for (BlockPos var25 : this.damagedBlocks) {
                int var26 = var25.x;
                int var27 = var25.y;
                int var28 = var25.z;
                Block var29 = this.world.getBlock(var26, var27, var28);
                Block var30 = this.world.getBlock(var26, var27 - 1, var28);
                if (var29.getMaterial() == Material.AIR && var30.isOpaque() && this.random.nextInt(3) == 0) {
                    this.world.setBlock(var26, var27, var28, Blocks.FIRE);
                }
            }
        }
    }

    public Map getDamagedPlayers() {
        return this.damagedPlayers;
    }

    public LivingEntity getSource() {
        if (this.source == null) {
            return null;
        } else if (this.source instanceof PrimedTntEntity) {
            return ((PrimedTntEntity)this.source).getIgniter();
        } else {
            return this.source instanceof LivingEntity ? (LivingEntity)this.source : null;
        }
    }
}

