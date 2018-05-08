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
    private static final Identifier[] f_7954575 = new Identifier[]{
        new Identifier("textures/entity/fish/tropical_a.png"), new Identifier("textures/entity/fish/tropical_b.png")
    };
    private static final Identifier[] f_5519437 = new Identifier[]{
        new Identifier("textures/entity/fish/tropical_a_pattern_1.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_2.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_3.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_4.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_5.png"),
        new Identifier("textures/entity/fish/tropical_a_pattern_6.png")
    };
    private static final Identifier[] f_6614638 = new Identifier[]{
        new Identifier("textures/entity/fish/tropical_b_pattern_1.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_2.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_3.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_4.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_5.png"),
        new Identifier("textures/entity/fish/tropical_b_pattern_6.png")
    };
    private static final int[] f_8774545 = new int[]{
        m_1225011(1, 1, 1, 7),
        m_1225011(1, 0, 7, 7),
        m_1225011(0, 1, 7, 3),
        m_1225011(0, 4, 0, 7),
        m_1225011(0, 1, 11, 7),
        m_1225011(0, 0, 1, 0),
        m_1225011(0, 5, 6, 3),
        m_1225011(1, 3, 10, 4),
        m_1225011(1, 5, 0, 14),
        m_1225011(0, 5, 0, 4),
        m_1225011(1, 2, 0, 7),
        m_1225011(1, 5, 0, 1),
        m_1225011(0, 3, 9, 6),
        m_1225011(0, 4, 5, 3),
        m_1225011(1, 4, 14, 0),
        m_1225011(0, 2, 7, 14),
        m_1225011(1, 3, 14, 0),
        m_1225011(1, 0, 0, 4),
        m_1225011(0, 1, 0, 0),
        m_1225011(0, 0, 14, 0),
        m_1225011(1, 1, 4, 4),
        m_1225011(0, 3, 0, 7)
    };
    private boolean f_1034021 = true;

    private static int m_1225011(int i, int j, int k, int l) {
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
    public boolean m_9030885(int i) {
        return !this.f_1034021;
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
    protected void m_1493218(ItemStack itemStack) {
        super.m_1493218(itemStack);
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
    private int m_5775169() {
        return (this.getVariant() & 0xFF0000) >> 16;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_5858654() {
        return DyeColor.byId(this.m_5775169()).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    private int m_6723775() {
        return (this.getVariant() & 0xFF000000) >> 24;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_1563534() {
        return DyeColor.byId(this.m_6723775()).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    public int m_4999705() {
        return Math.min(this.getVariant() & 0xFF, 1);
    }

    @Environment(EnvType.CLIENT)
    private int m_6438600() {
        return Math.min((this.getVariant() & 0xFF00) >> 8, 5);
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_0504919() {
        return this.m_4999705() == 0 ? f_5519437[this.m_6438600()] : f_6614638[this.m_6438600()];
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_3933280() {
        return f_7954575[this.m_4999705()];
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
        if (entityData instanceof TropicalFishEntity.C_6010945) {
            TropicalFishEntity.C_6010945 c_6010945 = (TropicalFishEntity.C_6010945)entityData;
            i = c_6010945.f_0215100;
            j = c_6010945.f_1226448;
            k = c_6010945.f_4764186;
            l = c_6010945.f_2336861;
        } else if (this.random.nextFloat() < 0.9) {
            int m = f_8774545[this.random.nextInt(f_8774545.length)];
            i = m & 0xFF;
            j = (m & 0xFF00) >> 8;
            k = (m & 0xFF0000) >> 16;
            l = (m & 0xFF000000) >> 24;
            entityData = new TropicalFishEntity.C_6010945(i, j, k, l);
        } else {
            this.f_1034021 = false;
            i = this.random.nextInt(2);
            j = this.random.nextInt(6);
            k = this.random.nextInt(15);
            l = this.random.nextInt(15);
        }

        this.setVariant(i | j << 8 | k << 16 | l << 24);
        return entityData;
    }

    static class C_6010945 implements EntityData {
        private final int f_0215100;
        private final int f_1226448;
        private final int f_4764186;
        private final int f_2336861;

        private C_6010945(int i, int j, int k, int l) {
            this.f_0215100 = i;
            this.f_1226448 = j;
            this.f_4764186 = k;
            this.f_2336861 = l;
        }
    }
}

