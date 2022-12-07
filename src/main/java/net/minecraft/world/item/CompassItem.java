package net.minecraft.world.item;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;

public class CompassItem extends Item implements Vanishable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String TAG_LODESTONE_POS = "LodestonePos";
    public static final String TAG_LODESTONE_DIMENSION = "LodestoneDimension";
    public static final String TAG_LODESTONE_TRACKED = "LodestoneTracked";

    public CompassItem(Item.Properties properties) {
        super(properties);
    }

    public static boolean isLodestoneCompass(ItemStack stack) {
        CompoundTag compoundTag = stack.getTag();
        return compoundTag != null && (compoundTag.contains("LodestoneDimension") || compoundTag.contains("LodestonePos"));
    }

    private static Optional<ResourceKey<Level>> getLodestoneDimension(CompoundTag compoundTag) {
        return Level.RESOURCE_KEY_CODEC.parse(NbtOps.INSTANCE, compoundTag.get("LodestoneDimension")).result();
    }

    @Nullable
    public static GlobalPos getLodestonePosition(CompoundTag compoundTag) {
        boolean bl = compoundTag.contains("LodestonePos");
        boolean bl2 = compoundTag.contains("LodestoneDimension");
        if (bl && bl2) {
            Optional<ResourceKey<Level>> optional = getLodestoneDimension(compoundTag);
            if (optional.isPresent()) {
                BlockPos blockPos = NbtUtils.readBlockPos(compoundTag.getCompound("LodestonePos"));
                return GlobalPos.of(optional.get(), blockPos);
            }
        }

        return null;
    }

    @Nullable
    public static GlobalPos getSpawnPosition(Level level) {
        return level.dimensionType().natural() ? GlobalPos.of(level.dimension(), level.getSharedSpawnPos()) : null;
    }

    /**
     * Returns {@code true} if this item has an enchantment glint. By default, this returns <code>stack.isItemEnchanted()</code>, but other items can override it (for instance, written books always return true).
     * 
     * Note that if you override this method, you generally want to also call the super version (on {@link Item}) to get the glint for enchanted items. Of course, that is unnecessary if the overwritten version always returns true.
     */
    @Override
    public boolean isFoil(ItemStack stack) {
        return isLodestoneCompass(stack) || super.isFoil(stack);
    }

    /**
     * Called each tick as long the item is in a player's inventory. Used by maps to check if it's in a player's hand and update its contents.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int itemSlot, boolean isSelected) {
        if (!level.isClientSide) {
            if (isLodestoneCompass(stack)) {
                CompoundTag compoundTag = stack.getOrCreateTag();
                if (compoundTag.contains("LodestoneTracked") && !compoundTag.getBoolean("LodestoneTracked")) {
                    return;
                }

                Optional<ResourceKey<Level>> optional = getLodestoneDimension(compoundTag);
                if (optional.isPresent() && optional.get() == level.dimension() && compoundTag.contains("LodestonePos")) {
                    BlockPos blockPos = NbtUtils.readBlockPos(compoundTag.getCompound("LodestonePos"));
                    if (!level.isInWorldBounds(blockPos) || !((ServerLevel)level).getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos)) {
                        compoundTag.remove("LodestonePos");
                    }
                }
            }
        }
    }

    /**
     * Called when this item is used when targeting a Block
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos blockPos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getBlockState(blockPos).is(Blocks.LODESTONE)) {
            return super.useOn(context);
        }

        level.playSound((Player)null, blockPos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
        Player player = context.getPlayer();
        ItemStack itemStack = context.getItemInHand();
        boolean bl = !player.getAbilities().instabuild && itemStack.getCount() == 1;
        if (bl) {
            this.addLodestoneTags(level.dimension(), blockPos, itemStack.getOrCreateTag());
        } else {
            ItemStack itemStack2 = new ItemStack(Items.COMPASS, 1);
            CompoundTag compoundTag = itemStack.hasTag() ? itemStack.getTag().copy() : new CompoundTag();
            itemStack2.setTag(compoundTag);
            if (!player.getAbilities().instabuild) {
                itemStack.shrink(1);
            }

            this.addLodestoneTags(level.dimension(), blockPos, compoundTag);
            if (!player.getInventory().add(itemStack2)) {
                player.drop(itemStack2, false);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void addLodestoneTags(ResourceKey<Level> lodestoneDimension, BlockPos lodestonePos, CompoundTag compoundTag) {
        compoundTag.put("LodestonePos", NbtUtils.writeBlockPos(lodestonePos));
        Level.RESOURCE_KEY_CODEC
            .encodeStart(NbtOps.INSTANCE, lodestoneDimension)
            .resultOrPartial(LOGGER::error)
            .ifPresent(tag -> compoundTag.put("LodestoneDimension", tag));
        compoundTag.putBoolean("LodestoneTracked", true);
    }

    /**
     * Returns the unlocalized name of this item. This version accepts an ItemStack so different stacks can have different names based on their damage or NBT.
     */
    @Override
    public String getDescriptionId(ItemStack stack) {
        return isLodestoneCompass(stack) ? "item.minecraft.lodestone_compass" : super.getDescriptionId(stack);
    }
}

