package net.minecraft.world.level.block.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public class BeaconBlockEntity extends BlockEntity implements MenuProvider, TickableBlockEntity {
    public static final MobEffect[][] BEACON_EFFECTS;
    private static final Set<MobEffect> VALID_EFFECTS;
    private List<BeaconBeamSection> beamSections = Lists.newArrayList();
    private List<BeaconBeamSection> checkingBeamSections = Lists.newArrayList();
    private int levels = 0;
    private int lastCheckY = -1;
    @Nullable
    private MobEffect primaryPower;
    @Nullable
    private MobEffect secondaryPower;
    @Nullable
    private Component name;
    private LockCode lockKey;
    private final ContainerData dataAccess;

    public BeaconBlockEntity() {
        super(BlockEntityType.BEACON);
        this.lockKey = LockCode.NO_LOCK;
        this.dataAccess = new ContainerData() {
            public int get(int i) {
                switch (i) {
                    case 0:
                        return BeaconBlockEntity.this.levels;
                    case 1:
                        return MobEffect.getId(BeaconBlockEntity.this.primaryPower);
                    case 2:
                        return MobEffect.getId(BeaconBlockEntity.this.secondaryPower);
                    default:
                        return 0;
                }
            }

            public void set(int i, int j) {
                switch (i) {
                    case 0:
                        BeaconBlockEntity.this.levels = j;
                        break;
                    case 1:
                        if (!BeaconBlockEntity.this.level.isClientSide && !BeaconBlockEntity.this.beamSections.isEmpty()) {
                            BeaconBlockEntity.this.playSound(SoundEvents.BEACON_POWER_SELECT);
                        }

                        BeaconBlockEntity.this.primaryPower = BeaconBlockEntity.getValidEffectById(j);
                        break;
                    case 2:
                        BeaconBlockEntity.this.secondaryPower = BeaconBlockEntity.getValidEffectById(j);
                }

            }

            public int getCount() {
                return 3;
            }
        };
    }

    public void tick() {
        int i = this.worldPosition.getX();
        int j = this.worldPosition.getY();
        int k = this.worldPosition.getZ();
        BlockPos blockPos2;
        if (this.lastCheckY < j) {
            blockPos2 = this.worldPosition;
            this.checkingBeamSections = Lists.newArrayList();
            this.lastCheckY = blockPos2.getY() - 1;
        } else {
            blockPos2 = new BlockPos(i, this.lastCheckY + 1, k);
        }

        BeaconBeamSection beaconBeamSection = this.checkingBeamSections.isEmpty() ? null : (BeaconBeamSection)this.checkingBeamSections.get(this.checkingBeamSections.size() - 1);
        int l = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, i, k);

        int n;
        for(n = 0; n < 10 && blockPos2.getY() <= l; ++n) {
            BlockState blockState = this.level.getBlockState(blockPos2);
            Block block = blockState.getBlock();
            if (block instanceof BeaconBeamBlock) {
                float[] fs = ((BeaconBeamBlock)block).getColor().getTextureDiffuseColors();
                if (this.checkingBeamSections.size() <= 1) {
                    beaconBeamSection = new BeaconBeamSection(fs);
                    this.checkingBeamSections.add(beaconBeamSection);
                } else if (beaconBeamSection != null) {
                    if (Arrays.equals(fs, beaconBeamSection.color)) {
                        beaconBeamSection.increaseHeight();
                    } else {
                        beaconBeamSection = new BeaconBeamSection(new float[]{(beaconBeamSection.color[0] + fs[0]) / 2.0F, (beaconBeamSection.color[1] + fs[1]) / 2.0F, (beaconBeamSection.color[2] + fs[2]) / 2.0F});
                        this.checkingBeamSections.add(beaconBeamSection);
                    }
                }
            } else {
                if (beaconBeamSection == null || blockState.getLightBlock(this.level, blockPos2) >= 15 && block != Blocks.BEDROCK) {
                    this.checkingBeamSections.clear();
                    this.lastCheckY = l;
                    break;
                }

                beaconBeamSection.increaseHeight();
            }

            blockPos2 = blockPos2.above();
            ++this.lastCheckY;
        }

        n = this.levels;
        if (this.level.getGameTime() % 80L == 0L) {
            if (!this.beamSections.isEmpty()) {
                this.updateBase(i, j, k);
            }

            if (this.levels > 0 && !this.beamSections.isEmpty()) {
                this.applyEffects();
                this.playSound(SoundEvents.BEACON_AMBIENT);
            }
        }

        if (this.lastCheckY >= l) {
            this.lastCheckY = -1;
            boolean bl = n > 0;
            this.beamSections = this.checkingBeamSections;
            if (!this.level.isClientSide) {
                boolean bl2 = this.levels > 0;
                if (!bl && bl2) {
                    this.playSound(SoundEvents.BEACON_ACTIVATE);
                    Iterator var14 = this.level.getEntitiesOfClass(ServerPlayer.class, (new AABB((double)i, (double)j, (double)k, (double)i, (double)(j - 4), (double)k)).inflate(10.0, 5.0, 10.0)).iterator();

                    while(var14.hasNext()) {
                        ServerPlayer serverPlayer = (ServerPlayer)var14.next();
                        CriteriaTriggers.CONSTRUCT_BEACON.trigger(serverPlayer, this);
                    }
                } else if (bl && !bl2) {
                    this.playSound(SoundEvents.BEACON_DEACTIVATE);
                }
            }
        }

    }

    private void updateBase(int i, int j, int k) {
        this.levels = 0;

        for(int l = 1; l <= 4; this.levels = l++) {
            int m = j - l;
            if (m < 0) {
                break;
            }

            boolean bl = true;

            for(int n = i - l; n <= i + l && bl; ++n) {
                for(int o = k - l; o <= k + l; ++o) {
                    Block block = this.level.getBlockState(new BlockPos(n, m, o)).getBlock();
                    if (block != Blocks.EMERALD_BLOCK && block != Blocks.GOLD_BLOCK && block != Blocks.DIAMOND_BLOCK && block != Blocks.IRON_BLOCK) {
                        bl = false;
                        break;
                    }
                }
            }

            if (!bl) {
                break;
            }
        }

    }

    public void setRemoved() {
        this.playSound(SoundEvents.BEACON_DEACTIVATE);
        super.setRemoved();
    }

    private void applyEffects() {
        if (!this.level.isClientSide && this.primaryPower != null) {
            double d = (double)(this.levels * 10 + 10);
            int i = 0;
            if (this.levels >= 4 && this.primaryPower == this.secondaryPower) {
                i = 1;
            }

            int j = (9 + this.levels * 2) * 20;
            AABB aABB = (new AABB(this.worldPosition)).inflate(d).expandTowards(0.0, (double)this.level.getMaxBuildHeight(), 0.0);
            List<Player> list = this.level.getEntitiesOfClass(Player.class, aABB);
            Iterator var7 = list.iterator();

            Player player2;
            while(var7.hasNext()) {
                player2 = (Player)var7.next();
                player2.addEffect(new MobEffectInstance(this.primaryPower, j, i, true, true));
            }

            if (this.levels >= 4 && this.primaryPower != this.secondaryPower && this.secondaryPower != null) {
                var7 = list.iterator();

                while(var7.hasNext()) {
                    player2 = (Player)var7.next();
                    player2.addEffect(new MobEffectInstance(this.secondaryPower, j, 0, true, true));
                }
            }

        }
    }

    public void playSound(SoundEvent soundEvent) {
        this.level.playSound((Player)null, (BlockPos)this.worldPosition, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public List<BeaconBeamSection> getBeamSections() {
        return (List)(this.levels == 0 ? ImmutableList.of() : this.beamSections);
    }

    public int getLevels() {
        return this.levels;
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 3, this.getUpdateTag());
    }

    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    @Nullable
    private static MobEffect getValidEffectById(int i) {
        MobEffect mobEffect = MobEffect.byId(i);
        return VALID_EFFECTS.contains(mobEffect) ? mobEffect : null;
    }

    @Environment(EnvType.CLIENT)
    public double getViewDistance() {
        return 65536.0;
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.primaryPower = getValidEffectById(compoundTag.getInt("Primary"));
        this.secondaryPower = getValidEffectById(compoundTag.getInt("Secondary"));
        if (compoundTag.contains("CustomName", 8)) {
            this.name = Component.Serializer.fromJson(compoundTag.getString("CustomName"));
        }

        this.lockKey = LockCode.fromTag(compoundTag);
    }

    public CompoundTag save(CompoundTag compoundTag) {
        super.save(compoundTag);
        compoundTag.putInt("Primary", MobEffect.getId(this.primaryPower));
        compoundTag.putInt("Secondary", MobEffect.getId(this.secondaryPower));
        compoundTag.putInt("Levels", this.levels);
        if (this.name != null) {
            compoundTag.putString("CustomName", Component.Serializer.toJson(this.name));
        }

        this.lockKey.addToTag(compoundTag);
        return compoundTag;
    }

    public void setCustomName(@Nullable Component component) {
        this.name = component;
    }

    @Nullable
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return BaseContainerBlockEntity.canUnlock(player, this.lockKey, this.getDisplayName()) ? new BeaconMenu(i, inventory, this.dataAccess, ContainerLevelAccess.create(this.level, this.getBlockPos())) : null;
    }

    public Component getDisplayName() {
        return (Component)(this.name != null ? this.name : new TranslatableComponent("container.beacon", new Object[0]));
    }

    static {
        BEACON_EFFECTS = new MobEffect[][]{{MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED}, {MobEffects.DAMAGE_RESISTANCE, MobEffects.JUMP}, {MobEffects.DAMAGE_BOOST}, {MobEffects.REGENERATION}};
        VALID_EFFECTS = (Set)Arrays.stream(BEACON_EFFECTS).flatMap(Arrays::stream).collect(Collectors.toSet());
    }

    public static class BeaconBeamSection {
        private final float[] color;
        private int height;

        public BeaconBeamSection(float[] fs) {
            this.color = fs;
            this.height = 1;
        }

        protected void increaseHeight() {
            ++this.height;
        }

        @Environment(EnvType.CLIENT)
        public float[] getColor() {
            return this.color;
        }

        @Environment(EnvType.CLIENT)
        public int getHeight() {
            return this.height;
        }
    }
}

