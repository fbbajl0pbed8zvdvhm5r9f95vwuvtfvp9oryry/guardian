package net.minecraft.entity.projectile;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.world.World;

public class ArrowEntity extends AbstractArrowEntity {
    private static final DataAttribute<Integer> COLOR = SyncedData.registerSerializer(ArrowEntity.class, DataSerializers.INTEGER);
    private Potion potion = Potions.EMPTY;
    private final Set<StatusEffectInstance> effects = Sets.newHashSet();

    public ArrowEntity(World world) {
        super(world);
    }

    public ArrowEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    public ArrowEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
    }

    public void setEffects(ItemStack itemStack) {
        if (itemStack.getItem() == Items.TIPPED_ARROW) {
            this.potion = PotionUtils.getPotion(itemStack.getNbt());
            Collection<StatusEffectInstance> collection = PotionUtils.getCustomPotionEffects(itemStack.getNbt());
            if (!collection.isEmpty()) {
                for (StatusEffectInstance statusEffectInstance : collection) {
                    this.effects.add(new StatusEffectInstance(statusEffectInstance));
                }
            }

            this.syncedData.set(COLOR, PotionUtils.getColor(PotionUtils.getPotionEffects(this.potion, collection)));
        } else if (itemStack.getItem() == Items.ARROW) {
            this.potion = Potions.EMPTY;
            this.effects.clear();
            this.syncedData.set(COLOR, 0);
        }
    }

    public void addEffect(StatusEffectInstance statusEffectInstance) {
        this.effects.add(statusEffectInstance);
        this.getSyncedData().set(COLOR, PotionUtils.getColor(PotionUtils.getPotionEffects(this.potion, this.effects)));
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
                int i = this.getColor();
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
            } else if (!this.effects.isEmpty() && this.inGroundTicks >= 600) {
                this.world.doEntityEvent(this, (byte)0);
                this.effects.clear();
                this.syncedData.set(COLOR, 0);
            }
        } else if (this.world.isClient) {
            int j = this.getColor();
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
        } else if (this.potion == Potions.EMPTY && this.effects.isEmpty()) {
            for (AreaEffectCloudEntity areaEffectCloudEntity : this.world.getEntitiesOfType(AreaEffectCloudEntity.class, this.getShape())) {
                if (areaEffectCloudEntity.m_19163550() != Potions.EMPTY && areaEffectCloudEntity.m_73113602().isEmpty()) {
                    this.potion = areaEffectCloudEntity.m_19163550();
                    this.syncedData.set(COLOR, PotionUtils.getColor(this.potion));
                    areaEffectCloudEntity.setDuration(areaEffectCloudEntity.getDuration() + areaEffectCloudEntity.m_03155456());
                    areaEffectCloudEntity.setRadius(areaEffectCloudEntity.getRadius() + areaEffectCloudEntity.m_66333875());
                }
            }
        }
    }

    public int getColor() {
        return this.syncedData.get(COLOR);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.potion != Potions.EMPTY && this.potion != null) {
            nbtCompound.putString("Potion", Potion.REGISTRY.getKey(this.potion).toString());
        }

        if (!this.effects.isEmpty()) {
            NbtList nbtList = new NbtList();

            for (StatusEffectInstance statusEffectInstance : this.effects) {
                nbtList.addElement(statusEffectInstance.toNbt(new NbtCompound()));
            }

            nbtCompound.put("CustomPotionEffects", nbtList);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Potion", 8)) {
            this.potion = PotionUtils.getPotion(nbtCompound);
        }

        for (StatusEffectInstance statusEffectInstance : PotionUtils.getCustomPotionEffects(nbtCompound)) {
            this.addEffect(statusEffectInstance);
        }

        if (this.potion != Potions.EMPTY || !this.effects.isEmpty()) {
            this.syncedData.set(COLOR, PotionUtils.getColor(PotionUtils.getPotionEffects(this.potion, this.effects)));
        }
    }

    @Override
    protected void onHit(LivingEntity livingEntity) {
        super.onHit(livingEntity);

        for (StatusEffectInstance statusEffectInstance : this.potion.getEffects()) {
            livingEntity.addStatusEffect(
                new StatusEffectInstance(
                    statusEffectInstance.getEffect(),
                    statusEffectInstance.getDuration() / 8,
                    statusEffectInstance.getAmplifier(),
                    statusEffectInstance.isAmbient(),
                    statusEffectInstance.hasParticles()
                )
            );
        }

        if (!this.effects.isEmpty()) {
            for (StatusEffectInstance statusEffectInstance2 : this.effects) {
                livingEntity.addStatusEffect(statusEffectInstance2);
            }
        }
    }

    @Override
    protected ItemStack asItemStack() {
        if (this.effects.isEmpty() && this.potion == Potions.EMPTY) {
            return new ItemStack(Items.ARROW);
        }

        ItemStack itemStack = new ItemStack(Items.TIPPED_ARROW);
        PotionUtils.setPotion(itemStack, this.potion);
        PotionUtils.setCustomPotionEffects(itemStack, this.effects);
        return itemStack;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 0) {
            int i = this.getColor();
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

