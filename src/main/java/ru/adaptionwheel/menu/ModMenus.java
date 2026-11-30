package ru.adaptionwheel.menu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import ru.adaptionwheel.AdaptionWheel;

public final class ModMenus {

    private ModMenus() {
    }

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AdaptionWheel.MODID);

    public static final RegistryObject<MenuType<ResonanceAltarMenu>> RESONANCE_ALTAR_TRADE =
            MENUS.register("resonance_altar_trade", () -> net.minecraftforge.common.extensions.IForgeMenuType.create(
                    (windowId, inventory, extra) -> new ResonanceAltarMenu(windowId, inventory, extra)));

    public static final RegistryObject<MenuType<CacheMenu>> CACHE =
            MENUS.register("cache", () -> net.minecraftforge.common.extensions.IForgeMenuType.create(
                    (windowId, inventory, extra) -> new CacheMenu(windowId, inventory, inventory.player)));

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
