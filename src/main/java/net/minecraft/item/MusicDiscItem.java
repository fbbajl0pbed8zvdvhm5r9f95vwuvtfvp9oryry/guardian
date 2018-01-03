package net.minecraft.item;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class MusicDiscItem extends Item {
    private static final Map<SoundEvent, MusicDiscItem> RECORD_TYPES = Maps.newHashMap();
    private static final List<MusicDiscItem> RECORDS = Lists.newArrayList();
    private final int analogSignal;
    private final SoundEvent sound;

    protected MusicDiscItem(int i, SoundEvent soundEvent) {
        this.analogSignal = i;
        this.sound = soundEvent;
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.MISC);
        RECORD_TYPES.put(this.sound, this);
        RECORDS.add(this);
    }

    public static MusicDiscItem pick(Random random) {
        return RECORDS.get(random.nextInt(RECORDS.size()));
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.JUKEBOX && !blockState.get(JukeboxBlock.HAS_RECORD)) {
            ItemStack itemStack = itemUseContext.getItem();
            if (!world.isClient) {
                ((JukeboxBlock)Blocks.JUKEBOX).setRecord(world, blockPos, blockState, itemStack);
                world.doEvent(null, 1010, blockPos, Item.getId(this));
                itemStack.decrease(1);
                PlayerEntity playerEntity = itemUseContext.getPlayer();
                if (playerEntity != null) {
                    playerEntity.incrementStat(Stats.RECORDS_PLAYED);
                }
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }

    public int getAnalogSignal() {
        return this.analogSignal;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        list.add(this.getDescription());
    }

    @Environment(EnvType.CLIENT)
    public Text getDescription() {
        return new TranslatableText(this.getTranslationKey() + ".desc");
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

