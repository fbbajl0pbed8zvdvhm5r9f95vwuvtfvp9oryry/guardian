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
import net.minecraft.unmapped.C_6558498;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class TropicalFishEntity extends SchoolingFishEntity {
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
    public static final int[] f_8774545 = new int[]{
        m_1225011(TropicalFishEntity.C_5038357.f_7404880, DyeColor.ORANGE, DyeColor.GRAY),
        m_1225011(TropicalFishEntity.C_5038357.f_2746284, DyeColor.GRAY, DyeColor.GRAY),
        m_1225011(TropicalFishEntity.C_5038357.f_2746284, DyeColor.GRAY, DyeColor.BLUE),
        m_1225011(TropicalFishEntity.C_5038357.f_8587026, DyeColor.WHITE, DyeColor.GRAY),
        m_1225011(TropicalFishEntity.C_5038357.f_4536318, DyeColor.BLUE, DyeColor.GRAY),
        m_1225011(TropicalFishEntity.C_5038357.f_8510081, DyeColor.ORANGE, DyeColor.WHITE),
        m_1225011(TropicalFishEntity.C_5038357.f_4529066, DyeColor.PINK, DyeColor.LIGHT_BLUE),
        m_1225011(TropicalFishEntity.C_5038357.f_7079953, DyeColor.PURPLE, DyeColor.YELLOW),
        m_1225011(TropicalFishEntity.C_5038357.f_8587026, DyeColor.WHITE, DyeColor.RED),
        m_1225011(TropicalFishEntity.C_5038357.f_4529066, DyeColor.WHITE, DyeColor.YELLOW),
        m_1225011(TropicalFishEntity.C_5038357.f_9990816, DyeColor.WHITE, DyeColor.GRAY),
        m_1225011(TropicalFishEntity.C_5038357.f_8587026, DyeColor.WHITE, DyeColor.ORANGE),
        m_1225011(TropicalFishEntity.C_5038357.f_6864505, DyeColor.CYAN, DyeColor.PINK),
        m_1225011(TropicalFishEntity.C_5038357.f_1998619, DyeColor.LIME, DyeColor.LIGHT_BLUE),
        m_1225011(TropicalFishEntity.C_5038357.f_5359262, DyeColor.RED, DyeColor.WHITE),
        m_1225011(TropicalFishEntity.C_5038357.f_5904161, DyeColor.GRAY, DyeColor.RED),
        m_1225011(TropicalFishEntity.C_5038357.f_7079953, DyeColor.RED, DyeColor.WHITE),
        m_1225011(TropicalFishEntity.C_5038357.f_2746284, DyeColor.WHITE, DyeColor.YELLOW),
        m_1225011(TropicalFishEntity.C_5038357.f_8510081, DyeColor.RED, DyeColor.WHITE),
        m_1225011(TropicalFishEntity.C_5038357.f_4536318, DyeColor.GRAY, DyeColor.WHITE),
        m_1225011(TropicalFishEntity.C_5038357.f_6864505, DyeColor.CYAN, DyeColor.YELLOW),
        m_1225011(TropicalFishEntity.C_5038357.f_2746284, DyeColor.YELLOW, DyeColor.YELLOW)
    };
    private boolean f_1034021 = true;

    private static int m_1225011(TropicalFishEntity.C_5038357 c_5038357, DyeColor dyeColor, DyeColor dyeColor2) {
        return c_5038357.m_6396162() & 0xFF | (c_5038357.m_1351338() & 0xFF) << 8 | (dyeColor.getId() & 0xFF) << 16 | (dyeColor2.getId() & 0xFF) << 24;
    }

    public TropicalFishEntity(World world) {
        super(EntityType.TROPICAL_FISH, world);
        this.setSize(0.5F, 0.4F);
    }

    @Environment(EnvType.CLIENT)
    public static String m_1649100(int i) {
        return "entity.minecraft.tropical_fish.predefined." + i;
    }

    @Environment(EnvType.CLIENT)
    public static DyeColor m_6199180(int i) {
        return DyeColor.byId(m_5775169(i));
    }

    @Environment(EnvType.CLIENT)
    public static DyeColor m_9736684(int i) {
        return DyeColor.byId(m_6723775(i));
    }

    @Environment(EnvType.CLIENT)
    public static String m_5893339(int i) {
        int j = m_7263332(i);
        int k = m_6438600(i);
        return "entity.minecraft.tropical_fish.type." + TropicalFishEntity.C_5038357.m_1121904(j, k);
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
    protected void m_1493218(ItemStack itemStack) {
        super.m_1493218(itemStack);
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
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
        if (nbtCompound != null && nbtCompound.contains("BucketVariantTag", 3)) {
            this.setVariant(nbtCompound.getInt("BucketVariantTag"));
            return entityData;
        }

        int i;
        int j;
        int k;
        int l;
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
            entityData = new TropicalFishEntity.C_6010945(this, i, j, k, l);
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

    @Environment(EnvType.CLIENT)
    private static int m_5775169(int i) {
        return (i & 0xFF0000) >> 16;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_5858654() {
        return DyeColor.byId(m_5775169(this.getVariant())).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    private static int m_6723775(int i) {
        return (i & 0xFF000000) >> 24;
    }

    @Environment(EnvType.CLIENT)
    public float[] m_1563534() {
        return DyeColor.byId(m_6723775(this.getVariant())).getTextureDiffuseColors();
    }

    @Environment(EnvType.CLIENT)
    public static int m_7263332(int i) {
        return Math.min(i & 0xFF, 1);
    }

    @Environment(EnvType.CLIENT)
    public int m_4999705() {
        return m_7263332(this.getVariant());
    }

    @Environment(EnvType.CLIENT)
    private static int m_6438600(int i) {
        return Math.min((i & 0xFF00) >> 8, 5);
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_0504919() {
        return m_7263332(this.getVariant()) == 0 ? f_5519437[m_6438600(this.getVariant())] : f_6614638[m_6438600(this.getVariant())];
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_3933280() {
        return f_7954575[m_7263332(this.getVariant())];
    }

    enum C_5038357 {
        f_8510081(0, 0),
        f_4536318(0, 1),
        f_5904161(0, 2),
        f_6864505(0, 3),
        f_1998619(0, 4),
        f_4529066(0, 5),
        f_2746284(1, 0),
        f_7404880(1, 1),
        f_9990816(1, 2),
        f_7079953(1, 3),
        f_5359262(1, 4),
        f_8587026(1, 5);

        private final int f_5310674;
        private final int f_1820722;
        private static final TropicalFishEntity.C_5038357[] f_3361874 = values();

        C_5038357(int i, int j) {
            this.f_5310674 = i;
            this.f_1820722 = j;
        }

        public int m_6396162() {
            return this.f_5310674;
        }

        public int m_1351338() {
            return this.f_1820722;
        }

        @Environment(EnvType.CLIENT)
        public static String m_1121904(int i, int j) {
            return f_3361874[j + 6 * i].m_3917803();
        }

        @Environment(EnvType.CLIENT)
        public String m_3917803() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    static class C_6010945 extends SchoolingFishEntity.Data {
        private final int f_0215100;
        private final int f_1226448;
        private final int f_4764186;
        private final int f_2336861;

        private C_6010945(TropicalFishEntity tropicalFishEntity, int i, int j, int k, int l) {
            super(tropicalFishEntity);
            this.f_0215100 = i;
            this.f_1226448 = j;
            this.f_4764186 = k;
            this.f_2336861 = l;
        }
    }
}

