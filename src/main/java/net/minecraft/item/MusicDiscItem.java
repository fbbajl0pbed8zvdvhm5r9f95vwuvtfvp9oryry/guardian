package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class MusicDiscItem extends Item {
    private static final Map<String, MusicDiscItem> RECORD_TYPES = Maps.newHashMap();
    public final String record;

    protected MusicDiscItem(String string) {
        this.record = string;
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.MISC);
        RECORD_TYPES.put("records." + string, this);
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.JUKEBOX && !blockState.get(JukeboxBlock.HAS_RECORD)) {
            if (!world.isClient) {
                ((JukeboxBlock)Blocks.JUKEBOX).setRecord(world, blockPos, blockState, itemStack);
                world.doEvent(null, 1005, blockPos, Item.getId(this));
                itemStack.size--;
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
        return I18n.translate("item.record." + this.record + ".desc");
    }

    @Override
    public Rarity getRarity(ItemStack itemStack) {
        return Rarity.RARE;
    }

    @Environment(EnvType.CLIENT)
    public static MusicDiscItem getByName(String string) {
        return RECORD_TYPES.get(string);
    }
}

