package net.minecraft.block.entity;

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
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class BeaconBlockEntity extends InventoryBlockEntity implements SidedInventory, Tickable {
    public static final StatusEffect[][] EFFECTS = new StatusEffect[][]{
        {StatusEffects.SPEED, StatusEffects.HASTE},
        {StatusEffects.RESISTANCE, StatusEffects.JUMP_BOOST},
        {StatusEffects.STRENGTH},
        {StatusEffects.REGENERATION}
    };
    private static final Set<StatusEffect> VALID_EFFECTS = Arrays.stream(EFFECTS).flatMap(Arrays::stream).collect(Collectors.toSet());
    private final List<BeaconBlockEntity.BeamSection> beamSections = Lists.newArrayList();
    @Environment(EnvType.CLIENT)
    private long lastBeamRenderTime;
    @Environment(EnvType.CLIENT)
    private float beamAngle;
    private boolean active;
    private boolean wasActive;
    private int levels = -1;
    @Nullable
    private StatusEffect primaryEffect;
    @Nullable
    private StatusEffect secondaryEffect;
    private ItemStack inventory = ItemStack.EMPTY;
    private Text customName;

    public BeaconBlockEntity() {
        super(BlockEntityType.BEACON);
    }

    @Override
    public void tick() {
        if (this.world.getTime() % 80L == 0L) {
            this.update();
            if (this.active) {
                this.playSound(SoundEvents.BLOCK_BEACON_AMBIENT);
            }
        }

        if (!this.world.isClient && this.active != this.wasActive) {
            this.wasActive = this.active;
            this.playSound(this.active ? SoundEvents.BLOCK_BEACON_ACTIVATE : SoundEvents.BLOCK_BEACON_DEACTIVATE);
        }
    }

    public void update() {
        if (this.world != null) {
            this.updateLevels();
            this.spreadEffects();
        }
    }

    public void playSound(SoundEvent soundEvent) {
        this.world.playSound(null, this.pos, soundEvent, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    private void spreadEffects() {
        if (this.active && this.levels > 0 && !this.world.isClient && this.primaryEffect != null) {
            double d = this.levels * 10 + 10;
            int i = 0;
            if (this.levels >= 4 && this.primaryEffect == this.secondaryEffect) {
                i = 1;
            }

            int j = (9 + this.levels * 2) * 20;
            int k = this.pos.getX();
            int l = this.pos.getY();
            int m = this.pos.getZ();
            Box box = new Box(k, l, m, k + 1, l + 1, m + 1).expand(d).expanded(0.0, this.world.getHeight(), 0.0);
            List<PlayerEntity> list = this.world.getEntities(PlayerEntity.class, box);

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

    private void updateLevels() {
        int i = this.pos.getX();
        int j = this.pos.getY();
        int k = this.pos.getZ();
        int l = this.levels;
        this.levels = 0;
        this.beamSections.clear();
        this.active = true;
        BeaconBlockEntity.BeamSection beamSection = new BeaconBlockEntity.BeamSection(DyeColor.WHITE.getTextureDiffuseColors());
        this.beamSections.add(beamSection);
        boolean bl = true;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int m = j + 1; m < 256; m++) {
            BlockState blockState = this.world.getBlockState(mutable.set(i, m, k));
            Block block = blockState.getBlock();
            float[] fs;
            if (block instanceof StainedGlassBlock) {
                fs = ((StainedGlassBlock)block).getColor().getTextureDiffuseColors();
            } else {
                if (!(block instanceof StainedGlassPaneBlock)) {
                    if (blockState.getOpacity(this.world, mutable) >= 15 && block != Blocks.BEDROCK) {
                        this.active = false;
                        this.beamSections.clear();
                        break;
                    }

                    beamSection.incrementHeight();
                    continue;
                }

                fs = ((StainedGlassPaneBlock)block).getColor().getTextureDiffuseColors();
            }

            if (!bl) {
                fs = new float[]{
                    (beamSection.getColor()[0] + fs[0]) / 2.0F, (beamSection.getColor()[1] + fs[1]) / 2.0F, (beamSection.getColor()[2] + fs[2]) / 2.0F
                };
            }

            if (Arrays.equals(fs, beamSection.getColor())) {
                beamSection.incrementHeight();
            } else {
                beamSection = new BeaconBlockEntity.BeamSection(fs);
                this.beamSections.add(beamSection);
            }

            bl = false;
        }

        if (this.active) {
            for (int n = 1; n <= 4; this.levels = n++) {
                int o = j - n;
                if (o < 0) {
                    break;
                }

                boolean bl2 = true;

                for (int p = i - n; p <= i + n && bl2; p++) {
                    for (int q = k - n; q <= k + n; q++) {
                        Block block2 = this.world.getBlockState(new BlockPos(p, o, q)).getBlock();
                        if (block2 != Blocks.EMERALD_BLOCK && block2 != Blocks.GOLD_BLOCK && block2 != Blocks.DIAMOND_BLOCK && block2 != Blocks.IRON_BLOCK) {
                            bl2 = false;
                            break;
                        }
                    }
                }

                if (!bl2) {
                    break;
                }
            }

            if (this.levels == 0) {
                this.active = false;
            }
        }

        if (!this.world.isClient && l < this.levels) {
            for (ServerPlayerEntity serverPlayerEntity : this.world.getEntities(ServerPlayerEntity.class, new Box(i, j, k, i, j - 4, k).grown(10.0, 5.0, 10.0))) {
                CriterionTriggers.CONSTRUCT_BEACON.run(serverPlayerEntity, this);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List<BeaconBlockEntity.BeamSection> getBeamSections() {
        return this.beamSections;
    }

    @Environment(EnvType.CLIENT)
    public float getBeamAngle() {
        if (!this.active) {
            return 0.0F;
        }

        int i = (int)(this.world.getTime() - this.lastBeamRenderTime);
        this.lastBeamRenderTime = this.world.getTime();
        if (i > 1) {
            this.beamAngle -= i / 40.0F;
            if (this.beamAngle < 0.0F) {
                this.beamAngle = 0.0F;
            }
        }

        this.beamAngle += 0.025F;
        if (this.beamAngle > 1.0F) {
            this.beamAngle = 1.0F;
        }

        return this.beamAngle;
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
        this.levels = nbtCompound.getInt("Levels");
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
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

        return nbtCompound;
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int i) {
        return i == 0 ? this.inventory : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        if (i != 0 || this.inventory.isEmpty()) {
            return ItemStack.EMPTY;
        } else if (j >= this.inventory.getSize()) {
            ItemStack itemStack = this.inventory;
            this.inventory = ItemStack.EMPTY;
            return itemStack;
        } else {
            return this.inventory.split(j);
        }
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        if (i == 0) {
            ItemStack itemStack = this.inventory;
            this.inventory = ItemStack.EMPTY;
            return itemStack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        if (i == 0) {
            this.inventory = itemStack;
        }
    }

    @Override
    public Text getName() {
        return this.customName != null ? this.customName : new TranslatableText("container.beacon");
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    public void setCustomName(@Nullable Text text) {
        this.customName = text;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return itemStack.getItem() == Items.EMERALD
            || itemStack.getItem() == Items.DIAMOND
            || itemStack.getItem() == Items.GOLD_INGOT
            || itemStack.getItem() == Items.IRON_INGOT;
    }

    @Override
    public String getMenuType() {
        return "minecraft:beacon";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new BeaconMenu(playerInventory, this);
    }

    @Override
    public int getData(int i) {
        switch (i) {
            case 0:
                return this.levels;
            case 1:
                return StatusEffect.getId(this.primaryEffect);
            case 2:
                return StatusEffect.getId(this.secondaryEffect);
            default:
                return 0;
        }
    }

    @Override
    public void setData(int i, int j) {
        switch (i) {
            case 0:
                this.levels = j;
                break;
            case 1:
                this.primaryEffect = getBeaconEffect(j);
                break;
            case 2:
                this.secondaryEffect = getBeaconEffect(j);
        }

        if (!this.world.isClient && i == 1 && this.active) {
            this.playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT);
        }
    }

    @Override
    public int getDataSize() {
        return 3;
    }

    @Override
    public void clear() {
        this.inventory = ItemStack.EMPTY;
    }

    @Override
    public boolean doEvent(int i, int j) {
        if (i == 1) {
            this.update();
            return true;
        } else {
            return super.doEvent(i, j);
        }
    }

    @Override
    public int[] getSlots(Direction direction) {
        return new int[0];
    }

    @Override
    public boolean canPushItem(int i, ItemStack itemStack, @Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
        return false;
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

        public float[] getColor() {
            return this.color;
        }

        @Environment(EnvType.CLIENT)
        public int getHeight() {
            return this.height;
        }
    }
}

