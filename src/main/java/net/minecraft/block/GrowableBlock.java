package net.minecraft.block;

public abstract class GrowableBlock extends Block {
    public GrowableBlock(Block.Properties properties) {
        super(properties);
    }

    public abstract StemBlock getStemBlock();

    public abstract AttachedPlantStem getAttachedPlantStem();
}

