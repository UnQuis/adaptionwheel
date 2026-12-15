package ru.adaptionwheel.test;

import com.mojang.serialization.MapCodec;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import ru.adaptionwheel.AdaptionWheel;

/**
 * NeoForge 21.9 removed the annotation-scanning gametest loader. Every test method is registered
 * here instead, from the same annotation the tests already carry.
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class GameTestRegistration {

    private static final String[] CLASSES = {
        "AbilitySlotTests", "AdaptationProgressionTests", "AdaptionTimingTests", "AllAdaptationTests",
        "AltarOfferingTests", "CacheLayoutTests", "CombatFistTests", "CommandTreeSyncTests",
        "DefenseImmunityTests", "DisableTests", "DiscipleTests", "DiveConfigTests", "DiveGateTests",
        "DomainExchangeTests", "ExistenceCinematicTests", "FistGameTests", "FlightAbilityTests",
        "ImpactMaskTests", "MartialArtsAndSynergyTests", "MobWearerTests", "ObjMeshTests",
        "ProgressPersistenceTests", "SheddingTests", "SlashGeometryTests", "SynergyTests",
        "TaskProgressSyncTests", "TempleStructureTests", "TimeWarpAbilityTests", "ToggleAndCacheTests",
        "TradeWheelDataTests", "WheelLoadTests", "WheelSkinTests"
    };

    private GameTestRegistration() {
    }

    // 1.21.9/11 registry sync cannot serialize the Direct holders this registers, so the mod's
    // gametests stay off (same as 1.21.8). Re-enable when the instances are synced as references.
    public static void register(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(AdaptionWheel.MODID, "default"),
                new TestEnvironmentDefinition.AllOf());
        for (String name : CLASSES) {
            Class<?> type;
            try {
                type = Class.forName(GameTestRegistration.class.getPackageName() + "." + name);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Missing gametest class " + name, e);
            }
            for (Method method : type.getDeclaredMethods()) {
                GameTest annotation = method.getAnnotation(GameTest.class);
                if (annotation == null) continue;
                if (!Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 1) {
                    throw new IllegalStateException("Gametest methods must be static and take GameTestHelper: " + method);
                }
                String path = name.toLowerCase(java.util.Locale.ROOT) + "."
                        + method.getName().toLowerCase(java.util.Locale.ROOT);
                TestData<Holder<TestEnvironmentDefinition>> data = new TestData<>(
                        environment,
                        ResourceLocation.fromNamespaceAndPath(annotation.templateNamespace(), annotation.template()),
                        annotation.timeoutTicks(), 0, true, Rotation.NONE);
                event.registerTest(ResourceLocation.fromNamespaceAndPath(AdaptionWheel.MODID, path),
                        new MethodGameTest(method, data));
            }
        }
    }

    private static final class MethodGameTest extends GameTestInstance {
        private final Method method;

        private MethodGameTest(Method method, TestData<Holder<TestEnvironmentDefinition>> data) {
            super(data);
            this.method = method;
        }

        @Override
        public void run(GameTestHelper helper) {
            try {
                this.method.invoke(null, helper);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Gametest failed: " + this.method, e);
            }
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected net.minecraft.network.chat.MutableComponent typeDescription() {
            return Component.literal(this.method.getName());
        }
    }
}
