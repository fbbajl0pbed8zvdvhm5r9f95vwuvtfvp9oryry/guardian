package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerBossEvent;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.village.Village;

public class C_08779115 {
    public static final ItemStack f_23281850 = m_78536799();
    @Nullable
    private final Map<Integer, C_53420757> f_09094019;
    @Nullable
    private final Map<Integer, Set<C_53420757>> f_15285097;
    private long f_37669057;
    private BlockPos f_44470756 = BlockPos.ORIGIN;
    private World f_13838785;
    private boolean f_48655752;
    @Nullable
    private Village f_00763404;
    private boolean f_07678103;
    private boolean f_78475931;
    private int f_21042518;
    private float f_46739245;
    private int f_61407524;
    private boolean f_09426665;
    private int f_91173977;
    private final ServerBossEvent f_77558025 = new ServerBossEvent(
        new TranslatableText("event.minecraft.raid"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10
    );
    private int f_73429244;
    private int f_70421038;
    @Nullable
    private Box f_09598210;
    private final Random f_33650077 = new Random();

    public C_08779115() {
        this.f_09094019 = Maps.newHashMap();
        this.f_15285097 = Maps.newHashMap();
        this.f_37669057 = 0L;
    }

    public C_08779115(int i, World world, Village village) {
        this();
        this.f_21042518 = i;
        this.f_13838785 = world;
        this.m_10986520(world);
        this.f_09426665 = true;
        this.f_61407524 = 0;
        this.f_91173977 = 0;
        this.f_73429244 = 0;
        this.f_70421038 = 300;
        this.f_77558025.setProgress(0.0F);
        if (village != null) {
            this.m_70801010(village);
            village.m_42308774(i);
        }
    }

    public World m_69684036() {
        return this.f_13838785;
    }

    public boolean m_28392676() {
        return this.m_61269073() && this.m_91540410();
    }

    @Nullable
    public Box m_54992180() {
        return this.f_09598210;
    }

    public boolean m_61269073() {
        return this.f_07678103;
    }

    public int m_75460739() {
        return this.f_91173977;
    }

    private Predicate<Entity> m_51109064() {
        if (this.f_00763404 != null && this.f_44470756 != null && this.f_44470756 != BlockPos.ORIGIN) {
            float f = this.f_00763404.getRadius() + 24;
            return EntityFilter.ALIVE.and(EntityFilter.withinRange(this.f_44470756.getX(), this.f_44470756.getY(), this.f_44470756.getZ(), f));
        } else {
            return EntityFilter.ALIVE.negate();
        }
    }

    private void m_69762735() {
        Set<ServerPlayerEntity> set = Sets.newHashSet();

        for (ServerPlayerEntity serverPlayerEntity : this.f_13838785.getPlayers(ServerPlayerEntity.class, this.m_51109064())) {
            this.f_77558025.addPlayer(serverPlayerEntity);
            set.add(serverPlayerEntity);
        }

        Set<ServerPlayerEntity> set2 = Sets.newHashSet(this.f_77558025.getPlayers());
        set2.removeAll(set);

        for (ServerPlayerEntity serverPlayerEntity2 : set2) {
            this.f_77558025.removePlayer(serverPlayerEntity2);
        }
    }

    public int m_48920030() {
        return 5;
    }

    public int m_47381953() {
        return this.f_61407524;
    }

    public void m_75834386(PlayerEntity playerEntity) {
        int i = this.m_48920030();
        if (playerEntity.hasStatusEffect(StatusEffects.BAD_OMEN)) {
            this.f_61407524 = this.f_61407524 + playerEntity.getEffectInstance(StatusEffects.BAD_OMEN).getAmplifier() + 1;
            if (i < this.f_61407524) {
                this.f_61407524 = i;
            }
        }

        playerEntity.removeStatusEffect(StatusEffects.BAD_OMEN);
    }

    public void m_10986520(World world) {
        this.f_13838785 = world;
    }

    public void m_88767153() {
        if (this.f_00763404 != null) {
            this.f_00763404.m_42308774(0);
        }

        this.m_70801010(null);
        this.f_48655752 = true;
        this.f_77558025.clearPlayers();
        if (this.f_13838785.getVillages() != null) {
            this.f_13838785.getVillages().markDirty();
        }
    }

    public boolean m_08783665() {
        return this.f_48655752;
    }

    public void m_40143570() {
        boolean bl = this.f_09426665;
        if (this.f_13838785 != null && this.f_44470756 != null && this.f_00763404 != null && this.f_13838785.isChunkLoaded(this.f_44470756)) {
            this.f_09426665 = true;
        } else {
            this.f_09426665 = false;
        }

        if (this.f_13838785 != null && this.f_13838785.getDifficulty() == Difficulty.PEACEFUL) {
            this.m_88767153();
        } else {
            if (bl != this.f_09426665) {
                this.f_77558025.setVisible(this.f_09426665);
            }

            if (this.f_00763404 == null && !this.f_09426665 && this.f_13838785.getTime() % 60L == 0L) {
                this.f_00763404 = this.f_13838785.getVillages().getNearestVillage(this.f_44470756, 16);
            }

            if (this.f_09426665) {
                this.f_37669057++;
                if (this.f_00763404 != null && (this.f_09598210 == null || this.f_37669057 % 60L == 0L)) {
                    this.f_44470756 = this.f_00763404.getCenter();
                    this.f_09598210 = new Box(this.f_44470756).expand(this.f_00763404.getRadius()).expand(16.0);
                }

                int i = this.m_71187949();
                if (i == 0 && !this.m_80207887()) {
                    if (this.f_70421038 > 0) {
                        if (this.f_70421038 == 300 || this.f_70421038 % 20 == 0) {
                            this.m_69762735();
                        }

                        this.f_70421038--;
                        this.f_77558025.setProgress(MathHelper.clamp((300 - this.f_70421038) / 300.0F, 0.0F, 100.0F));
                    } else if (this.f_70421038 == 0 && this.f_91173977 > 0) {
                        this.f_70421038 = 300;
                        this.f_77558025.setName(new TranslatableText("event.minecraft.raid"));
                        return;
                    }
                }

                if (i > 0 && this.f_70421038 == 0 && this.f_37669057 % 20L == 0L) {
                    this.m_69762735();
                    this.m_24043138();
                    if (i <= 2) {
                        this.f_77558025
                            .setName(
                                new TranslatableText("event.minecraft.raid")
                                    .append(" - ")
                                    .append(new TranslatableText("event.minecraft.raid.mobs_remaining", i))
                            );
                    } else {
                        this.f_77558025.setName(new TranslatableText("event.minecraft.raid"));
                    }
                }

                boolean bl2 = false;
                int j = 0;

                while (this.m_00194432()) {
                    BlockPos blockPos = this.m_22539826(this.f_13838785, j);
                    if (blockPos != null) {
                        this.f_07678103 = true;
                        this.m_02174628(blockPos);
                        if (!bl2) {
                            this.m_92079792(blockPos);
                            bl2 = true;
                        }
                    } else {
                        j++;
                    }

                    if (j > 2) {
                        this.m_88767153();
                        break;
                    }
                }

                if (this.m_61269073() && this.m_75460739() >= this.m_47381953() * 2 && i == 0) {
                    if (this.f_73429244 < 40) {
                        this.f_73429244++;
                    } else {
                        this.m_88767153();
                    }
                }

                this.m_22698243();
            }
        }
    }

    private boolean m_80207887() {
        return this.m_75460739() >= this.m_47381953() * 2;
    }

    private void m_24043138() {
        if (this.f_00763404 != null && this.f_13838785 != null) {
            Iterator<Set<C_53420757>> iterator = this.f_15285097.values().iterator();
            Set<C_53420757> set = Sets.newHashSet();

            while (iterator.hasNext()) {
                Set<C_53420757> set2 = iterator.next();

                for (C_53420757 c_53420757 : set2) {
                    if (!c_53420757.removed && c_53420757.dimension == this.f_13838785.getDimension().getType()) {
                        if (c_53420757.ticks <= 300) {
                            continue;
                        }
                    } else {
                        c_53420757.m_66663730(30);
                    }

                    if (!C_21270082.m_51465624(this.f_00763404, c_53420757) || c_53420757.getDespawnTimer() > 2400) {
                        c_53420757.m_66663730(c_53420757.m_01928800() + 1);
                    }

                    if (c_53420757.m_01928800() >= 30) {
                        set.add(c_53420757);
                    }
                }
            }

            for (C_53420757 c_534207572 : set) {
                this.m_53871735(c_534207572, true);
            }
        }
    }

    private void m_92079792(BlockPos blockPos) {
        if (this.f_13838785 != null && this.f_00763404 != null) {
            ServerWorld serverWorld = (ServerWorld)this.f_13838785;
            float f = 13.0F;
            int i = 64;

            for (PlayerEntity playerEntity : serverWorld.players) {
                Vec3d vec3d = new Vec3d(playerEntity.x, playerEntity.y, playerEntity.z);
                Vec3d vec3d2 = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                float g = MathHelper.sqrt((vec3d2.x - vec3d.x) * (vec3d2.x - vec3d.x) + (vec3d2.z - vec3d.z) * (vec3d2.z - vec3d.z));
                double d = vec3d.x + 13.0F / g * (vec3d2.x - vec3d.x);
                double e = vec3d.z + 13.0F / g * (vec3d2.z - vec3d.z);
                if (g <= 64.0F || C_21270082.m_51465624(this.f_00763404, playerEntity)) {
                    ((ServerPlayerEntity)playerEntity)
                        .networkHandler
                        .sendPacket(new SoundEventS2CPacket(SoundEvents.EVENT_RAID_HORN, SoundCategory.ANIMALS, d, playerEntity.y, e, 64.0F, 1.0F));
                }
            }
        }
    }

    private void m_02174628(BlockPos blockPos) {
        boolean bl = false;
        int i = this.f_91173977 + 1;
        this.f_46739245 = 0.0F;

        for (C_08779115.C_55819438 c_55819438 : C_08779115.C_55819438.f_19583992) {
            int j = m_51112944(c_55819438, this.f_33650077, i) + m_00070803(c_55819438, this.f_33650077, i);

            for (int k = 0; k < j; k++) {
                C_53420757 c_53420757 = c_55819438.f_14505093.create(this.f_13838785);
                this.m_87564583(i, c_53420757, blockPos, false);
                if (!bl && c_53420757.m_86542243()) {
                    c_53420757.m_03458285(true);
                    this.m_63955572(i, c_53420757);
                    bl = true;
                }

                if (c_55819438.f_14505093 == EntityType.ILLAGER_BEAST) {
                    C_53420757 c_534207572;
                    if (i < 6) {
                        c_534207572 = EntityType.PILLAGER.create(this.f_13838785);
                    } else {
                        c_534207572 = EntityType.VINDICATION_ILLAGER.create(this.f_13838785);
                    }

                    this.m_87564583(i, c_534207572, blockPos, false);
                    c_534207572.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                    c_534207572.startRiding(c_53420757);
                }
            }
        }

        this.f_91173977++;
        this.m_96948062();
        this.m_22698243();
    }

    public void m_87564583(int i, C_53420757 c_53420757, @Nullable BlockPos blockPos, boolean bl) {
        boolean bl2 = this.m_41892822(i, c_53420757);
        if (bl2) {
            c_53420757.m_48574897(this);
            c_53420757.m_59856846(i);
            c_53420757.m_46732560(true);
            c_53420757.m_66663730(0);
            if (!bl && blockPos != null) {
                c_53420757.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5);
                c_53420757.initialize(this.f_13838785, this.f_13838785.getLocalDifficulty(blockPos), C_31453009.EVENT, null, null);
                c_53420757.m_26849191(i, false);
                c_53420757.onGround = true;
                this.f_13838785.addEntity(c_53420757);
            }
        }
    }

    private void m_96948062() {
        this.f_77558025.setProgress(MathHelper.clamp(this.m_35174343() / this.f_46739245, 0.0F, 100.0F));
    }

    public float m_35174343() {
        float f = 0.0F;

        for (Set<C_53420757> set : this.f_15285097.values()) {
            for (C_53420757 c_53420757 : set) {
                f += c_53420757.getHealth();
            }
        }

        return f;
    }

    private boolean m_00194432() {
        return this.f_70421038 == 0 && this.f_91173977 < this.f_61407524 * 2 && this.m_71187949() == 0;
    }

    public int m_71187949() {
        return this.f_15285097.values().stream().mapToInt(Set::size).sum();
    }

    public void m_53871735(@Nonnull C_53420757 c_53420757, boolean bl) {
        Set<C_53420757> set = this.f_15285097.get(c_53420757.m_41289701());
        if (set != null) {
            boolean bl2 = set.remove(c_53420757);
            if (bl2) {
                if (bl) {
                    this.f_46739245 = this.f_46739245 - c_53420757.getHealth();
                }

                this.m_96948062();
                this.m_22698243();
            }
        }
    }

    private void m_22698243() {
        if (this.f_13838785 != null) {
            this.f_13838785.m_53677758().markDirty();
        }
    }

    private static ItemStack m_78536799() {
        ItemStack itemStack = new ItemStack(Items.WHITE_BANNER);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
        NbtList nbtList = new BannerPattern.C_20358413()
            .m_29589006(BannerPattern.RHOMBUS_MIDDLE, DyeColor.CYAN)
            .m_29589006(BannerPattern.STRIP_BOTTOM, DyeColor.SILVER)
            .m_29589006(BannerPattern.STRIPE_CENTER, DyeColor.GRAY)
            .m_29589006(BannerPattern.BORDER, DyeColor.SILVER)
            .m_29589006(BannerPattern.STRIPE_MIDDLE, DyeColor.BLACK)
            .m_29589006(BannerPattern.HALF_HORIZONTAL, DyeColor.SILVER)
            .m_29589006(BannerPattern.CIRCLE_MIDDLE, DyeColor.SILVER)
            .m_29589006(BannerPattern.BORDER, DyeColor.BLACK)
            .m_85416984();
        nbtCompound.put("Patterns", nbtList);
        itemStack.setHoverName(new TranslatableText("block.minecraft.illager_banner").setFormatting(Formatting.GOLD));
        return itemStack;
    }

    public static int m_95125818(Random random, boolean bl) {
        int i = random.nextInt(9);
        if (i < 4 || !bl) {
            return 1;
        } else {
            return i < 7 ? 2 : 3;
        }
    }

    @Nullable
    public C_53420757 m_71231646(int i) {
        return this.f_09094019.get(i);
    }

    @Nullable
    private BlockPos m_22539826(World world, int i) {
        if (this.f_00763404 == null) {
            return null;
        }

        BlockPos blockPos = this.f_00763404.getCenter();
        float f = this.f_00763404.getRadius();
        int j = i == 0 ? 2 : 2 - i;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = 0; k < 20; k++) {
            float g = world.random.nextFloat() * (float) (Math.PI * 2);
            int l = blockPos.getX() + (int)(MathHelper.cos(g) * f * j) + world.random.nextInt(5);
            int m = blockPos.getZ() + (int)(MathHelper.sin(g) * f * j) + world.random.nextInt(5);
            int n = world.getHeight(HeightMap.Type.WORLD_SURFACE, l, m);
            mutable.set(l, n, m);
            if (!this.f_00763404.contains(mutable)
                && world.isAreaLoaded(
                    mutable.getX() - 10, mutable.getY() - 10, mutable.getZ() - 10, mutable.getX() + 10, mutable.getY() + 10, mutable.getZ() + 10
                )
                && (
                    NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, world, mutable, EntityType.PILLAGER)
                        || world.getBlockState(mutable.down()).getBlock() == Blocks.SNOW_LAYER && world.getBlockState(mutable).isAir()
                )) {
                return mutable;
            }
        }

        return null;
    }

    private boolean m_41892822(int i, C_53420757 c_53420757) {
        return this.m_99647473(i, c_53420757, true);
    }

    public boolean m_99647473(int i, C_53420757 c_53420757, boolean bl) {
        this.f_15285097.computeIfAbsent(i, integer -> Sets.newHashSet());
        if (this.f_15285097.get(i).contains(c_53420757)) {
            return false;
        }

        this.f_15285097.get(i).add(c_53420757);
        if (bl) {
            this.f_46739245 = this.f_46739245 + c_53420757.getHealth();
        }

        this.m_96948062();
        this.m_22698243();
        return true;
    }

    public void m_63955572(int i, C_53420757 c_53420757) {
        this.f_09094019.put(i, c_53420757);
        c_53420757.setEquipment(EquipmentSlot.HEAD, f_23281850);
        c_53420757.setInventoryDropChances(EquipmentSlot.HEAD, 2.0F);
    }

    public void m_04660367(int i) {
        this.f_09094019.remove(i);
    }

    @Nullable
    public Village m_09141564() {
        return this.f_00763404;
    }

    public void m_70801010(Village village) {
        this.f_00763404 = village;
        this.f_44470756 = null;
        if (village != null) {
            this.f_44470756 = village.getCenter();
        }
    }

    public BlockPos m_31539408() {
        return this.f_44470756;
    }

    public int m_69427832() {
        return this.f_21042518;
    }

    private static int m_51112944(C_08779115.C_55819438 c_55819438, Random random, int i) {
        if (c_55819438.f_45276173 > i) {
            return 0;
        }

        switch (c_55819438) {
            case PILLAGER:
                return MathHelper.floor(0.125F * i + 2.875F);
            case VINDICATOR:
                return MathHelper.floor(0.667F * i + 1.334F);
            case EVOKER:
                return i == 10 ? 1 : 0;
            case BEAST:
                if (i == 1) {
                    return 1;
                }

                return random.nextInt(2);
            case WITCH:
                return i >= 3 ? 1 : 0;
            default:
                return 1;
        }
    }

    private static int m_00070803(C_08779115.C_55819438 c_55819438, Random random, int i) {
        if (c_55819438.f_45276173 > i) {
            return 0;
        }

        int j;
        switch (c_55819438) {
            case PILLAGER:
            case VINDICATOR:
                j = 2;
                break;
            case EVOKER:
            case BEAST:
            default:
                return 0;
            case WITCH:
                j = 1;
        }

        return random.nextInt(j);
    }

    public boolean m_91540410() {
        return this.f_09426665;
    }

    public void m_06177558(NbtCompound nbtCompound) {
        this.f_21042518 = nbtCompound.getInt("Id");
        this.f_07678103 = nbtCompound.getBoolean("Started");
        this.f_09426665 = nbtCompound.getBoolean("Active");
        this.f_37669057 = nbtCompound.getLong("TicksActive");
        this.f_48655752 = nbtCompound.getBoolean("MarkedForRemoval");
        this.f_78475931 = nbtCompound.getBoolean("IgnoreDayRequirement");
        this.f_61407524 = nbtCompound.getInt("BadOmenLevel");
        this.f_91173977 = nbtCompound.getInt("GroupsSpawned");
        this.f_70421038 = nbtCompound.getInt("PreRaidTicks");
        this.f_73429244 = nbtCompound.getInt("PostRaidTicks");
        this.f_46739245 = nbtCompound.getFloat("TotalHealth");
        if (nbtCompound.contains("CX", 3)) {
            this.f_44470756 = new BlockPos(nbtCompound.getInt("CX"), nbtCompound.getInt("CY"), nbtCompound.getInt("CZ"));
        }
    }

    public NbtCompound m_56843926(NbtCompound nbtCompound) {
        nbtCompound.putInt("Id", this.f_21042518);
        nbtCompound.putBoolean("Started", this.f_07678103);
        nbtCompound.putBoolean("Active", this.f_09426665);
        nbtCompound.putLong("TicksActive", this.f_37669057);
        nbtCompound.putBoolean("MarkedForRemoval", this.f_48655752);
        nbtCompound.putBoolean("IgnoreDayRequirement", this.f_78475931);
        nbtCompound.putInt("BadOmenLevel", this.f_61407524);
        nbtCompound.putInt("GroupsSpawned", this.f_91173977);
        nbtCompound.putInt("PreRaidTicks", this.f_70421038);
        nbtCompound.putInt("PostRaidTicks", this.f_73429244);
        nbtCompound.putFloat("TotalHealth", this.f_46739245);
        if (this.f_44470756 != null) {
            nbtCompound.putInt("CX", this.f_44470756.getX());
            nbtCompound.putInt("CY", this.f_44470756.getY());
            nbtCompound.putInt("CZ", this.f_44470756.getZ());
        }

        return nbtCompound;
    }

    enum C_55819438 {
        VINDICATOR(EntityType.VINDICATION_ILLAGER, 1),
        EVOKER(EntityType.EVOCATION_ILLAGER, 10),
        PILLAGER(EntityType.PILLAGER, 1),
        WITCH(EntityType.WITCH, 4),
        BEAST(EntityType.ILLAGER_BEAST, 2);

        private static final C_08779115.C_55819438[] f_19583992 = values();
        private final EntityType<? extends C_53420757> f_14505093;
        private final int f_45276173;

        C_55819438(EntityType<? extends C_53420757> entityType, int i) {
            this.f_14505093 = entityType;
            this.f_45276173 = i;
        }
    }
}

