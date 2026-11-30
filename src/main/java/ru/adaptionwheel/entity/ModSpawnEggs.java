package ru.adaptionwheel.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.adaptionwheel.AdaptionWheel;

public final class ModSpawnEggs {

    public static final DeferredRegister.Items EGGS =
            DeferredRegister.createItems(AdaptionWheel.MODID);

    public static final DeferredHolder<Item, Item> DISCIPLE_EGG =
            EGGS.registerItem("disciple_spawn_egg", p ->
                    new Item(p.spawnEgg(ModEntities.DISCIPLE.get())), new Item.Properties());

    private ModSpawnEggs() {
    }
}
