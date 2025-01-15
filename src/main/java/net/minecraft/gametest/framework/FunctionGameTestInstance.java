package net.minecraft.gametest.framework;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class FunctionGameTestInstance extends GameTestInstance {
    public static final MapCodec<FunctionGameTestInstance> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                BuiltInRegistries.TEST_FUNCTION.holderByNameCodec().fieldOf("function").forGetter(FunctionGameTestInstance::function),
                TestData.CODEC.forGetter(GameTestInstance::info)
            )
            .apply(instance, FunctionGameTestInstance::new)
    );
    private final Holder<Consumer<GameTestHelper>> function;

    public FunctionGameTestInstance(Holder<Consumer<GameTestHelper>> holder, TestData<Holder<TestEnvironmentDefinition>> testData) {
        super(testData);
        this.function = holder;
    }

    @Override
    public void run(GameTestHelper gameTestHelper) {
        this.function.value().accept(gameTestHelper);
    }

    private Holder<Consumer<GameTestHelper>> function() {
        return this.function;
    }

    @Override
    public MapCodec<FunctionGameTestInstance> codec() {
        return CODEC;
    }

    @Override
    protected MutableComponent typeDescription() {
        return Component.translatable("test_instance.type.function");
    }

    @Override
    public Component describe() {
        return this.describeType()
            .append(this.descriptionRow("test_instance.description.function", this.function.getRegisteredName()))
            .append(this.describeInfo());
    }
}

