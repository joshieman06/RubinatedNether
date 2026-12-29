package corundum.rubinated_nether.backport.event.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import corundum.rubinated_nether.mixin.accessors.BackportRenderBuffersAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

import java.util.SortedMap;

public class RegisterRenderBuffersEvent extends Event implements IModBusEvent {
    public RegisterRenderBuffersEvent() {}

    public void registerRenderBuffer(RenderType renderType) {
        registerRenderBuffer(renderType, new BufferBuilder(renderType.bufferSize()));
    }

    public void registerRenderBuffer(RenderType renderType, BufferBuilder renderBuffer) {
        SortedMap<RenderType, BufferBuilder> buffers = ((BackportRenderBuffersAccessor) Minecraft.getInstance().renderBuffers()).rn$getFixedBuffers();
        if (buffers.putIfAbsent(renderType, renderBuffer) != null) throw new IllegalStateException("Duplicate attempt to register render buffer: " + renderType);
    }
}
