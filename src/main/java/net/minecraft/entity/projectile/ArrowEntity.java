package net.minecraft.entity.projectile;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ArrowEntity extends AbstractArrowEntity {
    private static final DataAttribute<Integer> COLOR = SyncedData.registerSerializer(ArrowEntity.class, DataSerializers.INTEGER);
    private final Set<StatusEffectInstance> effects = Sets.newHashSet();
    private ItemStack potion;

    public ArrowEntity(World world) {
        super(world);
    }

    public ArrowEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    public ArrowEntity(World world, double d, double e, double f, ItemStack itemStack) {
        this(world, d, e, f);
        this.setEffects(itemStack);
    }

    public ArrowEntity(World world, LivingEntity livingEntity, ItemStack itemStack) {
        super(world, livingEntity);
        this.setEffects(itemStack);
    }

    private void setEffects(ItemStack itemStack) {
        Collection<StatusEffectInstance> collection = PotionItem.getPotionEffects(itemStack);
        if (!collection.isEmpty()) {
            for (StatusEffectInstance statusEffectInstance : collection) {
                this.effects.add(new StatusEffectInstance(statusEffectInstance));
            }

            this.syncedData.set(COLOR, PotionItem.getColor(this.effects));
        }

        this.potion = itemStack.copy();
        this.potion.size = 1;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(COLOR, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.inGround) {
            if (this.world.isClient) {
                int i = this.syncedData.get(COLOR);
                if (i > 0 && this.inGroundTicks % 5 == 0) {
                    double d = (i >> 16 & 0xFF) / 255.0;
                    double e = (i >> 8 & 0xFF) / 255.0;
                    double f = (i >> 0 & 0xFF) / 255.0;
                    this.world
                        .addParticle(
                            ParticleType.SPELL_MOB,
                            this.x + (this.random.nextDouble() - 0.5) * this.width,
                            this.y + this.random.nextDouble() * this.height,
                            this.z + (this.random.nextDouble() - 0.5) * this.width,
                            d,
                            e,
                            f
                        );
                }
            } else if (!this.effects.isEmpty() && this.inGroundTicks >= 200) {
                this.world.doEntityEvent(this, (byte)0);
                this.effects.clear();
                this.syncedData.set(COLOR, 0);
            }
        } else if (this.world.isClient) {
            int j = this.syncedData.get(COLOR);
            if (j > 0) {
                double g = (j >> 16 & 0xFF) / 255.0;
                double h = (j >> 8 & 0xFF) / 255.0;
                double k = (j >> 0 & 0xFF) / 255.0;

                for (int l = 0; l < 2; l++) {
                    this.world
                        .addParticle(
                            ParticleType.SPELL_MOB,
                            this.x + (this.random.nextDouble() - 0.5) * this.width,
                            this.y + this.random.nextDouble() * this.height,
                            this.z + (this.random.nextDouble() - 0.5) * this.width,
                            g,
                            h,
                            k
                        );
                }
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.potion != null) {
            nbtCompound.put("Item", this.potion.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Item", 10)) {
            this.potion = ItemStack.fromNbt(nbtCompound.getCompound("Item"));
        }
    }

    @Override
    protected void onHit(LivingEntity livingEntity) {
        super.onHit(livingEntity);
        if (!this.effects.isEmpty()) {
            for (StatusEffectInstance statusEffectInstance : this.effects) {
                livingEntity.addStatusEffect(statusEffectInstance);
            }
        }
    }

    @Override
    protected ItemStack asItemStack() {
        return this.effects.isEmpty() ? new ItemStack(Items.ARROW) : this.potion;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 0) {
            int i = this.syncedData.get(COLOR);
            if (i > 0) {
                double d = (i >> 16 & 0xFF) / 255.0;
                double e = (i >> 8 & 0xFF) / 255.0;
                double f = (i >> 0 & 0xFF) / 255.0;

                for (int j = 0; j < 20; j++) {
                    this.world
                        .addParticle(
                            ParticleType.SPELL_MOB,
                            this.x + (this.random.nextDouble() - 0.5) * this.width,
                            this.y + this.random.nextDouble() * this.height,
                            this.z + (this.random.nextDouble() - 0.5) * this.width,
                            d,
                            e,
                            f
                        );
                }
            }
        } else {
            super.doEvent(b);
        }
    }
}

