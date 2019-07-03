package net.minecraft.block.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_3432227;
import net.minecraft.unmapped.C_3672670;
import net.minecraft.unmapped.C_5322126;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.HeightMap;

public class BeaconBlockEntity extends BlockEntity implements NamedMenuProvider, Tickable {
    public static final StatusEffect[][] EFFECTS = new StatusEffect[][]{
        {StatusEffects.SPEED, StatusEffects.HASTE},
        {StatusEffects.RESISTANCE, StatusEffects.JUMP_BOOST},
        {StatusEffects.STRENGTH},
        {StatusEffects.REGENERATION}
    };
    private static final Set<StatusEffect> VALID_EFFECTS = Arrays.stream(EFFECTS).flatMap(Arrays::stream).collect(Collectors.toSet());
    private List<BeaconBlockEntity.BeamSection> f_3398209 = Lists.newArrayList();
    private List<BeaconBlockEntity.BeamSection> f_6718533 = Lists.newArrayList();
    private int levels = 0;
    private int f_4732721 = -1;
    @Nullable
    private StatusEffect primaryEffect;
    @Nullable
    private StatusEffect secondaryEffect;
    @Nullable
    private Text customName;
    private InventoryLock f_9334472 = InventoryLock.NONE;
    private final C_3432227 f_7991228 = new C_3432227() {
        @Override
        public int m_9543627(int i) {
            switch (i) {
                case 0:
                    return BeaconBlockEntity.this.levels;
                case 1:
                    return StatusEffect.getId(BeaconBlockEntity.this.primaryEffect);
                case 2:
                    return StatusEffect.getId(BeaconBlockEntity.this.secondaryEffect);
                default:
                    return 0;
            }
        }

        @Override
        public void m_4029398(int i, int j) {
            switch (i) {
                case 0:
                    BeaconBlockEntity.this.levels = j;
                    break;
                case 1:
                    if (!BeaconBlockEntity.this.world.isClient && !BeaconBlockEntity.this.f_3398209.isEmpty()) {
                        BeaconBlockEntity.this.playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT);
                    }

                    BeaconBlockEntity.this.primaryEffect = BeaconBlockEntity.getBeaconEffect(j);
                    break;
                case 2:
                    BeaconBlockEntity.this.secondaryEffect = BeaconBlockEntity.getBeaconEffect(j);
            }
        }

        @Override
        public int m_7275924() {
            return 3;
        }
    };

    public BeaconBlockEntity() {
        super(BlockEntityType.BEACON);
    }

    @Override
    public void tick() {
        int i = this.pos.getX();
        int j = this.pos.getY();
        int k = this.pos.getZ();
        BlockPos blockPos;
        if (this.f_4732721 < j) {
            blockPos = this.pos;
            this.f_6718533 = Lists.newArrayList();
            this.f_4732721 = blockPos.getY() - 1;
        } else {
            blockPos = new BlockPos(i, this.f_4732721 + 1, k);
        }

        BeaconBlockEntity.BeamSection beamSection = this.f_6718533.isEmpty() ? null : this.f_6718533.get(this.f_6718533.size() - 1);
        int l = this.world.getHeight(HeightMap.Type.WORLD_SURFACE, i, k);

        for (int m = 0; m < 10 && blockPos.getY() <= l; m++) {
            BlockState blockState = this.world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (block instanceof C_5322126) {
                float[] fs = ((C_5322126)block).m_6402304().getTextureDiffuseColors();
                if (this.f_6718533.size() <= 1) {
                    beamSection = new BeaconBlockEntity.BeamSection(fs);
                    this.f_6718533.add(beamSection);
                } else if (beamSection != null) {
                    if (Arrays.equals(fs, beamSection.color)) {
                        beamSection.incrementHeight();
                    } else {
                        beamSection = new BeaconBlockEntity.BeamSection(
                            new float[]{(beamSection.color[0] + fs[0]) / 2.0F, (beamSection.color[1] + fs[1]) / 2.0F, (beamSection.color[2] + fs[2]) / 2.0F}
                        );
                        this.f_6718533.add(beamSection);
                    }
                }
            } else {
                if (beamSection == null || blockState.getOpacity(this.world, blockPos) >= 15 && block != Blocks.BEDROCK) {
                    this.f_6718533.clear();
                    this.f_4732721 = l;
                    break;
                }

                beamSection.incrementHeight();
            }

            blockPos = blockPos.up();
            this.f_4732721++;
        }

        int n = this.levels;
        if (this.world.getTime() % 80L == 0L) {
            if (!this.f_3398209.isEmpty()) {
                this.m_8146048(i, j, k);
            }

            if (this.levels > 0 && !this.f_3398209.isEmpty()) {
                this.spreadEffects();
                this.playSound(SoundEvents.BLOCK_BEACON_AMBIENT);
            }
        }

        if (this.f_4732721 >= l) {
            this.f_4732721 = -1;
            boolean bl = n > 0;
            this.f_3398209 = this.f_6718533;
            if (!this.world.isClient) {
                boolean bl2 = this.levels > 0;
                if (!bl && bl2) {
                    this.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE);

                    for (ServerPlayerEntity serverPlayerEntity : this.world
                        .m_8025410(ServerPlayerEntity.class, new Box(i, j, k, i, j - 4, k).grown(10.0, 5.0, 10.0))) {
                        CriterionTriggers.CONSTRUCT_BEACON.run(serverPlayerEntity, this);
                    }
                } else if (bl && !bl2) {
                    this.playSound(SoundEvents.f_7534772);
                }
            }
        }
    }

    private void m_8146048(int i, int j, int k) {
        this.levels = 0;

        for (int l = 1; l <= 4; this.levels = l++) {
            int m = j - l;
            if (m < 0) {
                break;
            }

            boolean bl = true;

            for (int n = i - l; n <= i + l && bl; n++) {
                for (int o = k - l; o <= k + l; o++) {
                    Block block = this.world.getBlockState(new BlockPos(n, m, o)).getBlock();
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

    @Override
    public void markRemoved() {
        this.playSound(SoundEvents.f_7534772);
        super.markRemoved();
    }

    private void spreadEffects() {
        if (!this.world.isClient && this.primaryEffect != null) {
            double d = this.levels * 10 + 10;
            int i = 0;
            if (this.levels >= 4 && this.primaryEffect == this.secondaryEffect) {
                i = 1;
            }

            int j = (9 + this.levels * 2) * 20;
            Box box = new Box(this.pos).expand(d).expanded(0.0, this.world.getHeight(), 0.0);
            List<PlayerEntity> list = this.world.m_8025410(PlayerEntity.class, box);

            for (PlayerEntity playerEntity : list) {
                playerEntity.addStatusEffect(new StatusEffectInstance(this.primaryEffect, j, i, true, true));
            }

            if (this.levels >= 4 && this.primaryEffect != this.secondaryEffect && this.secondaryEffect != null) {
                for (PlayerEntity playerEntity2 : list) {
                    playerEntity2.addStatusEffect(new StatusEffectInstance(this.secondaryEffect, j, 0, true, true));
                }
            }
        }
    }

    public void playSound(SoundEvent soundEvent) {
        this.world.playSound(null, this.pos, soundEvent, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public List<BeaconBlockEntity.BeamSection> getBeamSections() {
        return this.levels == 0 ? ImmutableList.of() : this.f_3398209;
    }

    public int getLevel() {
        return this.levels;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 3, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    @Nullable
    private static StatusEffect getBeaconEffect(int i) {
        StatusEffect statusEffect = StatusEffect.byId(i);
        return VALID_EFFECTS.contains(statusEffect) ? statusEffect : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public double getSquaredViewDistance() {
        return 65536.0;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.primaryEffect = getBeaconEffect(nbtCompound.getInt("Primary"));
        this.secondaryEffect = getBeaconEffect(nbtCompound.getInt("Secondary"));
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }

        this.f_9334472 = InventoryLock.fromNbt(nbtCompound);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putInt("Primary", StatusEffect.getId(this.primaryEffect));
        nbtCompound.putInt("Secondary", StatusEffect.getId(this.secondaryEffect));
        nbtCompound.putInt("Levels", this.levels);
        if (this.customName != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(this.customName));
        }

        this.f_9334472.writeNbt(nbtCompound);
        return nbtCompound;
    }

    public void setCustomName(@Nullable Text text) {
        this.customName = text;
    }

    @Nullable
    @Override
    public InventoryMenu createMenu(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return InventoryBlockEntity.m_5338903(playerEntity, this.f_9334472, this.getDisplayName())
            ? new BeaconMenu(i, playerInventory, this.f_7991228, C_3672670.m_4648850(this.world, this.getPos()))
            : null;
    }

    @Override
    public Text getDisplayName() {
        return this.customName != null ? this.customName : new TranslatableText("container.beacon");
    }

    public static class BeamSection {
        private final float[] color;
        private int height;

        public BeamSection(float[] fs) {
            this.color = fs;
            this.height = 1;
        }

        protected void incrementHeight() {
            this.height++;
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

