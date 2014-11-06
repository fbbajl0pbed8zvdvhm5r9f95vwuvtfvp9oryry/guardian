package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Box;

public class BeaconBlockEntity extends InventoryBlockEntity implements Tickable, Inventory {
    public static final StatusEffect[][] EFFECTS = new StatusEffect[][]{
        {StatusEffect.SPEED, StatusEffect.HASTE}, {StatusEffect.RESISTANCE, StatusEffect.JUMP_BOOST}, {StatusEffect.STRENGTH}, {StatusEffect.REGENERATION}
    };
    private final List beamSections = Lists.newArrayList();
    @Environment(EnvType.CLIENT)
    private long lastBeamRenderTime;
    @Environment(EnvType.CLIENT)
    private float beamAngle;
    private boolean active;
    private int levels = -1;
    private int primaryEffect;
    private int secondaryEffect;
    private ItemStack inventory;
    private String customName;

    @Override
    public void tick() {
        if (this.world.getTime() % 80L == 0L) {
            this.update();
        }
    }

    public void update() {
        this.updateLevels();
        this.spreadEffects();
    }

    private void spreadEffects() {
        if (this.active && this.levels > 0 && !this.world.isClient && this.primaryEffect > 0) {
            double var1 = this.levels * 10 + 10;
            byte var3 = 0;
            if (this.levels >= 4 && this.primaryEffect == this.secondaryEffect) {
                var3 = 1;
            }

            int var4 = this.pos.getX();
            int var5 = this.pos.getY();
            int var6 = this.pos.getZ();
            Box var7 = new Box(var4, var5, var6, var4 + 1, var5 + 1, var6 + 1).grown(var1, var1, var1).expanded(0.0, this.world.getHeight(), 0.0);
            List var8 = this.world.getEntitiesOfType(PlayerEntity.class, var7);

            for (PlayerEntity var10 : var8) {
                var10.addStatusEffect(new StatusEffectInstance(this.primaryEffect, 180, var3, true, true));
            }

            if (this.levels >= 4 && this.primaryEffect != this.secondaryEffect && this.secondaryEffect > 0) {
                for (PlayerEntity var12 : var8) {
                    var12.addStatusEffect(new StatusEffectInstance(this.secondaryEffect, 180, 0, true, true));
                }
            }
        }
    }

    private void updateLevels() {
        int var1 = this.levels;
        int var2 = this.pos.getX();
        int var3 = this.pos.getY();
        int var4 = this.pos.getZ();
        this.levels = 0;
        this.beamSections.clear();
        this.active = true;
        BeaconBlockEntity__BeamSection var5 = new BeaconBlockEntity__BeamSection(SheepEntity.getColorRgb(DyeColor.WHITE));
        this.beamSections.add(var5);
        boolean var6 = true;
        BlockPos__Mutable var7 = new BlockPos__Mutable();

        for (int var8 = var3 + 1; var8 < this.world.getDimensionHeight(); var8++) {
            BlockState var9 = this.world.getBlockState(var7.set(var2, var8, var4));
            float[] var10;
            if (var9.getBlock() == Blocks.STAINED_GLASS) {
                var10 = SheepEntity.getColorRgb((DyeColor)var9.get(StainedGlassBlock.COLOR));
            } else {
                if (var9.getBlock() != Blocks.STAINED_GLASS_PANE) {
                    if (var9.getBlock().getOpacity() >= 15) {
                        this.active = false;
                        this.beamSections.clear();
                        break;
                    }

                    var5.incrementHeight();
                    continue;
                }

                var10 = SheepEntity.getColorRgb((DyeColor)var9.get(StainedGlassPaneBlock.COLOR));
            }

            if (!var6) {
                var10 = new float[]{(var5.getColor()[0] + var10[0]) / 2.0F, (var5.getColor()[1] + var10[1]) / 2.0F, (var5.getColor()[2] + var10[2]) / 2.0F};
            }

            if (Arrays.equals(var10, var5.getColor())) {
                var5.incrementHeight();
            } else {
                var5 = new BeaconBlockEntity__BeamSection(var10);
                this.beamSections.add(var5);
            }

            var6 = false;
        }

        if (this.active) {
            for (int var14 = 1; var14 <= 4; this.levels = var14++) {
                int var16 = var3 - var14;
                if (var16 < 0) {
                    break;
                }

                boolean var18 = true;

                for (int var11 = var2 - var14; var11 <= var2 + var14 && var18; var11++) {
                    for (int var12 = var4 - var14; var12 <= var4 + var14; var12++) {
                        Block var13 = this.world.getBlockState(new BlockPos(var11, var16, var12)).getBlock();
                        if (var13 != Blocks.EMERALD_BLOCK && var13 != Blocks.GOLD_BLOCK && var13 != Blocks.DIAMOND_BLOCK && var13 != Blocks.IRON_BLOCK) {
                            var18 = false;
                            break;
                        }
                    }
                }

                if (!var18) {
                    break;
                }
            }

            if (this.levels == 0) {
                this.active = false;
            }
        }

        if (!this.world.isClient && this.levels == 4 && var1 < this.levels) {
            for (PlayerEntity var17 : this.world.getEntitiesOfType(PlayerEntity.class, new Box(var2, var3, var4, var2, var3 - 4, var4).grown(10.0, 5.0, 10.0))) {
                var17.incrementStat(Achievements.ACTIVATE_MAX_BEACON);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List getBeamSections() {
        return this.beamSections;
    }

    @Environment(EnvType.CLIENT)
    public float getBeamAngle() {
        if (!this.active) {
            return 0.0F;
        }

        int var1 = (int)(this.world.getTime() - this.lastBeamRenderTime);
        this.lastBeamRenderTime = this.world.getTime();
        if (var1 > 1) {
            this.beamAngle -= var1 / 40.0F;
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

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 3, var1);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.primaryEffect = var1.getInt("Primary");
        this.secondaryEffect = var1.getInt("Secondary");
        this.levels = var1.getInt("Levels");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public double getSquaredViewDistance() {
        return 65536.0;
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("Primary", this.primaryEffect);
        var1.putInt("Secondary", this.secondaryEffect);
        var1.putInt("Levels", this.levels);
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public ItemStack getItem(int var1) {
        return var1 == 0 ? this.inventory : null;
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (var1 != 0 || this.inventory == null) {
            return null;
        } else if (var2 >= this.inventory.size) {
            ItemStack var3 = this.inventory;
            this.inventory = null;
            return var3;
        } else {
            this.inventory.size -= var2;
            return new ItemStack(this.inventory.getItem(), var2, this.inventory.getMetadata());
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (var1 == 0 && this.inventory != null) {
            ItemStack var2 = this.inventory;
            this.inventory = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        if (var1 == 0) {
            this.inventory = var2;
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.beacon";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return var2.getItem() == Items.EMERALD || var2.getItem() == Items.DIAMOND || var2.getItem() == Items.GOLD_INGOT || var2.getItem() == Items.IRON_INGOT;
    }

    @Override
    public String getMenuType() {
        return "minecraft:beacon";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new BeaconMenu(var1, this);
    }

    @Override
    public int getData(int var1) {
        switch (var1) {
            case 0:
                return this.levels;
            case 1:
                return this.primaryEffect;
            case 2:
                return this.secondaryEffect;
            default:
                return 0;
        }
    }

    @Override
    public void setData(int var1, int var2) {
        switch (var1) {
            case 0:
                this.levels = var2;
                break;
            case 1:
                this.primaryEffect = var2;
                break;
            case 2:
                this.secondaryEffect = var2;
        }
    }

    @Override
    public int getDataSize() {
        return 3;
    }

    @Override
    public void clear() {
        this.inventory = null;
    }

    @Override
    public boolean doEvent(int var1, int var2) {
        if (var1 == 1) {
            this.update();
            return true;
        } else {
            return super.doEvent(var1, var2);
        }
    }
}

