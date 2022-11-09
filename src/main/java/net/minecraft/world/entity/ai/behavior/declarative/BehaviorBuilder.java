package net.minecraft.world.entity.ai.behavior.declarative;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.Const;
import com.mojang.datafixers.kinds.IdF;
import com.mojang.datafixers.kinds.K1;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Unit;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class BehaviorBuilder<E extends LivingEntity, M> implements App<Mu<E>, M> {
    private final TriggerWithResult<E, M> trigger;

    public static <E extends LivingEntity, M> BehaviorBuilder<E, M> unbox(App<Mu<E>, M> app) {
        return (BehaviorBuilder)app;
    }

    public static <E extends LivingEntity> Instance<E> instance() {
        return new Instance();
    }

    public static <E extends LivingEntity> OneShot<E> create(Function<Instance<E>, ? extends App<Mu<E>, Trigger<E>>> function) {
        final TriggerWithResult<E, Trigger<E>> triggerWithResult = get((App)function.apply(instance()));
        return new OneShot<E>() {
            public boolean trigger(ServerLevel serverLevel, E livingEntity, long l) {
                Trigger<E> trigger = (Trigger)triggerWithResult.tryTrigger(serverLevel, livingEntity, l);
                return trigger == null ? false : trigger.trigger(serverLevel, livingEntity, l);
            }

            public String debugString() {
                return "OneShot[" + triggerWithResult.debugString() + "]";
            }

            public String toString() {
                return this.debugString();
            }
        };
    }

    public static <E extends LivingEntity> OneShot<E> sequence(Trigger<? super E> trigger, Trigger<? super E> trigger2) {
        return create((instance) -> {
            return instance.group(instance.ifTriggered(trigger)).apply(instance, (Function)((unit) -> {
                Objects.requireNonNull(trigger2);
                return trigger2::trigger;
            }));
        });
    }

    public static <E extends LivingEntity> OneShot<E> triggerIf(Predicate<E> predicate, OneShot<? super E> oneShot) {
        return sequence(triggerIf(predicate), oneShot);
    }

    public static <E extends LivingEntity> OneShot<E> triggerIf(Predicate<E> predicate) {
        return create((instance) -> {
            return instance.point((serverLevel, livingEntity, l) -> {
                return predicate.test(livingEntity);
            });
        });
    }

    public static <E extends LivingEntity> OneShot<E> triggerIf(BiPredicate<ServerLevel, E> biPredicate) {
        return create((instance) -> {
            return instance.point((serverLevel, livingEntity, l) -> {
                return biPredicate.test(serverLevel, livingEntity);
            });
        });
    }

    static <E extends LivingEntity, M> TriggerWithResult<E, M> get(App<Mu<E>, M> app) {
        return unbox(app).trigger;
    }

    BehaviorBuilder(TriggerWithResult<E, M> triggerWithResult) {
        this.trigger = triggerWithResult;
    }

    static <E extends LivingEntity, M> BehaviorBuilder<E, M> create(TriggerWithResult<E, M> triggerWithResult) {
        return new BehaviorBuilder(triggerWithResult);
    }

    public static final class Instance<E extends LivingEntity> implements Applicative<Mu<E>, Mu<E>> {
        public <Value> Optional<Value> tryGet(MemoryAccessor<OptionalBox.Mu, Value> memoryAccessor) {
            return OptionalBox.unbox(memoryAccessor.value());
        }

        public <Value> Value get(MemoryAccessor<IdF.Mu, Value> memoryAccessor) {
            return IdF.get(memoryAccessor.value());
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<OptionalBox.Mu, Value>> registered(MemoryModuleType<Value> memoryModuleType) {
            return new PureMemory(new MemoryCondition.Registered(memoryModuleType));
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<IdF.Mu, Value>> present(MemoryModuleType<Value> memoryModuleType) {
            return new PureMemory(new MemoryCondition.Present(memoryModuleType));
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<Const.Mu<Unit>, Value>> absent(MemoryModuleType<Value> memoryModuleType) {
            return new PureMemory(new MemoryCondition.Absent(memoryModuleType));
        }

        public BehaviorBuilder<E, Unit> ifTriggered(Trigger<? super E> trigger) {
            return new TriggerWrapper(trigger);
        }

        public <A> BehaviorBuilder<E, A> point(A object) {
            return new Constant(object);
        }

        public <A> BehaviorBuilder<E, A> point(Supplier<String> supplier, A object) {
            return new Constant(object, supplier);
        }

        public <A, R> Function<App<Mu<E>, A>, App<Mu<E>, R>> lift1(App<Mu<E>, Function<A, R>> app) {
            return (app2) -> {
                final TriggerWithResult<E, A> triggerWithResult = BehaviorBuilder.get(app2);
                final TriggerWithResult<E, Function<A, R>> triggerWithResult2 = BehaviorBuilder.get(app);
                return BehaviorBuilder.create(new TriggerWithResult<E, R>() {
                    public R tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                        A object = triggerWithResult.tryTrigger(serverLevel, livingEntity, l);
                        if (object == null) {
                            return null;
                        } else {
                            Function<A, R> function = (Function)triggerWithResult2.tryTrigger(serverLevel, livingEntity, l);
                            return function == null ? null : function.apply(object);
                        }
                    }

                    public String debugString() {
                        String var10000 = triggerWithResult2.debugString();
                        return var10000 + " * " + triggerWithResult.debugString();
                    }

                    public String toString() {
                        return this.debugString();
                    }
                });
            };
        }

        public <T, R> BehaviorBuilder<E, R> map(final Function<? super T, ? extends R> function, App<Mu<E>, T> app) {
            final TriggerWithResult<E, T> triggerWithResult = BehaviorBuilder.get(app);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>() {
                public R tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                    T object = triggerWithResult.tryTrigger(serverLevel, livingEntity, l);
                    return object == null ? null : function.apply(object);
                }

                public String debugString() {
                    String var10000 = triggerWithResult.debugString();
                    return var10000 + ".map[" + function + "]";
                }

                public String toString() {
                    return this.debugString();
                }
            });
        }

        public <A, B, R> BehaviorBuilder<E, R> ap2(App<Mu<E>, BiFunction<A, B, R>> app, App<Mu<E>, A> app2, App<Mu<E>, B> app3) {
            final TriggerWithResult<E, A> triggerWithResult = BehaviorBuilder.get(app2);
            final TriggerWithResult<E, B> triggerWithResult2 = BehaviorBuilder.get(app3);
            final TriggerWithResult<E, BiFunction<A, B, R>> triggerWithResult3 = BehaviorBuilder.get(app);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>() {
                public R tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                    A object = triggerWithResult.tryTrigger(serverLevel, livingEntity, l);
                    if (object == null) {
                        return null;
                    } else {
                        B object2 = triggerWithResult2.tryTrigger(serverLevel, livingEntity, l);
                        if (object2 == null) {
                            return null;
                        } else {
                            BiFunction<A, B, R> biFunction = (BiFunction)triggerWithResult3.tryTrigger(serverLevel, livingEntity, l);
                            return biFunction == null ? null : biFunction.apply(object, object2);
                        }
                    }
                }

                public String debugString() {
                    String var10000 = triggerWithResult3.debugString();
                    return var10000 + " * " + triggerWithResult.debugString() + " * " + triggerWithResult2.debugString();
                }

                public String toString() {
                    return this.debugString();
                }
            });
        }

        public <T1, T2, T3, R> BehaviorBuilder<E, R> ap3(App<Mu<E>, Function3<T1, T2, T3, R>> app, App<Mu<E>, T1> app2, App<Mu<E>, T2> app3, App<Mu<E>, T3> app4) {
            final TriggerWithResult<E, T1> triggerWithResult = BehaviorBuilder.get(app2);
            final TriggerWithResult<E, T2> triggerWithResult2 = BehaviorBuilder.get(app3);
            final TriggerWithResult<E, T3> triggerWithResult3 = BehaviorBuilder.get(app4);
            final TriggerWithResult<E, Function3<T1, T2, T3, R>> triggerWithResult4 = BehaviorBuilder.get(app);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>() {
                public R tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                    T1 object = triggerWithResult.tryTrigger(serverLevel, livingEntity, l);
                    if (object == null) {
                        return null;
                    } else {
                        T2 object2 = triggerWithResult2.tryTrigger(serverLevel, livingEntity, l);
                        if (object2 == null) {
                            return null;
                        } else {
                            T3 object3 = triggerWithResult3.tryTrigger(serverLevel, livingEntity, l);
                            if (object3 == null) {
                                return null;
                            } else {
                                Function3<T1, T2, T3, R> function3 = (Function3)triggerWithResult4.tryTrigger(serverLevel, livingEntity, l);
                                return function3 == null ? null : function3.apply(object, object2, object3);
                            }
                        }
                    }
                }

                public String debugString() {
                    String var10000 = triggerWithResult4.debugString();
                    return var10000 + " * " + triggerWithResult.debugString() + " * " + triggerWithResult2.debugString() + " * " + triggerWithResult3.debugString();
                }

                public String toString() {
                    return this.debugString();
                }
            });
        }

        public <T1, T2, T3, T4, R> BehaviorBuilder<E, R> ap4(App<Mu<E>, Function4<T1, T2, T3, T4, R>> app, App<Mu<E>, T1> app2, App<Mu<E>, T2> app3, App<Mu<E>, T3> app4, App<Mu<E>, T4> app5) {
            final TriggerWithResult<E, T1> triggerWithResult = BehaviorBuilder.get(app2);
            final TriggerWithResult<E, T2> triggerWithResult2 = BehaviorBuilder.get(app3);
            final TriggerWithResult<E, T3> triggerWithResult3 = BehaviorBuilder.get(app4);
            final TriggerWithResult<E, T4> triggerWithResult4 = BehaviorBuilder.get(app5);
            final TriggerWithResult<E, Function4<T1, T2, T3, T4, R>> triggerWithResult5 = BehaviorBuilder.get(app);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>() {
                public R tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                    T1 object = triggerWithResult.tryTrigger(serverLevel, livingEntity, l);
                    if (object == null) {
                        return null;
                    } else {
                        T2 object2 = triggerWithResult2.tryTrigger(serverLevel, livingEntity, l);
                        if (object2 == null) {
                            return null;
                        } else {
                            T3 object3 = triggerWithResult3.tryTrigger(serverLevel, livingEntity, l);
                            if (object3 == null) {
                                return null;
                            } else {
                                T4 object4 = triggerWithResult4.tryTrigger(serverLevel, livingEntity, l);
                                if (object4 == null) {
                                    return null;
                                } else {
                                    Function4<T1, T2, T3, T4, R> function4 = (Function4)triggerWithResult5.tryTrigger(serverLevel, livingEntity, l);
                                    return function4 == null ? null : function4.apply(object, object2, object3, object4);
                                }
                            }
                        }
                    }
                }

                public String debugString() {
                    String var10000 = triggerWithResult5.debugString();
                    return var10000 + " * " + triggerWithResult.debugString() + " * " + triggerWithResult2.debugString() + " * " + triggerWithResult3.debugString() + " * " + triggerWithResult4.debugString();
                }

                public String toString() {
                    return this.debugString();
                }
            });
        }

        private static final class Mu<E extends LivingEntity> implements Applicative.Mu {
        }
    }

    private interface TriggerWithResult<E extends LivingEntity, R> {
        @Nullable
        R tryTrigger(ServerLevel var1, E var2, long var3);

        String debugString();
    }

    private static final class TriggerWrapper<E extends LivingEntity> extends BehaviorBuilder<E, Unit> {
        TriggerWrapper(final Trigger<? super E> trigger) {
            super(new TriggerWithResult<E, Unit>() {
                @Nullable
                public Unit tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                    return trigger.trigger(serverLevel, livingEntity, l) ? Unit.INSTANCE : null;
                }

                public String debugString() {
                    return "T[" + trigger + "]";
                }
            });
        }
    }

    private static final class Constant<E extends LivingEntity, A> extends BehaviorBuilder<E, A> {
        Constant(A object) {
            this(object, () -> {
                return "C[" + object + "]";
            });
        }

        Constant(final A object, final Supplier<String> supplier) {
            super(new TriggerWithResult<E, A>() {
                public A tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                    return object;
                }

                public String debugString() {
                    return (String)supplier.get();
                }

                public String toString() {
                    return this.debugString();
                }
            });
        }
    }

    private static final class PureMemory<E extends LivingEntity, F extends K1, Value> extends BehaviorBuilder<E, MemoryAccessor<F, Value>> {
        PureMemory(final MemoryCondition<F, Value> memoryCondition) {
            super(new TriggerWithResult<E, MemoryAccessor<F, Value>>() {
                public MemoryAccessor<F, Value> tryTrigger(ServerLevel serverLevel, E livingEntity, long l) {
                    Brain<?> brain = livingEntity.getBrain();
                    Optional<Value> optional = brain.getMemoryInternal(memoryCondition.memory());
                    return optional == null ? null : memoryCondition.createAccessor(brain, optional);
                }

                public String debugString() {
                    return "M[" + memoryCondition + "]";
                }

                public String toString() {
                    return this.debugString();
                }
            });
        }
    }

    public static final class Mu<E extends LivingEntity> implements K1 {
    }
}

