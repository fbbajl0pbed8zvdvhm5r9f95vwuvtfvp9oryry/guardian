package net.minecraft.entity.living.mob.passive.animal;

import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class HorseEntity extends HorseBaseEntity {
    private static final UUID HORSE_ARMOR_BONUS_ID = UUID.fromString("556E1665-8B10-40C8-8F9D-CF9B1667F295");
    private static final DataAttribute<Integer> HORSE_VARIANT = SyncedData.registerSerializer(HorseEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> HORSE_ARMOR = SyncedData.registerSerializer(HorseEntity.class, DataSerializers.INTEGER);
    private static final String[] HORSE_TEXTURE_PATHS = new String[]{
        "textures/entity/horse/horse_white.png",
        "textures/entity/horse/horse_creamy.png",
        "textures/entity/horse/horse_chestnut.png",
        "textures/entity/horse/horse_brown.png",
        "textures/entity/horse/horse_black.png",
        "textures/entity/horse/horse_gray.png",
        "textures/entity/horse/horse_darkbrown.png"
    };
    private static final String[] HORSE_TEXTURES_SHORT = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
    private static final String[] HORSE_MARKING_PATHS = new String[]{
        null,
        "textures/entity/horse/horse_markings_white.png",
        "textures/entity/horse/horse_markings_whitefield.png",
        "textures/entity/horse/horse_markings_whitedots.png",
        "textures/entity/horse/horse_markings_blackdots.png"
    };
    private static final String[] HORSE_MARKING_SHORT = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
    private String texturePrefix;
    private final String[] textures = new String[3];

    public HorseEntity(World world) {
        super(EntityType.HORSE, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(HORSE_VARIANT, 0);
        this.syncedData.register(HORSE_ARMOR, HorseArmorTier.NONE.getId());
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        HorseBaseEntity.registerSchema(dataFixerUpper, "horse");
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("horse", "ArmorItem"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Variant", this.getVariant());
        if (!this.inventory.getItem(1).isEmpty()) {
            nbtCompound.put("ArmorItem", this.inventory.getItem(1).writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setVariant(nbtCompound.getInt("Variant"));
        if (nbtCompound.contains("ArmorItem", 10)) {
            ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("ArmorItem"));
            if (!itemStack.isEmpty() && HorseArmorTier.isArmor(itemStack.getItem())) {
                this.inventory.setItem(1, itemStack);
            }
        }

        this.updateSaddle();
    }

    public void setVariant(int i) {
        this.syncedData.set(HORSE_VARIANT, i);
        this.resetPrefix();
    }

    public int getVariant() {
        return this.syncedData.get(HORSE_VARIANT);
    }

    private void resetPrefix() {
        this.texturePrefix = null;
    }

    @Environment(EnvType.CLIENT)
    private void setTexturePaths() {
        int i = this.getVariant();
        int j = (i & 0xFF) % 7;
        int k = ((i & 0xFF00) >> 8) % 5;
        HorseArmorTier horseArmorTier = this.getArmorTier();
        this.textures[0] = HORSE_TEXTURE_PATHS[j];
        this.textures[1] = HORSE_MARKING_PATHS[k];
        this.textures[2] = horseArmorTier.getTexturePath();
        this.texturePrefix = "horse/" + HORSE_TEXTURES_SHORT[j] + HORSE_MARKING_SHORT[k] + horseArmorTier.getKey();
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        if (this.texturePrefix == null) {
            this.setTexturePaths();
        }

        return this.texturePrefix;
    }

    @Environment(EnvType.CLIENT)
    public String[] getVariantTextures() {
        if (this.texturePrefix == null) {
            this.setTexturePaths();
        }

        return this.textures;
    }

    @Override
    protected void updateSaddle() {
        super.updateSaddle();
        this.setArmorTier(this.inventory.getItem(1));
    }

    public void setArmorTier(ItemStack itemStack) {
        HorseArmorTier horseArmorTier = HorseArmorTier.byItem(itemStack);
        this.syncedData.set(HORSE_ARMOR, horseArmorTier.getId());
        this.resetPrefix();
        if (!this.world.isClient) {
            this.getAttribute(EntityAttributes.ARMOR).removeModifier(HORSE_ARMOR_BONUS_ID);
            int i = horseArmorTier.getBonus();
            if (i != 0) {
                this.getAttribute(EntityAttributes.ARMOR)
                    .addModifier(new AttributeModifier(HORSE_ARMOR_BONUS_ID, "Horse armor bonus", i, 0).setSerialized(false));
            }
        }
    }

    public HorseArmorTier getArmorTier() {
        return HorseArmorTier.byId(this.syncedData.get(HORSE_ARMOR));
    }

    @Override
    public void onInventoryChanged(Inventory inventory) {
        HorseArmorTier horseArmorTier = this.getArmorTier();
        super.onInventoryChanged(inventory);
        HorseArmorTier horseArmorTier2 = this.getArmorTier();
        if (this.ticks > 20 && horseArmorTier != horseArmorTier2 && horseArmorTier2 != HorseArmorTier.NONE) {
            this.playSound(SoundEvents.ENTITY_HORSE_ARMOR, 0.5F, 1.0F);
        }
    }

    @Override
    protected void playWalkSound(BlockSounds blockSounds) {
        super.playWalkSound(blockSounds);
        if (this.random.nextInt(10) == 0) {
            this.playSound(SoundEvents.ENTITY_HORSE_BREATHE, blockSounds.getVolume() * 0.6F, blockSounds.getPitch());
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(this.getChildHealthBonus());
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(this.getMovementSpeedBonus());
        this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(this.getChildJumpStrengthBonus());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient && this.syncedData.isDirty()) {
            this.syncedData.markClean();
            this.resetPrefix();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        super.getAmbientSound();
        return SoundEvents.ENTITY_HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        super.getDeathSound();
        return SoundEvents.ENTITY_HORSE_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        super.getHurtSound(damageSource);
        return SoundEvents.ENTITY_HORSE_HURT;
    }

    @Override
    protected SoundEvent getAngrySound() {
        super.getAngrySound();
        return SoundEvents.ENTITY_HORSE_ANGRY;
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.HORSE;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = !itemStack.isEmpty();
        if (bl && itemStack.getItem() instanceof SpawnEggItem) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (!this.isBaby()) {
            if (this.isTame() && playerEntity.isSneaking()) {
                this.openInventory(playerEntity);
                return true;
            }

            if (this.hasPassengers()) {
                return super.interactMob(playerEntity, interactionHand);
            }
        }

        if (!bl) {
            if (this.isBaby()) {
                return super.interactMob(playerEntity, interactionHand);
            }

            this.putPlayerOnBack(playerEntity);
        } else {
            if (this.receiveFood(playerEntity, itemStack)) {
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }

                return true;
            }

            if (itemStack.interact(playerEntity, this, interactionHand)) {
                return true;
            }

            if (!this.isTame()) {
                this.playAngrySound();
                return true;
            }

            boolean bl2 = HorseArmorTier.byItem(itemStack) != HorseArmorTier.NONE;
            boolean bl3 = !this.isBaby() && !this.isSaddled() && itemStack.getItem() == Items.SADDLE;
            if (bl2 || bl3) {
                this.openInventory(playerEntity);
                return true;
            }
        }

        return true;
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        if (animalEntity == this) {
            return false;
        } else {
            return !(animalEntity instanceof DonkeyEntity) && !(animalEntity instanceof HorseEntity)
                ? false
                : this.canBreed() && ((HorseBaseEntity)animalEntity).canBreed();
        }
    }

    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        HorseBaseEntity horseBaseEntity;
        if (passiveEntity instanceof DonkeyEntity) {
            horseBaseEntity = new MuleEntity(this.world);
        } else {
            HorseEntity horseEntity = (HorseEntity)passiveEntity;
            horseBaseEntity = new HorseEntity(this.world);
            int i = this.random.nextInt(9);
            int j;
            if (i < 4) {
                j = this.getVariant() & 0xFF;
            } else if (i < 8) {
                j = horseEntity.getVariant() & 0xFF;
            } else {
                j = this.random.nextInt(7);
            }

            int m = this.random.nextInt(5);
            if (m < 2) {
                j |= this.getVariant() & 0xFF00;
            } else if (m < 4) {
                j |= horseEntity.getVariant() & 0xFF00;
            } else {
                j |= this.random.nextInt(5) << 8 & 0xFF00;
            }

            ((HorseEntity)horseBaseEntity).setVariant(j);
        }

        this.setChildAttributes(passiveEntity, horseBaseEntity);
        return horseBaseEntity;
    }

    @Override
    public boolean hasArmorSlot() {
        return true;
    }

    @Override
    public boolean isHorseArmor(ItemStack itemStack) {
        return HorseArmorTier.isArmor(itemStack.getItem());
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable ItemStack itemStack) {
        entityData = super.initialize(localDifficulty, entityData, itemStack);
        int i;
        if (entityData instanceof HorseEntity.Data) {
            i = ((HorseEntity.Data)entityData).variant;
        } else {
            i = this.random.nextInt(7);
            entityData = new HorseEntity.Data(i);
        }

        this.setVariant(i | this.random.nextInt(5) << 8);
        return entityData;
    }

    public static class Data implements EntityData {
        public int variant;

        public Data(int i) {
            this.variant = i;
        }
    }
}

