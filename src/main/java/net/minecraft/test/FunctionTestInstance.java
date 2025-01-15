package net.minecraft.test;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class FunctionTestInstance extends TestInstance {
    public static final MapCodec<FunctionTestInstance> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Registries.TEST_FUNCTION.getEntryCodec().fieldOf("function").forGetter(FunctionTestInstance::getFunction),
                TestData.CODEC.forGetter(TestInstance::getData)
            )
            .apply(instance, FunctionTestInstance::new)
    );
    private final RegistryEntry<Consumer<TestContext>> function;

    public FunctionTestInstance(RegistryEntry<Consumer<TestContext>> function, TestData<RegistryEntry<TestEnvironmentDefinition>> data) {
        super(data);
        this.function = function;
    }

    @Override
    public void start(TestContext context) {
        this.function.value().accept(context);
    }

    private RegistryEntry<Consumer<TestContext>> getFunction() {
        return this.function;
    }

    @Override
    public MapCodec<FunctionTestInstance> getCodec() {
        return CODEC;
    }

    @Override
    protected MutableText getTypeDescription() {
        return Text.translatable("test_instance.type.function");
    }

    @Override
    public Text getDescription() {
        return this.getFormattedTypeDescription()
            .append(this.getFormattedDescription("test_instance.description.function", this.function.getIdAsString()))
            .append(this.getStructureAndBatchDescription());
    }
}

