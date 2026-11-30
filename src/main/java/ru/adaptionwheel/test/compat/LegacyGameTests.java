package ru.adaptionwheel.test.compat;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.test.AbilitySlotTests;
import ru.adaptionwheel.test.AdaptationProgressionTests;
import ru.adaptionwheel.test.AdaptionTimingTests;
import ru.adaptionwheel.test.AllAdaptationTests;
import ru.adaptionwheel.test.AltarOfferingTests;
import ru.adaptionwheel.test.CacheLayoutTests;
import ru.adaptionwheel.test.CombatFistTests;
import ru.adaptionwheel.test.CommandTreeSyncTests;
import ru.adaptionwheel.test.DefenseImmunityTests;
import ru.adaptionwheel.test.DisableTests;
import ru.adaptionwheel.test.DiscipleTests;
import ru.adaptionwheel.test.DiveConfigTests;
import ru.adaptionwheel.test.DiveGateTests;
import ru.adaptionwheel.test.DomainExchangeTests;
import ru.adaptionwheel.test.ExistenceCinematicTests;
import ru.adaptionwheel.test.FistGameTests;
import ru.adaptionwheel.test.FlightAbilityTests;
import ru.adaptionwheel.test.ImpactMaskTests;
import ru.adaptionwheel.test.MartialArtsAndSynergyTests;
import ru.adaptionwheel.test.MobWearerTests;
import ru.adaptionwheel.test.ObjMeshTests;
import ru.adaptionwheel.test.ProgressPersistenceTests;
import ru.adaptionwheel.test.SheddingTests;
import ru.adaptionwheel.test.SlashGeometryTests;
import ru.adaptionwheel.test.SynergyTests;
import ru.adaptionwheel.test.TaskProgressSyncTests;
import ru.adaptionwheel.test.TempleStructureTests;
import ru.adaptionwheel.test.TimeWarpAbilityTests;
import ru.adaptionwheel.test.ToggleAndCacheTests;
import ru.adaptionwheel.test.TradeWheelDataTests;
import ru.adaptionwheel.test.WheelLoadTests;
import ru.adaptionwheel.test.WheelSkinTests;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

/** Bridges the 1.21.1 annotated gametests to 1.21.8's registry-based tests. */
public final class LegacyGameTests {

    private static final List<Class<?>> TEST_CLASSES = List.of(
            AbilitySlotTests.class,
            AdaptationProgressionTests.class,
            AdaptionTimingTests.class,
            AllAdaptationTests.class,
            AltarOfferingTests.class,
            CacheLayoutTests.class,
            CombatFistTests.class,
            CommandTreeSyncTests.class,
            DefenseImmunityTests.class,
            DisableTests.class,
            DiscipleTests.class,
            DiveConfigTests.class,
            DiveGateTests.class,
            DomainExchangeTests.class,
            ExistenceCinematicTests.class,
            FistGameTests.class,
            FlightAbilityTests.class,
            ImpactMaskTests.class,
            MartialArtsAndSynergyTests.class,
            MobWearerTests.class,
            ObjMeshTests.class,
            ProgressPersistenceTests.class,
            SheddingTests.class,
            SlashGeometryTests.class,
            SynergyTests.class,
            TaskProgressSyncTests.class,
            TempleStructureTests.class,
            TimeWarpAbilityTests.class,
            ToggleAndCacheTests.class,
            TradeWheelDataTests.class,
            WheelLoadTests.class,
            WheelSkinTests.class
    );

    private LegacyGameTests() {
    }

    public static void onRegisterTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(AdaptionWheel.MODID, "default"),
                new TestEnvironmentDefinition.AllOf());

        for (Class<?> testClass : TEST_CLASSES) {
            for (Method method : testClass.getDeclaredMethods()) {
                GameTest annotation = method.getAnnotation(GameTest.class);
                if (annotation == null || method.getParameterCount() != 1) {
                    continue;
                }
                TestData<Holder<TestEnvironmentDefinition>> data = new TestData<>(
                        environment,
                        ResourceLocation.fromNamespaceAndPath(annotation.templateNamespace(), annotation.template()),
                        100, 0, true, Rotation.NONE);
                GameTestInstance instance = new GameTestInstance(data) {
                    @Override
                    public void run(GameTestHelper helper) {
                        try {
                            method.invoke(null, helper);
                        } catch (ReflectiveOperationException e) {
                            throw new IllegalStateException("Legacy gametest failed: " + method, e);
                        }
                    }

                    @Override
                    public MapCodec<? extends GameTestInstance> codec() {
                        return FunctionGameTestInstance.CODEC;
                    }

                    @Override
                    protected MutableComponent typeDescription() {
                        return Component.literal("Legacy annotated test");
                    }
                };
                String name = (testClass.getSimpleName() + "." + method.getName()).toLowerCase(Locale.ROOT);
                event.registerTest(ResourceLocation.fromNamespaceAndPath(AdaptionWheel.MODID, name), instance);
            }
        }
    }
}
