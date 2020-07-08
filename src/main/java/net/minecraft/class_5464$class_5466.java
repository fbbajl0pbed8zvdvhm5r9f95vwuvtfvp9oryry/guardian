package net.minecraft;

import net.minecraft.world.gen.CountConfig;
import net.minecraft.world.gen.decorator.BeehiveTreeDecorator;
import net.minecraft.world.gen.decorator.ConfiguredDecorator;
import net.minecraft.world.gen.decorator.Decorator;
import net.minecraft.world.gen.decorator.DecoratorConfig;
import net.minecraft.world.gen.decorator.NopeDecoratorConfig;
import net.minecraft.world.gen.decorator.RangeDecoratorConfig;

public final class class_5464$class_5466 {
    public static final BeehiveTreeDecorator field_26154 = new BeehiveTreeDecorator(0.002F);
    public static final BeehiveTreeDecorator field_26155 = new BeehiveTreeDecorator(0.02F);
    public static final BeehiveTreeDecorator field_26156 = new BeehiveTreeDecorator(0.05F);
    public static final ConfiguredDecorator<CountConfig> field_26157 = Decorator.FIRE.configure(new CountConfig(10));
    public static final ConfiguredDecorator<NopeDecoratorConfig> field_26158 = Decorator.HEIGHTMAP.configure(DecoratorConfig.DEFAULT);
    public static final ConfiguredDecorator<NopeDecoratorConfig> field_26159 = Decorator.TOP_SOLID_HEIGHTMAP.configure(DecoratorConfig.DEFAULT);
    public static final ConfiguredDecorator<NopeDecoratorConfig> field_26160 = Decorator.HEIGHTMAP_WORLD_SURFACE.configure(DecoratorConfig.DEFAULT);
    public static final ConfiguredDecorator<NopeDecoratorConfig> field_26161 = Decorator.HEIGHTMAP_SPREAD_DOUBLE.configure(DecoratorConfig.DEFAULT);
    public static final ConfiguredDecorator<RangeDecoratorConfig> field_26162 = Decorator.RANGE.configure(new RangeDecoratorConfig(10, 20, 128));
    public static final ConfiguredDecorator<RangeDecoratorConfig> field_26163 = Decorator.RANGE.configure(new RangeDecoratorConfig(4, 8, 128));
    public static final ConfiguredDecorator<?> field_26164 = Decorator.SPREAD_32_ABOVE.configure(NopeDecoratorConfig.INSTANCE);
    public static final ConfiguredDecorator<?> field_26165 = field_26158.method_30371();
    public static final ConfiguredDecorator<?> field_26166 = field_26161.method_30371();
    public static final ConfiguredDecorator<?> field_26167 = field_26159.method_30371();
}

