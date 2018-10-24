package net.minecraft.block;

public class MelonBlock extends GrowableBlock {
    protected MelonBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public StemBlock getStemBlock() {
        return (StemBlock)Blocks.MELON_STEM;
    }

    @Override
    public AttachedPlantStem getAttachedPlantStem() {
        return (AttachedPlantStem)Blocks.ATTACHED_MELON_STEM;
    }
}

