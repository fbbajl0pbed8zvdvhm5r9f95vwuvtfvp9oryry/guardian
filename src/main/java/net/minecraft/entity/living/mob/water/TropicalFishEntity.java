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
    private static final int[] f_85866863 = new int[]{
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
        m_05387608(0, 1, 0, 0),
        m_05387608(0, 0, 14, 0),
        m_05387608(1, 1, 4, 4),
        m_05387608(0, 3, 0, 7)
    };
    private boolean f_18774722 = true;

    private static int m_05387608(int i, int j, int k, int l) {
        return i & 0xFF | (j & 0xFF) << 8 | (k & 0xFF) << 16 | (l & 0xFF) << 24;
    }

    public TropicalFishEntity(World world) {
        super(EntityType.TROPICAL_FISH, world);
        this.setSize(0.5F, 0.4F);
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
    private int m_86930848() {
        return (this.getVariant() & 0xFF0000) >> 16;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_99072952() {
        return DyeColor.byId(this.m_86930848()).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    private int m_37641674() {
        return (this.getVariant() & 0xFF000000) >> 24;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_73893010() {
        return DyeColor.byId(this.m_37641674()).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    public int m_35086981() {
        return Math.min(this.getVariant() & 0xFF, 1);
    }

    @Environment(EnvType.CLIENT)
    private int m_49061658() {
        return Math.min((this.getVariant() & 0xFF00) >> 8, 5);
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_37487871() {
        return this.m_35086981() == 0 ? f_56866839[this.m_49061658()] : f_57791812[this.m_49061658()];
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_52418422() {
        return f_64919957[this.m_35086981()];
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable ItemStack itemStack) {
        entityData = super.initialize(localDifficulty, entityData, itemStack);
        if (itemStack != null) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null && nbtCompound.contains("BucketVariantTag", 3)) {
                this.setVariant(nbtCompound.getInt("BucketVariantTag"));
                return entityData;
            }
        }

        int j;
        int k;
        int l;
        int i;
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

