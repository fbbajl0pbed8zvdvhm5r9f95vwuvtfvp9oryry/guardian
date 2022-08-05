package net.minecraft.world.entity.animal;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class TropicalFish extends AbstractSchoolingFish {
    public static final String BUCKET_VARIANT_TAG = "BucketVariantTag";
    private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(TropicalFish.class, EntityDataSerializers.INT);
    public static final int BASE_SMALL = 0;
    public static final int BASE_LARGE = 1;
    private static final int BASES = 2;
    private static final ResourceLocation[] BASE_TEXTURE_LOCATIONS = new ResourceLocation[]{
        new ResourceLocation("textures/entity/fish/tropical_a.png"), new ResourceLocation("textures/entity/fish/tropical_b.png")
    };
    private static final ResourceLocation[] PATTERN_A_TEXTURE_LOCATIONS = new ResourceLocation[]{
        new ResourceLocation("textures/entity/fish/tropical_a_pattern_1.png"),
        new ResourceLocation("textures/entity/fish/tropical_a_pattern_2.png"),
        new ResourceLocation("textures/entity/fish/tropical_a_pattern_3.png"),
        new ResourceLocation("textures/entity/fish/tropical_a_pattern_4.png"),
        new ResourceLocation("textures/entity/fish/tropical_a_pattern_5.png"),
        new ResourceLocation("textures/entity/fish/tropical_a_pattern_6.png")
    };
    private static final ResourceLocation[] PATTERN_B_TEXTURE_LOCATIONS = new ResourceLocation[]{
        new ResourceLocation("textures/entity/fish/tropical_b_pattern_1.png"),
        new ResourceLocation("textures/entity/fish/tropical_b_pattern_2.png"),
        new ResourceLocation("textures/entity/fish/tropical_b_pattern_3.png"),
        new ResourceLocation("textures/entity/fish/tropical_b_pattern_4.png"),
        new ResourceLocation("textures/entity/fish/tropical_b_pattern_5.png"),
        new ResourceLocation("textures/entity/fish/tropical_b_pattern_6.png")
    };
    private static final int PATTERNS = 6;
    private static final int COLORS = 15;
    public static final int[] COMMON_VARIANTS = new int[]{
        calculateVariant(TropicalFish.Pattern.STRIPEY, DyeColor.ORANGE, DyeColor.GRAY),
        calculateVariant(TropicalFish.Pattern.FLOPPER, DyeColor.GRAY, DyeColor.GRAY),
        calculateVariant(TropicalFish.Pattern.FLOPPER, DyeColor.GRAY, DyeColor.BLUE),
        calculateVariant(TropicalFish.Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.GRAY),
        calculateVariant(TropicalFish.Pattern.SUNSTREAK, DyeColor.BLUE, DyeColor.GRAY),
        calculateVariant(TropicalFish.Pattern.KOB, DyeColor.ORANGE, DyeColor.WHITE),
        calculateVariant(TropicalFish.Pattern.SPOTTY, DyeColor.PINK, DyeColor.LIGHT_BLUE),
        calculateVariant(TropicalFish.Pattern.BLOCKFISH, DyeColor.PURPLE, DyeColor.YELLOW),
        calculateVariant(TropicalFish.Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.RED),
        calculateVariant(TropicalFish.Pattern.SPOTTY, DyeColor.WHITE, DyeColor.YELLOW),
        calculateVariant(TropicalFish.Pattern.GLITTER, DyeColor.WHITE, DyeColor.GRAY),
        calculateVariant(TropicalFish.Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.ORANGE),
        calculateVariant(TropicalFish.Pattern.DASHER, DyeColor.CYAN, DyeColor.PINK),
        calculateVariant(TropicalFish.Pattern.BRINELY, DyeColor.LIME, DyeColor.LIGHT_BLUE),
        calculateVariant(TropicalFish.Pattern.BETTY, DyeColor.RED, DyeColor.WHITE),
        calculateVariant(TropicalFish.Pattern.SNOOPER, DyeColor.GRAY, DyeColor.RED),
        calculateVariant(TropicalFish.Pattern.BLOCKFISH, DyeColor.RED, DyeColor.WHITE),
        calculateVariant(TropicalFish.Pattern.FLOPPER, DyeColor.WHITE, DyeColor.YELLOW),
        calculateVariant(TropicalFish.Pattern.KOB, DyeColor.RED, DyeColor.WHITE),
        calculateVariant(TropicalFish.Pattern.SUNSTREAK, DyeColor.GRAY, DyeColor.WHITE),
        calculateVariant(TropicalFish.Pattern.DASHER, DyeColor.CYAN, DyeColor.YELLOW),
        calculateVariant(TropicalFish.Pattern.FLOPPER, DyeColor.YELLOW, DyeColor.YELLOW)
    };
    private boolean isSchool = true;

    private static int calculateVariant(TropicalFish.Pattern pattern, DyeColor baseColor, DyeColor patternColor) {
        return pattern.getBase() & 0xFF | (pattern.getIndex() & 0xFF) << 8 | (baseColor.getId() & 0xFF) << 16 | (patternColor.getId() & 0xFF) << 24;
    }

    public TropicalFish(EntityType<? extends TropicalFish> entityType, Level level) {
        super(entityType, level);
    }

    public static String getPredefinedName(int variantId) {
        return "entity.minecraft.tropical_fish.predefined." + variantId;
    }

    public static DyeColor getBaseColor(int variantId) {
        return DyeColor.byId(getBaseColorIdx(variantId));
    }

    public static DyeColor getPatternColor(int variantId) {
        return DyeColor.byId(getPatternColorIdx(variantId));
    }

    public static String getFishTypeName(int variantId) {
        int i = getBaseVariant(variantId);
        int j = getPatternVariant(variantId);
        return "entity.minecraft.tropical_fish.type." + TropicalFish.Pattern.getPatternName(i, j);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Variant", this.getVariant());
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setVariant(compound.getInt("Variant"));
    }

    public void setVariant(int variantId) {
        this.entityData.set(DATA_ID_TYPE_VARIANT, variantId);
    }

    @Override
    public boolean isMaxGroupSizeReached(int size) {
        return !this.isSchool;
    }

    public int getVariant() {
        return this.entityData.get(DATA_ID_TYPE_VARIANT);
    }

    @Override
    public void saveToBucketTag(ItemStack stack) {
        super.saveToBucketTag(stack);
        CompoundTag compoundTag = stack.getOrCreateTag();
        compoundTag.putInt("BucketVariantTag", this.getVariant());
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.TROPICAL_FISH_BUCKET);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.TROPICAL_FISH_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TROPICAL_FISH_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.TROPICAL_FISH_HURT;
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.TROPICAL_FISH_FLOP;
    }

    private static int getBaseColorIdx(int variantId) {
        return (variantId & 0xFF0000) >> 16;
    }

    public float[] getBaseColor() {
        return DyeColor.byId(getBaseColorIdx(this.getVariant())).getTextureDiffuseColors();
    }

    private static int getPatternColorIdx(int variantId) {
        return (variantId & 0xFF000000) >> 24;
    }

    public float[] getPatternColor() {
        return DyeColor.byId(getPatternColorIdx(this.getVariant())).getTextureDiffuseColors();
    }

    public static int getBaseVariant(int variantId) {
        return Math.min(variantId & 0xFF, 1);
    }

    public int getBaseVariant() {
        return getBaseVariant(this.getVariant());
    }

    private static int getPatternVariant(int variantId) {
        return Math.min((variantId & 0xFF00) >> 8, 5);
    }

    public ResourceLocation getPatternTextureLocation() {
        return getBaseVariant(this.getVariant()) == 0
            ? PATTERN_A_TEXTURE_LOCATIONS[getPatternVariant(this.getVariant())]
            : PATTERN_B_TEXTURE_LOCATIONS[getPatternVariant(this.getVariant())];
    }

    public ResourceLocation getBaseTextureLocation() {
        return BASE_TEXTURE_LOCATIONS[getBaseVariant(this.getVariant())];
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag
    ) {
        spawnData = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        if (reason == MobSpawnType.BUCKET && dataTag != null && dataTag.contains("BucketVariantTag", 3)) {
            this.setVariant(dataTag.getInt("BucketVariantTag"));
            return spawnData;
        }

        RandomSource randomSource = level.getRandom();
        int i;
        int j;
        int k;
        int l;
        if (spawnData instanceof TropicalFish.TropicalFishGroupData tropicalFishGroupData) {
            i = tropicalFishGroupData.base;
            j = tropicalFishGroupData.pattern;
            k = tropicalFishGroupData.baseColor;
            l = tropicalFishGroupData.patternColor;
        } else if (randomSource.nextFloat() < 0.9) {
            int m = Util.getRandom(COMMON_VARIANTS, randomSource);
            i = m & 0xFF;
            j = (m & 0xFF00) >> 8;
            k = (m & 0xFF0000) >> 16;
            l = (m & 0xFF000000) >> 24;
            spawnData = new TropicalFish.TropicalFishGroupData(this, i, j, k, l);
        } else {
            this.isSchool = false;
            i = randomSource.nextInt(2);
            j = randomSource.nextInt(6);
            k = randomSource.nextInt(15);
            l = randomSource.nextInt(15);
        }

        this.setVariant(i | j << 8 | k << 16 | l << 24);
        return spawnData;
    }

    public static boolean checkTropicalFishSpawnRules(
        EntityType<TropicalFish> tropicalFish, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
    ) {
        return level.getFluidState(pos.below()).is(FluidTags.WATER)
            && level.getBlockState(pos.above()).is(Blocks.WATER)
            && (
                level.getBiome(pos).is(BiomeTags.ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT)
                    || WaterAnimal.checkSurfaceWaterAnimalSpawnRules(tropicalFish, level, spawnType, pos, random)
            );
    }

    enum Pattern {
        KOB(0, 0),
        SUNSTREAK(0, 1),
        SNOOPER(0, 2),
        DASHER(0, 3),
        BRINELY(0, 4),
        SPOTTY(0, 5),
        FLOPPER(1, 0),
        STRIPEY(1, 1),
        GLITTER(1, 2),
        BLOCKFISH(1, 3),
        BETTY(1, 4),
        CLAYFISH(1, 5);

        private final int base;
        private final int index;
        private static final TropicalFish.Pattern[] VALUES = values();

        Pattern(int base, int index) {
            this.base = base;
            this.index = index;
        }

        public int getBase() {
            return this.base;
        }

        public int getIndex() {
            return this.index;
        }

        public static String getPatternName(int baseVariant, int patternVariant) {
            return VALUES[patternVariant + 6 * baseVariant].getName();
        }

        public String getName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    static class TropicalFishGroupData extends AbstractSchoolingFish.SchoolSpawnGroupData {
        final int base;
        final int pattern;
        final int baseColor;
        final int patternColor;

        TropicalFishGroupData(TropicalFish fish, int base, int pattern, int baseColor, int patternColor) {
            super(fish);
            this.base = base;
            this.pattern = pattern;
            this.baseColor = baseColor;
            this.patternColor = patternColor;
        }
    }
}

