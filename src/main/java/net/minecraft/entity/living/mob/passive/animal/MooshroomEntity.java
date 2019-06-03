package net.minecraft.entity.living.mob.passive.animal;

import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SuspiciousStewItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.ItemTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import org.apache.commons.lang3.tuple.Pair;

public class MooshroomEntity extends CowEntity {
    private static final DataAttribute<String> f_83805720 = SyncedData.registerSerializer(MooshroomEntity.class, DataSerializers.STRING);
    private StatusEffect f_97274031;
    private int f_71198481;
    private UUID f_92897484;

    public MooshroomEntity(EntityType<? extends MooshroomEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return worldView.getBlockState(blockPos.down()).getBlock() == Blocks.MYCELIUM ? 10.0F : worldView.getBrightness(blockPos) - 0.5F;
    }

    public static boolean m_91911630(EntityType<MooshroomEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random) {
        return worldAccess.getBlockState(blockPos.down()).getBlock() == Blocks.MYCELIUM && worldAccess.getLight(blockPos, 0) > 8;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        UUID uUID = lightningBoltEntity.getUuid();
        if (!uUID.equals(this.f_92897484)) {
            this.m_03883779(this.m_33043138() == MooshroomEntity.C_02369381.RED ? MooshroomEntity.C_02369381.BROWN : MooshroomEntity.C_02369381.RED);
            this.f_92897484 = uUID;
            this.playSound(SoundEvents.ENTITY_MOOSHROOM_CONVERT, 2.0F, 1.0F);
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_83805720, MooshroomEntity.C_02369381.RED.f_65379475);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.BOWL && this.getBreedingAge() >= 0 && !playerEntity.abilities.creativeMode) {
            itemStack.decrease(1);
            boolean bl = false;
            ItemStack itemStack2;
            if (this.f_97274031 != null) {
                bl = true;
                itemStack2 = new ItemStack(Items.SUSPICIOUS_STEW);
                SuspiciousStewItem.addEffectToItem(itemStack2, this.f_97274031, this.f_71198481);
                this.f_97274031 = null;
                this.f_71198481 = 0;
            } else {
                itemStack2 = new ItemStack(Items.MUSHROOM_STEW);
            }

            if (itemStack.isEmpty()) {
                playerEntity.setItemInHand(interactionHand, itemStack2);
            } else if (!playerEntity.inventory.addItem(itemStack2)) {
                playerEntity.dropItem(itemStack2, false);
            }

            SoundEvent soundEvent;
            if (bl) {
                soundEvent = SoundEvents.ENTITY_MOOSHROOM_SUSPICIOUS_MILK;
            } else {
                soundEvent = SoundEvents.ENTITY_MOOSHROOM_MILK;
            }

            this.playSound(soundEvent, 1.0F, 1.0F);
            return true;
        } else if (itemStack.getItem() == Items.SHEARS && this.getBreedingAge() >= 0) {
            this.world.addParticle(ParticleTypes.EXPLOSION, this.x, this.y + this.m_94915055() / 2.0F, this.z, 0.0, 0.0, 0.0);
            if (!this.world.isClient) {
                this.remove();
                CowEntity cowEntity = EntityType.COW.create(this.world);
                cowEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
                cowEntity.setHealth(this.getHealth());
                cowEntity.bodyYaw = this.bodyYaw;
                if (this.m_60429993()) {
                    cowEntity.setCustomName(this.getCustomName());
                }

                this.world.addEntity(cowEntity);

                for (int i = 0; i < 5; i++) {
                    this.world
                        .addEntity(
                            new ItemEntity(this.world, this.x, this.y + this.m_94915055(), this.z, new ItemStack(this.m_33043138().f_91506643.getBlock()))
                        );
                }

                itemStack.takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_93838015(interactionHand));
                this.playSound(SoundEvents.ENTITY_MOOSHROOM_SHEAR, 1.0F, 1.0F);
            }

            return true;
        } else {
            if (this.m_33043138() == MooshroomEntity.C_02369381.BROWN && itemStack.getItem().is(ItemTags.SMALL_FLOWERS)) {
                if (this.f_97274031 != null) {
                    for (int j = 0; j < 2; j++) {
                        this.world
                            .addParticle(
                                ParticleTypes.SMOKE,
                                this.x + this.random.nextFloat() / 2.0F,
                                this.y + this.m_94915055() / 2.0F,
                                this.z + this.random.nextFloat() / 2.0F,
                                0.0,
                                this.random.nextFloat() / 5.0F,
                                0.0
                            );
                    }
                } else {
                    Pair<StatusEffect, Integer> pair = this.m_46985525(itemStack);
                    if (!playerEntity.abilities.creativeMode) {
                        itemStack.decrease(1);
                    }

                    for (int k = 0; k < 4; k++) {
                        this.world
                            .addParticle(
                                ParticleTypes.EFFECT,
                                this.x + this.random.nextFloat() / 2.0F,
                                this.y + this.m_94915055() / 2.0F,
                                this.z + this.random.nextFloat() / 2.0F,
                                0.0,
                                this.random.nextFloat() / 5.0F,
                                0.0
                            );
                    }

                    this.f_97274031 = pair.getLeft();
                    this.f_71198481 = pair.getRight();
                    this.playSound(SoundEvents.ENTITY_MOOSHROOM_EAT, 2.0F, 1.0F);
                }
            }

            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putString("Type", this.m_33043138().f_65379475);
        if (this.f_97274031 != null) {
            nbtCompound.putByte("EffectId", (byte)StatusEffect.getId(this.f_97274031));
            nbtCompound.putInt("EffectDuration", this.f_71198481);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.m_03883779(MooshroomEntity.C_02369381.m_64290191(nbtCompound.getString("Type")));
        if (nbtCompound.contains("EffectId", 1)) {
            this.f_97274031 = StatusEffect.byId(nbtCompound.getByte("EffectId"));
        }

        if (nbtCompound.contains("EffectDuration", 3)) {
            this.f_71198481 = nbtCompound.getInt("EffectDuration");
        }
    }

    private Pair<StatusEffect, Integer> m_46985525(ItemStack itemStack) {
        FlowerBlock flowerBlock = (FlowerBlock)((BlockItem)itemStack.getItem()).getBlock();
        return Pair.of(flowerBlock.getEffect(), flowerBlock.getEffectDuration());
    }

    private void m_03883779(MooshroomEntity.C_02369381 c_02369381) {
        this.syncedData.set(f_83805720, c_02369381.f_65379475);
    }

    public MooshroomEntity.C_02369381 m_33043138() {
        return MooshroomEntity.C_02369381.m_64290191(this.syncedData.get(f_83805720));
    }

    public MooshroomEntity makeChild(PassiveEntity passiveEntity) {
        MooshroomEntity mooshroomEntity = EntityType.MOOSHROOM.create(this.world);
        mooshroomEntity.m_03883779(this.m_80434451((MooshroomEntity)passiveEntity));
        return mooshroomEntity;
    }

    private MooshroomEntity.C_02369381 m_80434451(MooshroomEntity mooshroomEntity) {
        MooshroomEntity.C_02369381 c_02369381 = this.m_33043138();
        MooshroomEntity.C_02369381 c_023693812 = mooshroomEntity.m_33043138();
        MooshroomEntity.C_02369381 c_023693813;
        if (c_02369381 == c_023693812 && this.random.nextInt(1024) == 0) {
            c_023693813 = c_02369381 == MooshroomEntity.C_02369381.BROWN ? MooshroomEntity.C_02369381.RED : MooshroomEntity.C_02369381.BROWN;
        } else {
            c_023693813 = this.random.nextBoolean() ? c_02369381 : c_023693812;
        }

        return c_023693813;
    }

    public enum C_02369381 {
        RED("red", Blocks.RED_MUSHROOM.defaultState()),
        BROWN("brown", Blocks.BROWN_MUSHROOM.defaultState());

        private final String f_65379475;
        private final BlockState f_91506643;

        C_02369381(String string, BlockState blockState) {
            this.f_65379475 = string;
            this.f_91506643 = blockState;
        }

        @Environment(EnvType.CLIENT)
        public BlockState m_50122928() {
            return this.f_91506643;
        }

        private static MooshroomEntity.C_02369381 m_64290191(String string) {
            for (MooshroomEntity.C_02369381 c_02369381 : values()) {
                if (c_02369381.f_65379475.equals(string)) {
                    return c_02369381;
                }
            }

            return RED;
        }
    }
}

