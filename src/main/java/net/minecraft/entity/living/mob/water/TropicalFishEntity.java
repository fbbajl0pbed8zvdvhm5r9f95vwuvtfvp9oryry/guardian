package net.minecraft.entity.living.mob.water;

import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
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
import net.minecraft.unmapped.C_31453009;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class TropicalFishEntity extends SchoolingFishEntity {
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
        m_05387608(TropicalFishEntity.C_91929710.STRIPEY, DyeColor.ORANGE, DyeColor.GRAY),
        m_05387608(TropicalFishEntity.C_91929710.FLOPPER, DyeColor.GRAY, DyeColor.GRAY),
        m_05387608(TropicalFishEntity.C_91929710.FLOPPER, DyeColor.GRAY, DyeColor.BLUE),
        m_05387608(TropicalFishEntity.C_91929710.CLAYFISH, DyeColor.WHITE, DyeColor.GRAY),
        m_05387608(TropicalFishEntity.C_91929710.SUNSTREAK, DyeColor.BLUE, DyeColor.GRAY),
        m_05387608(TropicalFishEntity.C_91929710.KOB, DyeColor.ORANGE, DyeColor.WHITE),
        m_05387608(TropicalFishEntity.C_91929710.SPOTTY, DyeColor.PINK, DyeColor.LIGHT_BLUE),
        m_05387608(TropicalFishEntity.C_91929710.BLOCKFISH, DyeColor.PURPLE, DyeColor.YELLOW),
        m_05387608(TropicalFishEntity.C_91929710.CLAYFISH, DyeColor.WHITE, DyeColor.RED),
        m_05387608(TropicalFishEntity.C_91929710.SPOTTY, DyeColor.WHITE, DyeColor.YELLOW),
        m_05387608(TropicalFishEntity.C_91929710.GLITTER, DyeColor.WHITE, DyeColor.GRAY),
        m_05387608(TropicalFishEntity.C_91929710.CLAYFISH, DyeColor.WHITE, DyeColor.ORANGE),
        m_05387608(TropicalFishEntity.C_91929710.DASHER, DyeColor.CYAN, DyeColor.PINK),
        m_05387608(TropicalFishEntity.C_91929710.BRINELY, DyeColor.LIME, DyeColor.LIGHT_BLUE),
        m_05387608(TropicalFishEntity.C_91929710.BETTY, DyeColor.RED, DyeColor.WHITE),
        m_05387608(TropicalFishEntity.C_91929710.SNOOPER, DyeColor.GRAY, DyeColor.RED),
        m_05387608(TropicalFishEntity.C_91929710.BLOCKFISH, DyeColor.RED, DyeColor.WHITE),
        m_05387608(TropicalFishEntity.C_91929710.FLOPPER, DyeColor.WHITE, DyeColor.YELLOW),
        m_05387608(TropicalFishEntity.C_91929710.KOB, DyeColor.RED, DyeColor.WHITE),
        m_05387608(TropicalFishEntity.C_91929710.SUNSTREAK, DyeColor.GRAY, DyeColor.WHITE),
        m_05387608(TropicalFishEntity.C_91929710.DASHER, DyeColor.CYAN, DyeColor.YELLOW),
        m_05387608(TropicalFishEntity.C_91929710.FLOPPER, DyeColor.YELLOW, DyeColor.YELLOW)
    };
    private boolean f_18774722 = true;

    private static int m_05387608(TropicalFishEntity.C_91929710 c_91929710, DyeColor dyeColor, DyeColor dyeColor2) {
        return c_91929710.m_05445539() & 0xFF | (c_91929710.m_42228871() & 0xFF) << 8 | (dyeColor.getId() & 0xFF) << 16 | (dyeColor2.getId() & 0xFF) << 24;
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
        return "entity.minecraft.tropical_fish.type." + TropicalFishEntity.C_91929710.m_68885018(j, k);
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
    protected void m_67796538(ItemStack itemStack) {
        super.m_67796538(itemStack);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt();
        nbtCompound.putInt("BucketVariantTag", this.getVariant());
    }

    @Override
    protected ItemStack getBucketItem() {
        return new ItemStack(Items.TROPICAL_FISH_BUCKET);
    }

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

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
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
            entityData = new TropicalFishEntity.C_39453776(this, i, j, k, l);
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

    static class C_39453776 extends SchoolingFishEntity.Data {
        private final int f_92359934;
        private final int f_97099141;
        private final int f_26490677;
        private final int f_69069854;

        private C_39453776(TropicalFishEntity tropicalFishEntity, int i, int j, int k, int l) {
            super(tropicalFishEntity);
            this.f_92359934 = i;
            this.f_97099141 = j;
            this.f_26490677 = k;
            this.f_69069854 = l;
        }
    }

    enum C_91929710 {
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

        private final int f_65809858;
        private final int f_24559966;
        private static final TropicalFishEntity.C_91929710[] f_31420812 = values();

        C_91929710(int i, int j) {
            this.f_65809858 = i;
            this.f_24559966 = j;
        }

        public int m_05445539() {
            return this.f_65809858;
        }

        public int m_42228871() {
            return this.f_24559966;
        }

        @Environment(EnvType.CLIENT)
        public static String m_68885018(int i, int j) {
            return f_31420812[j + 6 * i].m_00026242();
        }

        @Environment(EnvType.CLIENT)
        public String m_00026242() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}

