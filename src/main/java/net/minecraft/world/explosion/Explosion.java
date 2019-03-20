package net.minecraft.world.explosion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_8075157;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;

public class Explosion {
    private final boolean createFire;
    private final Explosion.C_0195050 destructive;
    private final Random random = new Random();
    private final World world;
    private final double x;
    private final double y;
    private final double z;
    private final Entity source;
    private final float power;
    private DamageSource damageSource;
    private final List<BlockPos> damagedBlocks = Lists.newArrayList();
    private final Map<PlayerEntity, Vec3d> damagedPlayers = Maps.newHashMap();

    @Environment(EnvType.CLIENT)
    public Explosion(World world, @Nullable Entity entity, double d, double e, double f, float g, List<BlockPos> list) {
        this(world, entity, d, e, f, g, false, Explosion.C_0195050.f_5680471, list);
    }

    @Environment(EnvType.CLIENT)
    public Explosion(
        World world, @Nullable Entity entity, double d, double e, double f, float g, boolean bl, Explosion.C_0195050 c_0195050, List<BlockPos> list
    ) {
        this(world, entity, d, e, f, g, bl, c_0195050);
        this.damagedBlocks.addAll(list);
    }

    public Explosion(World world, @Nullable Entity entity, double d, double e, double f, float g, boolean bl, Explosion.C_0195050 c_0195050) {
        this.world = world;
        this.source = entity;
        this.power = g;
        this.x = d;
        this.y = e;
        this.z = f;
        this.createFire = bl;
        this.destructive = c_0195050;
        this.damageSource = DamageSource.explosion(this);
    }

    public static float m_7531994(Vec3d vec3d, Entity entity) {
        Box box = entity.getShape();
        double d = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double e = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double f = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        double g = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        double h = (1.0 - Math.floor(1.0 / f) * f) / 2.0;
        if (!(d < 0.0) && !(e < 0.0) && !(f < 0.0)) {
            int i = 0;
            int j = 0;

            for (float k = 0.0F; k <= 1.0F; k = (float)(k + d)) {
                for (float l = 0.0F; l <= 1.0F; l = (float)(l + e)) {
                    for (float m = 0.0F; m <= 1.0F; m = (float)(m + f)) {
                        double n = MathHelper.m_4848186(k, box.minX, box.maxX);
                        double o = MathHelper.m_4848186(l, box.minY, box.maxY);
                        double p = MathHelper.m_4848186(m, box.minZ, box.maxZ);
                        Vec3d vec3d2 = new Vec3d(n + g, o, p + h);
                        if (entity.world
                                .m_0211792(new C_8075157(vec3d2, vec3d, C_8075157.C_9353126.f_6257370, C_8075157.C_2235948.f_9620361, entity))
                                .getType()
                            == HitResult.Type.MISS) {
                            i++;
                        }

                        j++;
                    }
                }
            }

            return (float)i / j;
        } else {
            return 0.0F;
        }
    }

    public void damageEntities() {
        Set<BlockPos> set = Sets.newHashSet();
        int i = 16;

        for (int j = 0; j < 16; j++) {
            for (int k = 0; k < 16; k++) {
                for (int l = 0; l < 16; l++) {
                    if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
                        double d = j / 15.0F * 2.0F - 1.0F;
                        double e = k / 15.0F * 2.0F - 1.0F;
                        double f = l / 15.0F * 2.0F - 1.0F;
                        double g = Math.sqrt(d * d + e * e + f * f);
                        d /= g;
                        e /= g;
                        f /= g;
                        float h = this.power * (0.7F + this.world.random.nextFloat() * 0.6F);
                        double m = this.x;
                        double n = this.y;
                        double o = this.z;
                        float p = 0.3F;

                        while (h > 0.0F) {
                            BlockPos blockPos = new BlockPos(m, n, o);
                            BlockState blockState = this.world.getBlockState(blockPos);
                            FluidState fluidState = this.world.getFluidState(blockPos);
                            if (!blockState.isAir() || !fluidState.isEmpty()) {
                                float q = Math.max(blockState.getBlock().getBlastResistance(), fluidState.getBlastResistance());
                                if (this.source != null) {
                                    q = this.source.getBlastResistance(this, this.world, blockPos, blockState, fluidState, q);
                                }

                                h -= (q + 0.3F) * 0.3F;
                            }

                            if (h > 0.0F && (this.source == null || this.source.canExplodeBlock(this, this.world, blockPos, blockState, h))) {
                                set.add(blockPos);
                            }

                            m += d * 0.3F;
                            n += e * 0.3F;
                            o += f * 0.3F;
                            h -= 0.22500001F;
                        }
                    }
                }
            }
        }

        this.damagedBlocks.addAll(set);
        float r = this.power * 2.0F;
        int s = MathHelper.floor(this.x - r - 1.0);
        int t = MathHelper.floor(this.x + r + 1.0);
        int u = MathHelper.floor(this.y - r - 1.0);
        int v = MathHelper.floor(this.y + r + 1.0);
        int w = MathHelper.floor(this.z - r - 1.0);
        int x = MathHelper.floor(this.z + r + 1.0);
        List<Entity> list = this.world.getEntities(this.source, new Box(s, u, w, t, v, x));
        Vec3d vec3d = new Vec3d(this.x, this.y, this.z);

        for (int y = 0; y < list.size(); y++) {
            Entity entity = list.get(y);
            if (!entity.isImmuneToExplosions()) {
                double z = MathHelper.sqrt(entity.squaredDistanceTo(new Vec3d(this.x, this.y, this.z))) / r;
                if (z <= 1.0) {
                    double ab = entity.x - this.x;
                    double bb = entity.y + entity.getEyeHeight() - this.y;
                    double cb = entity.z - this.z;
                    double db = MathHelper.sqrt(ab * ab + bb * bb + cb * cb);
                    if (db != 0.0) {
                        ab /= db;
                        bb /= db;
                        cb /= db;
                        double eb = m_7531994(vec3d, entity);
                        double fb = (1.0 - z) * eb;
                        entity.takeDamage(this.getDamageSource(), (int)((fb * fb + fb) / 2.0 * 7.0 * r + 1.0));
                        double gb = fb;
                        if (entity instanceof LivingEntity) {
                            gb = ProtectionEnchantment.modifyExplosionDamage((LivingEntity)entity, fb);
                        }

                        entity.m_5189207(entity.m_9899189().add(ab * gb, bb * gb, cb * gb));
                        if (entity instanceof PlayerEntity) {
                            PlayerEntity playerEntity = (PlayerEntity)entity;
                            if (!playerEntity.isSpectator() && (!playerEntity.isCreative() || !playerEntity.abilities.flying)) {
                                this.damagedPlayers.put(playerEntity, new Vec3d(ab * fb, bb * fb, cb * fb));
                            }
                        }
                    }
                }
            }
        }
    }

    public void damageBlocks(boolean bl) {
        this.world
            .playSound(
                null,
                this.x,
                this.y,
                this.z,
                SoundEvents.ENTITY_GENERIC_EXPLODE,
                SoundCategory.BLOCKS,
                4.0F,
                (1.0F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.2F) * 0.7F
            );
        boolean bl2 = this.destructive != Explosion.C_0195050.f_7485344;
        if (!(this.power < 2.0F) && bl2) {
            this.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.x, this.y, this.z, 1.0, 0.0, 0.0);
        } else {
            this.world.addParticle(ParticleTypes.EXPLOSION, this.x, this.y, this.z, 1.0, 0.0, 0.0);
        }

        if (bl2) {
            for (BlockPos blockPos : this.damagedBlocks) {
                BlockState blockState = this.world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (bl) {
                    double d = blockPos.getX() + this.world.random.nextFloat();
                    double e = blockPos.getY() + this.world.random.nextFloat();
                    double f = blockPos.getZ() + this.world.random.nextFloat();
                    double g = d - this.x;
                    double h = e - this.y;
                    double i = f - this.z;
                    double j = MathHelper.sqrt(g * g + h * h + i * i);
                    g /= j;
                    h /= j;
                    i /= j;
                    double k = 0.5 / (j / this.power + 0.1);
                    k *= this.world.random.nextFloat() * this.world.random.nextFloat() + 0.3F;
                    g *= k;
                    h *= k;
                    i *= k;
                    this.world.addParticle(ParticleTypes.POOF, (d + this.x) / 2.0, (e + this.y) / 2.0, (f + this.z) / 2.0, g, h, i);
                    this.world.addParticle(ParticleTypes.SMOKE, d, e, f, g, h, i);
                }

                if (!blockState.isAir()) {
                    if (block.shouldDropItemsOnExplosion(this) && this.world instanceof ServerWorld) {
                        BlockEntity blockEntity = block.hasBlockEntity() ? this.world.getBlockEntity(blockPos) : null;
                        LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world)
                            .setRandom(this.world.random)
                            .setParameter(LootContextParameters.POSITION, blockPos)
                            .setParameter(LootContextParameters.TOOL, ItemStack.EMPTY)
                            .setOptionalParameter(LootContextParameters.BLOCK_ENTITY, blockEntity);
                        if (this.destructive == Explosion.C_0195050.f_5680471) {
                            builder.setParameter(LootContextParameters.EXPLOSION_RADIUS, this.power);
                        }

                        Block.dropItems(blockState, builder);
                    }

                    this.world.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
                    block.onExploded(this.world, blockPos, this);
                }
            }
        }

        if (this.createFire) {
            for (BlockPos blockPos2 : this.damagedBlocks) {
                if (this.world.getBlockState(blockPos2).isAir()
                    && this.world.getBlockState(blockPos2.down()).isSolidRender(this.world, blockPos2.down())
                    && this.random.nextInt(3) == 0) {
                    this.world.setBlockState(blockPos2, Blocks.FIRE.defaultState());
                }
            }
        }
    }

    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    public void setDamageSource(DamageSource damageSource) {
        this.damageSource = damageSource;
    }

    public Map<PlayerEntity, Vec3d> getDamagedPlayers() {
        return this.damagedPlayers;
    }

    @Nullable
    public LivingEntity getSource() {
        if (this.source == null) {
            return null;
        } else if (this.source instanceof PrimedTntEntity) {
            return ((PrimedTntEntity)this.source).getIgniter();
        } else {
            return this.source instanceof LivingEntity ? (LivingEntity)this.source : null;
        }
    }

    public void clearDamagedBlocks() {
        this.damagedBlocks.clear();
    }

    public List<BlockPos> getDamagedBlocks() {
        return this.damagedBlocks;
    }

    public enum C_0195050 {
        f_7485344,
        f_5989350,
        f_5680471;
    }
}

