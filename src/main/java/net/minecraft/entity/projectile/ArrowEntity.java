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
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.World;

public class ArrowEntity extends AbstractArrowEntity {
    private static final DataAttribute<Integer> COLOR = SyncedData.registerSerializer(ArrowEntity.class, DataSerializers.INTEGER);
    private Potion potion = Potions.EMPTY;
    private final Set<StatusEffectInstance> effects = Sets.newHashSet();
    private boolean fixedColor;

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
            this.potion = PotionUtils.getPotion(itemStack);
            Collection<StatusEffectInstance> collection = PotionUtils.getCustomPotionEffects(itemStack);
            if (!collection.isEmpty()) {
                for (StatusEffectInstance statusEffectInstance : collection) {
                    this.effects.add(new StatusEffectInstance(statusEffectInstance));
                }
            }

            int i = getCustomColor(itemStack);
            if (i == -1) {
                this.updateColor();
            } else {
                this.setColor(i);
            }
        } else if (itemStack.getItem() == Items.ARROW) {
            this.potion = Potions.EMPTY;
            this.effects.clear();
            this.syncedData.set(COLOR, -1);
        }
    }

    public static int getCustomColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null && nbtCompound.contains("CustomPotionColor", 99) ? nbtCompound.getInt("CustomPotionColor") : -1;
    }

    private void updateColor() {
        this.fixedColor = false;
        this.syncedData.set(COLOR, PotionUtils.getColor(PotionUtils.getPotionEffects(this.potion, this.effects)));
    }

    public void addEffect(StatusEffectInstance statusEffectInstance) {
        this.effects.add(statusEffectInstance);
        this.getSyncedData().set(COLOR, PotionUtils.getColor(PotionUtils.getPotionEffects(this.potion, this.effects)));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(COLOR, -1);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient) {
            if (this.inGround) {
                if (this.inGroundTicks % 5 == 0) {
                    this.spawnParticle(1);
                }
            } else {
                this.spawnParticle(2);
            }
        } else if (this.inGround && this.inGroundTicks != 0 && !this.effects.isEmpty() && this.inGroundTicks >= 600) {
            this.world.doEntityEvent(this, (byte)0);
            this.potion = Potions.EMPTY;
            this.effects.clear();
            this.syncedData.set(COLOR, -1);
        }
    }

    private void spawnParticle(int i) {
        int j = this.getColor();
        if (j != -1 && i > 0) {
            double d = (j >> 16 & 0xFF) / 255.0;
            double e = (j >> 8 & 0xFF) / 255.0;
            double f = (j >> 0 & 0xFF) / 255.0;

            for (int k = 0; k < i; k++) {
                this.world
                    .addParticle(
                        ParticleTypes.ENTITY_EFFECT,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        d,
                        e,
                        f
                    );
            }
        }
    }

    public int getColor() {
        return this.syncedData.get(COLOR);
    }

    private void setColor(int i) {
        this.fixedColor = true;
        this.syncedData.set(COLOR, i);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        AbstractArrowEntity.registerSchema(dataFixerUpper, "TippedArrow");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.potion != Potions.EMPTY && this.potion != null) {
            nbtCompound.putString("Potion", Potion.REGISTRY.getKey(this.potion).toString());
        }

        if (this.fixedColor) {
            nbtCompound.putInt("Color", this.getColor());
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

        if (nbtCompound.contains("Color", 99)) {
            this.setColor(nbtCompound.getInt("Color"));
        } else {
            this.updateColor();
        }
    }

    @Override
    protected void onHit(LivingEntity livingEntity) {
        super.onHit(livingEntity);

        for (StatusEffectInstance statusEffectInstance : this.potion.getEffects()) {
            livingEntity.addStatusEffect(
                new StatusEffectInstance(
                    statusEffectInstance.getEffect(),
                    Math.max(statusEffectInstance.getDuration() / 8, 1),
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
        if (this.fixedColor) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound == null) {
                nbtCompound = new NbtCompound();
                itemStack.setNbt(nbtCompound);
            }

            nbtCompound.putInt("CustomPotionColor", this.getColor());
        }

        return itemStack;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 0) {
            int i = this.getColor();
            if (i != -1) {
                double d = (i >> 16 & 0xFF) / 255.0;
                double e = (i >> 8 & 0xFF) / 255.0;
                double f = (i >> 0 & 0xFF) / 255.0;

                for (int j = 0; j < 20; j++) {
                    this.world
                        .addParticle(
                            ParticleTypes.ENTITY_EFFECT,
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

