package net.minecraft.world.level.block;

public class MelonBlock extends StemGrownBlock {
    protected MelonBlock(Block.Properties properties) {
        super(properties);
    }

    public StemBlock getStem() {
        return (StemBlock)Blocks.MELON_STEM;
    }

    public AttachedStemBlock getAttachedStem() {
        return (AttachedStemBlock)Blocks.ATTACHED_MELON_STEM;
    }
}

