package net.minecraft.entity.living.mob.water;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.FollowSchoolLeaderGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class TropicalFishEntity extends FishEntity {
    private static final DataAttribute<Integer> VARIANT = SyncedData.registerSerializer(TropicalFishEntity.class, DataSerializers.INTEGER);
    private static final Identifier[] f_64919957 = new Identifier[]{
        new Identifier("textures/entity/fish/tropical_a.png"), new Identifier("textures/entity/fish/tropical_b.png")
    };
    private static final Identifier[] f_56866839 = new Identifier[]{
        new Identifier("textures/entity/fish/tropical_a_pattern_1.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_2.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_3.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_4.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_5.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_6.png")
    };
    private static final Identifier[] f_57791812 = new Identifier[]{
        new Identifier("textures/entity/fish/tropical_b_pattern_1.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_2.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_3.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_4.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_5.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_6.png")
    };
    public static final int[] f_85866863 = new int[]{
        m_05387608(1, 1, 1, 7),
        m_05387608(1, 0, 7, 7),
        m_05387608(0, 1, 7, 3),
        m_05387608(0, 4, 0, 7),
        m_05387608(0, 1, 11, 7),
        m_05387608(0, 0, 1, 0),
        m_05387608(0, 5, 6, 3),
        m_05387608(1, 3, 10, 4),
        m_05387608(1, 5, 0, 14),
        m_05387608(0, 5, 0, 4),
        m_05387608(1, 2, 0, 7),
        m_05387608(1, 5, 0, 1),
        m_05387608(0, 3, 9, 6),
        m_05387608(0, 4, 5, 3),
        m_05387608(1, 4, 14, 0),
        m_05387608(0, 2, 7, 14),
        m_05387608(1, 3, 14, 0),
        m_05387608(1, 0, 0, 4),
        m_05387608(0, 1, 14, 0),
        m_05387608(0, 1, 7, 0),
        m_05387608(1, 1, 4, 4),
        m_05387608(1, 4, 0, 3)
    };
    private static final String[][] f_92996291 = new String[][]{
        {"flopper", "stripey", "glitter", "blockfish", "betty", "clayfish"}, {"kob", "sunstreak", "snooper", "dasher", "brinely", "spotty"}
    };
    private boolean f_18774722 = true;

    private static int m_05387608(int i, int j, int k, int l) {
        return i & 0xFF | (j & 0xFF) << 8 | (k & 0xFF) << 16 | (l & 0xFF) << 24;
    }

    public TropicalFishEntity(World world) {
        super(EntityType.TROPICAL_FISH, world);
        this.setSize(0.5F, 0.4F);
    }

    @Environment(EnvType.CLIENT)
    public static String m_26431852(int i) {
        return "entity.minecraft.tropical_fish.predefined." + i;
    }

    @Environment(EnvType.CLIENT)
    public static DyeColor m_07739287(int i) {
        return DyeColor.byId(m_86930848(i));
    }

    @Environment(EnvType.CLIENT)
    public static DyeColor m_11471927(int i) {
        return DyeColor.byId(m_37641674(i));
    }

    @Environment(EnvType.CLIENT)
    public static String m_10843917(int i) {
        int j = m_37790506(i);
        int k = m_49061658(i);
        return "entity.minecraft.tropical_fish.type." + f_92996291[j][k];
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(VARIANT, 0);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Variant", this.getVariant());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setVariant(nbtCompound.getInt("Variant"));
    }

    public void setVariant(int i) {
        this.syncedData.set(VARIANT, i);
    }

    @Override
    public boolean m_47978575(int i) {
        return !this.f_18774722;
    }

    public int getVariant() {
        return this.syncedData.get(VARIANT);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(5, new FollowSchoolLeaderGoal(this));
    }

    @Override
    protected void m_67796538(ItemStack itemStack) {
        super.m_67796538(itemStack);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt();
        nbtCompound.putInt("BucketVariantTag", this.getVariant());
    }

    @Override
    protected ItemStack getBucketItem() {
        return new ItemStack(Items.TROPICAL_FISH_BUCKET);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.TROPICAL_FISH;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_TROPICAL_FISH_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_TROPICAL_FISH_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_TROPICAL_FISH_HURT;
    }

    @Override
    protected SoundEvent getFlopSOund() {
        return SoundEvents.ENTITY_TROPICAL_FISH_FLOP;
    }

    @Environment(EnvType.CLIENT)
    private static int m_86930848(int i) {
        return (i & 0xFF0000) >> 16;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_99072952() {
        return DyeColor.byId(m_86930848(this.getVariant())).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    private static int m_37641674(int i) {
        return (i & 0xFF000000) >> 24;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_73893010() {
        return DyeColor.byId(m_37641674(this.getVariant())).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    public static int m_37790506(int i) {
        return Math.min(i & 0xFF, 1);
    }

    @Environment(EnvType.CLIENT)
    public int m_35086981() {
        return m_37790506(this.getVariant());
    }

    @Environment(EnvType.CLIENT)
    private static int m_49061658(int i) {
        return Math.min((i & 0xFF00) >> 8, 5);
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_37487871() {
        return m_37790506(this.getVariant()) == 0 ? f_56866839[m_49061658(this.getVariant())] : f_57791812[m_49061658(this.getVariant())];
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_52418422() {
        return f_64919957[m_37790506(this.getVariant())];
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound) {
        entityData = super.initialize(localDifficulty, entityData, nbtCompound);
        if (nbtCompound != null && nbtCompound.contains("BucketVariantTag", 3)) {
            this.setVariant(nbtCompound.getInt("BucketVariantTag"));
            return entityData;
        }

        int i;
        int j;
        int k;
        int l;
        if (entityData instanceof TropicalFishEntity.C_39453776) {
            TropicalFishEntity.C_39453776 c_39453776 = (TropicalFishEntity.C_39453776)entityData;
            i = c_39453776.f_92359934;
            j = c_39453776.f_97099141;
            k = c_39453776.f_26490677;
            l = c_39453776.f_69069854;
        } else if (this.random.nextFloat() < 0.9) {
            int m = f_85866863[this.random.nextInt(f_85866863.length)];
            i = m & 0xFF;
            j = (m & 0xFF00) >> 8;
            k = (m & 0xFF0000) >> 16;
            l = (m & 0xFF000000) >> 24;
            entityData = new TropicalFishEntity.C_39453776(i, j, k, l);
        } else {
            this.f_18774722 = false;
            i = this.random.nextInt(2);
            j = this.random.nextInt(6);
            k = this.random.nextInt(15);
            l = this.random.nextInt(15);
        }

        this.setVariant(i | j << 8 | k << 16 | l << 24);
        return entityData;
    }

    static class C_39453776 implements EntityData {
        private final int f_92359934;
        private final int f_97099141;
        private final int f_26490677;
        private final int f_69069854;

        private C_39453776(int i, int j, int k, int l) {
            this.f_92359934 = i;
            this.f_97099141 = j;
            this.f_26490677 = k;
            this.f_69069854 = l;
        }
    }
}

