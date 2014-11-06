package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2227;
import net.minecraft.class_2553;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class BeaconBlockEntity extends LockableContainerBlockEntity implements Tickable, Inventory {
    public static final StatusEffect[][] EFFECTS = new StatusEffect[][]{
        {StatusEffect.SPEED, StatusEffect.HASTE}, {StatusEffect.RESISTANCE, StatusEffect.JUMP_BOOST}, {StatusEffect.STRENGTH}, {StatusEffect.REGENERATION}
    };
    private final List beamSegments = Lists.newArrayList();
    @Environment(EnvType.CLIENT)
    private long lastBeamRenderTime;
    @Environment(EnvType.CLIENT)
    private float beamSpeed;
    private boolean hasValidBase;
    private int levels = -1;
    private int primary;
    private int secondary;
    private ItemStack priceStack;
    private String customName;

    @Override
    public void tick() {
        if (this.world.getLastUpdateTime() % 80L == 0L) {
            this.tickBeacon();
        }
    }

    public void tickBeacon() {
        this.updateBeam();
        this.addPlayerEffects();
    }

    private void addPlayerEffects() {
        if (this.hasValidBase && this.levels > 0 && !this.world.isClient && this.primary > 0) {
            double var1 = this.levels * 10 + 10;
            byte var3 = 0;
            if (this.levels >= 4 && this.primary == this.secondary) {
                var3 = 1;
            }

            int var4 = this.pos.getX();
            int var5 = this.pos.getY();
            int var6 = this.pos.getZ();
            Box var7 = new Box(var4, var5, var6, var4 + 1, var5 + 1, var6 + 1).expand(var1, var1, var1).stretch(0.0, this.world.getMaxBuildHeight(), 0.0);
            List var8 = this.world.getEntitiesInBox(PlayerEntity.class, var7);

            for (PlayerEntity var10 : var8) {
                var10.addStatusEffect(new StatusEffectInstance(this.primary, 180, var3, true, true));
            }

            if (this.levels >= 4 && this.primary != this.secondary && this.secondary > 0) {
                for (PlayerEntity var12 : var8) {
                    var12.addStatusEffect(new StatusEffectInstance(this.secondary, 180, 0, true, true));
                }
            }
        }
    }

    private void updateBeam() {
        int var1 = this.levels;
        int var2 = this.pos.getX();
        int var3 = this.pos.getY();
        int var4 = this.pos.getZ();
        this.levels = 0;
        this.beamSegments.clear();
        this.hasValidBase = true;
        class_2227 var5 = new class_2227(SheepEntity.getDyedColor(DyeColor.WHITE));
        this.beamSegments.add(var5);
        boolean var6 = true;
        class_2553 var7 = new class_2553();

        for (int var8 = var3 + 1; var8 < this.world.getEffectiveHeight(); var8++) {
            BlockState var9 = this.world.getBlockState(var7.method_10512(var2, var8, var4));
            float[] var10;
            if (var9.getBlock() == Blocks.STAINED_GLASS) {
                var10 = SheepEntity.getDyedColor((DyeColor)var9.get(StainedGlassBlock.COLOR));
            } else {
                if (var9.getBlock() != Blocks.STAINED_GLASS_PANE) {
                    if (var9.getBlock().getOpacity() >= 15) {
                        this.hasValidBase = false;
                        this.beamSegments.clear();
                        break;
                    }

                    var5.method_8978();
                    continue;
                }

                var10 = SheepEntity.getDyedColor((DyeColor)var9.get(StainedGlassPaneBlock.COLOR));
            }

            if (!var6) {
                var10 = new float[]{
                    (var5.method_8979()[0] + var10[0]) / 2.0F, (var5.method_8979()[1] + var10[1]) / 2.0F, (var5.method_8979()[2] + var10[2]) / 2.0F
                };
            }

            if (Arrays.equals(var10, var5.method_8979())) {
                var5.method_8978();
            } else {
                var5 = new class_2227(var10);
                this.beamSegments.add(var5);
            }

            var6 = false;
        }

        if (this.hasValidBase) {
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
                this.hasValidBase = false;
            }
        }

        if (!this.world.isClient && this.levels == 4 && var1 < this.levels) {
            for (PlayerEntity var17 : this.world.getEntitiesInBox(PlayerEntity.class, new Box(var2, var3, var4, var2, var3 - 4, var4).expand(10.0, 5.0, 10.0))) {
                var17.incrementStat(AchievementsAndCriterions.FULL_BEACON);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List getBeamSegments() {
        return this.beamSegments;
    }

    @Environment(EnvType.CLIENT)
    public float getBeamSpeed() {
        if (!this.hasValidBase) {
            return 0.0F;
        }

        int var1 = (int)(this.world.getLastUpdateTime() - this.lastBeamRenderTime);
        this.lastBeamRenderTime = this.world.getLastUpdateTime();
        if (var1 > 1) {
            this.beamSpeed -= var1 / 40.0F;
            if (this.beamSpeed < 0.0F) {
                this.beamSpeed = 0.0F;
            }
        }

        this.beamSpeed += 0.025F;
        if (this.beamSpeed > 1.0F) {
            this.beamSpeed = 1.0F;
        }

        return this.beamSpeed;
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 3, var1);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.primary = var1.getInt("Primary");
        this.secondary = var1.getInt("Secondary");
        this.levels = var1.getInt("Levels");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public double getSquaredRenderDistance() {
        return 65536.0;
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putInt("Primary", this.primary);
        var1.putInt("Secondary", this.secondary);
        var1.putInt("Levels", this.levels);
    }

    @Override
    public int getInvSize() {
        return 1;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 == 0 ? this.priceStack : null;
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (var1 != 0 || this.priceStack == null) {
            return null;
        } else if (var2 >= this.priceStack.count) {
            ItemStack var3 = this.priceStack;
            this.priceStack = null;
            return var3;
        } else {
            this.priceStack.count -= var2;
            return new ItemStack(this.priceStack.getItem(), var2, this.priceStack.getData());
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (var1 == 0 && this.priceStack != null) {
            ItemStack var2 = this.priceStack;
            this.priceStack = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        if (var1 == 0) {
            this.priceStack = var2;
        }
    }

    @Override
    public String getTranslationKey() {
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
    public int getInvMaxStackAmount() {
        return 1;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return var2.getItem() == Items.EMERALD || var2.getItem() == Items.DIAMOND || var2.getItem() == Items.GOLD_INGOT || var2.getItem() == Items.IRON_INGOT;
    }

    @Override
    public String getId() {
        return "minecraft:beacon";
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new BeaconScreenHandler(var1, this);
    }

    @Override
    public int getProperty(int var1) {
        switch (var1) {
            case 0:
                return this.levels;
            case 1:
                return this.primary;
            case 2:
                return this.secondary;
            default:
                return 0;
        }
    }

    @Override
    public void setProperty(int var1, int var2) {
        switch (var1) {
            case 0:
                this.levels = var2;
                break;
            case 1:
                this.primary = var2;
                break;
            case 2:
                this.secondary = var2;
        }
    }

    @Override
    public int getProperties() {
        return 3;
    }

    @Override
    public void clear() {
        this.priceStack = null;
    }

    @Override
    public boolean onBlockAction(int var1, int var2) {
        if (var1 == 1) {
            this.tickBeacon();
            return true;
        } else {
            return super.onBlockAction(var1, var2);
        }
    }
}

