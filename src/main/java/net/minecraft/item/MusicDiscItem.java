package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.sound.SoundEvent;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class MusicDiscItem extends Item {
    private static final Map<SoundEvent, MusicDiscItem> RECORD_TYPES = Maps.newHashMap();
    private final SoundEvent sound;
    private final String record;

    protected MusicDiscItem(String string, SoundEvent soundEvent) {
        this.record = "item.record." + string + ".desc";
        this.sound = soundEvent;
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.MISC);
        RECORD_TYPES.put(this.sound, this);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.JUKEBOX && !blockState.get(JukeboxBlock.HAS_RECORD)) {
            JukeboxBlock jukeboxBlock = (JukeboxBlock)Blocks.JUKEBOX;
            jukeboxBlock.m_24344740(world, blockPos, true);
            if (!world.isClient) {
                ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
                jukeboxBlock.setRecord(world, blockPos, blockState, itemStack);
                world.doEvent(null, 1010, blockPos, Item.getId(this));
                itemStack.decrease(1);
                playerEntity.incrementStat(Stats.RECORDS_PLAYED);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        list.add(this.getDescription());
    }

    @Environment(EnvType.CLIENT)
    public String getDescription() {
        return I18n.translate(this.record);
    }

    @Override
    public Rarity getRarity(ItemStack itemStack) {
        return Rarity.RARE;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static MusicDiscItem getByName(SoundEvent soundEvent) {
        return RECORD_TYPES.get(soundEvent);
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent getSound() {
        return this.sound;
    }
}

