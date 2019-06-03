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
import net.minecraft.unmapped.C_6558498;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import org.apache.commons.lang3.tuple.Pair;

public class MooshroomEntity extends CowEntity {
    private static final DataAttribute<String> f_2272391 = SyncedData.registerSerializer(MooshroomEntity.class, DataSerializers.STRING);
    private StatusEffect f_6717830;
    private int f_3401419;
    private UUID f_2123029;

    public MooshroomEntity(EntityType<? extends MooshroomEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return worldView.getBlockState(blockPos.down()).getBlock() == Blocks.MYCELIUM ? 10.0F : worldView.getBrightness(blockPos) - 0.5F;
    }

    public static boolean m_1290915(EntityType<MooshroomEntity> entityType, WorldAccess worldAccess, C_6558498 c_6558498, BlockPos blockPos, Random random) {
        return worldAccess.getBlockState(blockPos.down()).getBlock() == Blocks.MYCELIUM && worldAccess.getLight(blockPos, 0) > 8;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        UUID uUID = lightningBoltEntity.getUuid();
        if (!uUID.equals(this.f_2123029)) {
            this.m_5880294(this.m_0712049() == MooshroomEntity.C_9771096.f_3103209 ? MooshroomEntity.C_9771096.f_7931993 : MooshroomEntity.C_9771096.f_3103209);
            this.f_2123029 = uUID;
            this.playSound(SoundEvents.f_6074131, 2.0F, 1.0F);
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_2272391, MooshroomEntity.C_9771096.f_3103209.f_0845717);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.BOWL && this.getBreedingAge() >= 0 && !playerEntity.abilities.creativeMode) {
            itemStack.decrease(1);
            boolean bl = false;
            ItemStack itemStack2;
            if (this.f_6717830 != null) {
                bl = true;
                itemStack2 = new ItemStack(Items.SUSPICIOUS_STEW);
                SuspiciousStewItem.addEffectToItem(itemStack2, this.f_6717830, this.f_3401419);
                this.f_6717830 = null;
                this.f_3401419 = 0;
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
                soundEvent = SoundEvents.f_7179764;
            } else {
                soundEvent = SoundEvents.f_4586331;
            }

            this.playSound(soundEvent, 1.0F, 1.0F);
            return true;
        } else if (itemStack.getItem() == Items.SHEARS && this.getBreedingAge() >= 0) {
            this.world.addParticle(ParticleTypes.EXPLOSION, this.x, this.y + this.m_1368493() / 2.0F, this.z, 0.0, 0.0, 0.0);
            if (!this.world.isClient) {
                this.remove();
                CowEntity cowEntity = EntityType.COW.create(this.world);
                cowEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
                cowEntity.setHealth(this.getHealth());
                cowEntity.bodyYaw = this.bodyYaw;
                if (this.m_4298313()) {
                    cowEntity.setCustomName(this.getCustomName());
                }

                this.world.addEntity(cowEntity);

                for (int i = 0; i < 5; i++) {
                    this.world
                        .addEntity(new ItemEntity(this.world, this.x, this.y + this.m_1368493(), this.z, new ItemStack(this.m_0712049().f_7798198.getBlock())));
                }

                itemStack.takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_0031623(interactionHand));
                this.playSound(SoundEvents.ENTITY_MOOSHROOM_SHEAR, 1.0F, 1.0F);
            }

            return true;
        } else {
            if (this.m_0712049() == MooshroomEntity.C_9771096.f_7931993 && itemStack.getItem().is(ItemTags.f_2147526)) {
                if (this.f_6717830 != null) {
                    for (int j = 0; j < 2; j++) {
                        this.world
                            .addParticle(
                                ParticleTypes.SMOKE,
                                this.x + this.random.nextFloat() / 2.0F,
                                this.y + this.m_1368493() / 2.0F,
                                this.z + this.random.nextFloat() / 2.0F,
                                0.0,
                                this.random.nextFloat() / 5.0F,
                                0.0
                            );
                    }
                } else {
                    Pair<StatusEffect, Integer> pair = this.m_2029426(itemStack);
                    if (!playerEntity.abilities.creativeMode) {
                        itemStack.decrease(1);
                    }

                    for (int k = 0; k < 4; k++) {
                        this.world
                            .addParticle(
                                ParticleTypes.EFFECT,
                                this.x + this.random.nextFloat() / 2.0F,
                                this.y + this.m_1368493() / 2.0F,
                                this.z + this.random.nextFloat() / 2.0F,
                                0.0,
                                this.random.nextFloat() / 5.0F,
                                0.0
                            );
                    }

                    this.f_6717830 = pair.getLeft();
                    this.f_3401419 = pair.getRight();
                    this.playSound(SoundEvents.f_2454621, 2.0F, 1.0F);
                }
            }

            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putString("Type", this.m_0712049().f_0845717);
        if (this.f_6717830 != null) {
            nbtCompound.putByte("EffectId", (byte)StatusEffect.getId(this.f_6717830));
            nbtCompound.putInt("EffectDuration", this.f_3401419);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.m_5880294(MooshroomEntity.C_9771096.m_8234258(nbtCompound.getString("Type")));
        if (nbtCompound.contains("EffectId", 1)) {
            this.f_6717830 = StatusEffect.byId(nbtCompound.getByte("EffectId"));
        }

        if (nbtCompound.contains("EffectDuration", 3)) {
            this.f_3401419 = nbtCompound.getInt("EffectDuration");
        }
    }

    private Pair<StatusEffect, Integer> m_2029426(ItemStack itemStack) {
        FlowerBlock flowerBlock = (FlowerBlock)((BlockItem)itemStack.getItem()).getBlock();
        return Pair.of(flowerBlock.getEffect(), flowerBlock.getEffectDuration());
    }

    private void m_5880294(MooshroomEntity.C_9771096 c_9771096) {
        this.syncedData.set(f_2272391, c_9771096.f_0845717);
    }

    public MooshroomEntity.C_9771096 m_0712049() {
        return MooshroomEntity.C_9771096.m_8234258(this.syncedData.get(f_2272391));
    }

    public MooshroomEntity makeChild(PassiveEntity passiveEntity) {
        MooshroomEntity mooshroomEntity = EntityType.MOOSHROOM.create(this.world);
        mooshroomEntity.m_5880294(this.m_6284744((MooshroomEntity)passiveEntity));
        return mooshroomEntity;
    }

    private MooshroomEntity.C_9771096 m_6284744(MooshroomEntity mooshroomEntity) {
        MooshroomEntity.C_9771096 c_9771096 = this.m_0712049();
        MooshroomEntity.C_9771096 c_97710962 = mooshroomEntity.m_0712049();
        MooshroomEntity.C_9771096 c_97710963;
        if (c_9771096 == c_97710962 && this.random.nextInt(1024) == 0) {
            c_97710963 = c_9771096 == MooshroomEntity.C_9771096.f_7931993 ? MooshroomEntity.C_9771096.f_3103209 : MooshroomEntity.C_9771096.f_7931993;
        } else {
            c_97710963 = this.random.nextBoolean() ? c_9771096 : c_97710962;
        }

        return c_97710963;
    }

    public enum C_9771096 {
        f_3103209("red", Blocks.RED_MUSHROOM.defaultState()),
        f_7931993("brown", Blocks.BROWN_MUSHROOM.defaultState());

        private final String f_0845717;
        private final BlockState f_7798198;

        C_9771096(String string, BlockState blockState) {
            this.f_0845717 = string;
            this.f_7798198 = blockState;
        }

        @Environment(EnvType.CLIENT)
        public BlockState m_1477034() {
            return this.f_7798198;
        }

        private static MooshroomEntity.C_9771096 m_8234258(String string) {
            for (MooshroomEntity.C_9771096 c_9771096 : values()) {
                if (c_9771096.f_0845717.equals(string)) {
                    return c_9771096;
                }
            }

            return f_3103209;
        }
    }
}

