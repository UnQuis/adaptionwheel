package ru.adaptionwheel.compat1218;

import ru.adaptionwheel.compat1218.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

import java.util.function.Consumer;

/** Compat event: 1.21.8 registers shaders as RenderPipelines, so this event never fires. */
public class RegisterShadersEvent extends Event implements IModBusEvent {
    public ResourceProvider getResourceProvider() {
        return null;
    }

    public void registerShader(ShaderInstance shader, Consumer<ShaderInstance> callback) {
    }
}
