package net.minecraft.world.gen.structure;

public class MineshaftStructure extends StructureFeature {
    @Override
    protected boolean isFeatureChunk(int var1, int var2) {
        return this.random.nextInt(100) == 0 && this.random.nextInt(80) < Math.max(Math.abs(var1), Math.abs(var2));
    }

    @Override
    protected StructureStart createStructure(int var1, int var2) {
        return new MineshaftStart(this.world, this.random, var1, var2);
    }
}

