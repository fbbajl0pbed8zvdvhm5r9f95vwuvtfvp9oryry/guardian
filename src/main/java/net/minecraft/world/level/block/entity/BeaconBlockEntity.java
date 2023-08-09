package net.minecraft.world.level.block.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public class BeaconBlockEntity extends BlockEntity implements MenuProvider, Nameable {
    private static final int MAX_LEVELS = 4;
    public static final MobEffect[][] BEACON_EFFECTS;
    private static final Set<MobEffect> VALID_EFFECTS;
    public static final int DATA_LEVELS = 0;
    public static final int DATA_PRIMARY = 1;
    public static final int DATA_SECONDARY = 2;
    public static final int NUM_DATA_VALUES = 3;
    private static final int BLOCKS_CHECK_PER_TICK = 10;
    private static final Component DEFAULT_NAME;
    private static final String TAG_PRIMARY = "primary_effect";
    private static final String TAG_SECONDARY = "secondary_effect";
    List<BeaconBeamSection> beamSections = Lists.newArrayList();
    private List<BeaconBeamSection> checkingBeamSections = Lists.newArrayList();
    int levels;
    private int lastCheckY;
    @Nullable
    MobEffect primaryPower;
    @Nullable
    MobEffect secondaryPower;
    @Nullable
    private Component name;
    private LockCode lockKey;
    private final ContainerData dataAccess;

    @Nullable
    static MobEffect filterEffect(@Nullable MobEffect mobEffect) {
        return VALID_EFFECTS.contains(mobEffect) ? mobEffect : null;
    }

    public BeaconBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.BEACON, blockPos, blockState);
        this.lockKey = LockCode.NO_LOCK;
        this.dataAccess = new ContainerData() {
            public int get(int i) {
                int var10000;
                switch (i) {
                    case 0:
                        var10000 = BeaconBlockEntity.this.levels;
                        break;
                    case 1:
                        var10000 = BeaconMenu.encodeEffect(BeaconBlockEntity.this.primaryPower);
                        break;
                    case 2:
                        var10000 = BeaconMenu.encodeEffect(BeaconBlockEntity.this.secondaryPower);
                        break;
                    default:
                        var10000 = 0;
                }

                return var10000;
            }

            public void set(int i, int j) {
                switch (i) {
                    case 0:
                        BeaconBlockEntity.this.levels = j;
                        break;
                    case 1:
                        if (!BeaconBlockEntity.this.level.isClientSide && !BeaconBlockEntity.this.beamSections.isEmpty()) {
                            BeaconBlockEntity.playSound(BeaconBlockEntity.this.level, BeaconBlockEntity.this.worldPosition, SoundEvents.BEACON_POWER_SELECT);
                        }

                        BeaconBlockEntity.this.primaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(j));
                        break;
                    case 2:
                        BeaconBlockEntity.this.secondaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(j));
                }

            }

            public int getCount() {
                return 3;
            }
        };
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, BeaconBlockEntity beaconBlockEntity) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        BlockPos blockPos3;
        if (beaconBlockEntity.lastCheckY < j) {
            blockPos3 = blockPos;
            beaconBlockEntity.checkingBeamSections = Lists.newArrayList();
            beaconBlockEntity.lastCheckY = blockPos.getY() - 1;
        } else {
            blockPos3 = new BlockPos(i, beaconBlockEntity.lastCheckY + 1, k);
        }

        BeaconBeamSection beaconBeamSection = beaconBlockEntity.checkingBeamSections.isEmpty() ? null : (BeaconBeamSection)beaconBlockEntity.checkingBeamSections.get(beaconBlockEntity.checkingBeamSections.size() - 1);
        int l = level.getHeight(Heightmap.Types.WORLD_SURFACE, i, k);

        int n;
        for(n = 0; n < 10 && blockPos3.getY() <= l; ++n) {
            BlockState blockState2 = level.getBlockState(blockPos3);
            Block block = blockState2.getBlock();
            if (block instanceof BeaconBeamBlock) {
                float[] fs = ((BeaconBeamBlock)block).getColor().getTextureDiffuseColors();
                if (beaconBlockEntity.checkingBeamSections.size() <= 1) {
                    beaconBeamSection = new BeaconBeamSection(fs);
                    beaconBlockEntity.checkingBeamSections.add(beaconBeamSection);
                } else if (beaconBeamSection != null) {
                    if (Arrays.equals(fs, beaconBeamSection.color)) {
                        beaconBeamSection.increaseHeight();
                    } else {
                        beaconBeamSection = new BeaconBeamSection(new float[]{(beaconBeamSection.color[0] + fs[0]) / 2.0F, (beaconBeamSection.color[1] + fs[1]) / 2.0F, (beaconBeamSection.color[2] + fs[2]) / 2.0F});
                        beaconBlockEntity.checkingBeamSections.add(beaconBeamSection);
                    }
                }
            } else {
                if (beaconBeamSection == null || blockState2.getLightBlock(level, blockPos3) >= 15 && !blockState2.is(Blocks.BEDROCK)) {
                    beaconBlockEntity.checkingBeamSections.clear();
                    beaconBlockEntity.lastCheckY = l;
                    break;
                }

                beaconBeamSection.increaseHeight();
            }

            blockPos3 = blockPos3.above();
            ++beaconBlockEntity.lastCheckY;
        }

        n = beaconBlockEntity.levels;
        if (level.getGameTime() % 80L == 0L) {
            if (!beaconBlockEntity.beamSections.isEmpty()) {
                beaconBlockEntity.levels = updateBase(level, i, j, k);
            }

            if (beaconBlockEntity.levels > 0 && !beaconBlockEntity.beamSections.isEmpty()) {
                applyEffects(level, blockPos, beaconBlockEntity.levels, beaconBlockEntity.primaryPower, beaconBlockEntity.secondaryPower);
                playSound(level, blockPos, SoundEvents.BEACON_AMBIENT);
            }
        }

        if (beaconBlockEntity.lastCheckY >= l) {
            beaconBlockEntity.lastCheckY = level.getMinBuildHeight() - 1;
            boolean bl = n > 0;
            beaconBlockEntity.beamSections = beaconBlockEntity.checkingBeamSections;
            if (!level.isClientSide) {
                boolean bl2 = beaconBlockEntity.levels > 0;
                if (!bl && bl2) {
                    playSound(level, blockPos, SoundEvents.BEACON_ACTIVATE);
                    Iterator var17 = level.getEntitiesOfClass(ServerPlayer.class, (new AABB((double)i, (double)j, (double)k, (double)i, (double)(j - 4), (double)k)).inflate(10.0, 5.0, 10.0)).iterator();

                    while(var17.hasNext()) {
                        ServerPlayer serverPlayer = (ServerPlayer)var17.next();
                        CriteriaTriggers.CONSTRUCT_BEACON.trigger(serverPlayer, beaconBlockEntity.levels);
                    }
                } else if (bl && !bl2) {
                    playSound(level, blockPos, SoundEvents.BEACON_DEACTIVATE);
                }
            }
        }

    }

    private static int updateBase(Level level, int i, int j, int k) {
        int l = 0;

        for(int m = 1; m <= 4; l = m++) {
            int n = j - m;
            if (n < level.getMinBuildHeight()) {
                break;
            }

            boolean bl = true;

            for(int o = i - m; o <= i + m && bl; ++o) {
                for(int p = k - m; p <= k + m; ++p) {
                    if (!level.getBlockState(new BlockPos(o, n, p)).is(BlockTags.BEACON_BASE_BLOCKS)) {
                        bl = false;
                        break;
                    }
                }
            }

            if (!bl) {
                break;
            }
        }

        return l;
    }

    public void setRemoved() {
        playSound(this.level, this.worldPosition, SoundEvents.BEACON_DEACTIVATE);
        super.setRemoved();
    }

    private static void applyEffects(Level level, BlockPos blockPos, int i, @Nullable MobEffect mobEffect, @Nullable MobEffect mobEffect2) {
        if (!level.isClientSide && mobEffect != null) {
            double d = (double)(i * 10 + 10);
            int j = 0;
            if (i >= 4 && mobEffect == mobEffect2) {
                j = 1;
            }

            int k = (9 + i * 2) * 20;
            AABB aABB = (new AABB(blockPos)).inflate(d).expandTowards(0.0, (double)level.getHeight(), 0.0);
            List<Player> list = level.getEntitiesOfClass(Player.class, aABB);
            Iterator var11 = list.iterator();

            Player player2;
            while(var11.hasNext()) {
                player2 = (Player)var11.next();
                player2.addEffect(new MobEffectInstance(mobEffect, k, j, true, true));
            }

            if (i >= 4 && mobEffect != mobEffect2 && mobEffect2 != null) {
                var11 = list.iterator();

                while(var11.hasNext()) {
                    player2 = (Player)var11.next();
                    player2.addEffect(new MobEffectInstance(mobEffect2, k, 0, true, true));
                }
            }

        }
    }

    public static void playSound(Level level, BlockPos blockPos, SoundEvent soundEvent) {
        level.playSound((Player)null, (BlockPos)blockPos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    public List<BeaconBeamSection> getBeamSections() {
        return (List)(this.levels == 0 ? ImmutableList.of() : this.beamSections);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    private static void storeEffect(CompoundTag compoundTag, String string, @Nullable MobEffect mobEffect) {
        if (mobEffect != null) {
            ResourceLocation resourceLocation = BuiltInRegistries.MOB_EFFECT.getKey(mobEffect);
            if (resourceLocation != null) {
                compoundTag.putString(string, resourceLocation.toString());
            }
        }

    }

    @Nullable
    private static MobEffect loadEffect(CompoundTag compoundTag, String string) {
        if (compoundTag.contains(string, 8)) {
            ResourceLocation resourceLocation = ResourceLocation.tryParse(compoundTag.getString(string));
            return filterEffect((MobEffect)BuiltInRegistries.MOB_EFFECT.get(resourceLocation));
        } else {
            return null;
        }
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.primaryPower = loadEffect(compoundTag, "primary_effect");
        this.secondaryPower = loadEffect(compoundTag, "secondary_effect");
        if (compoundTag.contains("CustomName", 8)) {
            this.name = Component.Serializer.fromJson(compoundTag.getString("CustomName"));
        }

        this.lockKey = LockCode.fromTag(compoundTag);
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        storeEffect(compoundTag, "primary_effect", this.primaryPower);
        storeEffect(compoundTag, "secondary_effect", this.secondaryPower);
        compoundTag.putInt("Levels", this.levels);
        if (this.name != null) {
            compoundTag.putString("CustomName", Component.Serializer.toJson(this.name));
        }

        this.lockKey.addToTag(compoundTag);
    }

    public void setCustomName(@Nullable Component component) {
        this.name = component;
    }

    @Nullable
    public Component getCustomName() {
        return this.name;
    }

    @Nullable
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return BaseContainerBlockEntity.canUnlock(player, this.lockKey, this.getDisplayName()) ? new BeaconMenu(i, inventory, this.dataAccess, ContainerLevelAccess.create(this.level, this.getBlockPos())) : null;
    }

    public Component getDisplayName() {
        return this.getName();
    }

    public Component getName() {
        return this.name != null ? this.name : DEFAULT_NAME;
    }

    public void setLevel(Level level) {
        super.setLevel(level);
        this.lastCheckY = level.getMinBuildHeight() - 1;
    }

    static {
        BEACON_EFFECTS = new MobEffect[][]{{MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED}, {MobEffects.DAMAGE_RESISTANCE, MobEffects.JUMP}, {MobEffects.DAMAGE_BOOST}, {MobEffects.REGENERATION}};
        VALID_EFFECTS = (Set)Arrays.stream(BEACON_EFFECTS).flatMap(Arrays::stream).collect(Collectors.toSet());
        DEFAULT_NAME = Component.translatable("container.beacon");
    }

    public static class BeaconBeamSection {
        final float[] color;
        private int height;

        public BeaconBeamSection(float[] fs) {
            this.color = fs;
            this.height = 1;
        }

        protected void increaseHeight() {
            ++this.height;
        }

        public float[] getColor() {
            return this.color;
        }

        public int getHeight() {
            return this.height;
        }
    }
}

