package corundum.rubinated_nether.backport.event.client;

import corundum.rubinated_nether.RubinatedNether;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

public class RegisterGuiLayersEvent extends Event implements IModBusEvent {
    private final RegisterGuiOverlaysEvent forge;

    public RegisterGuiLayersEvent() {
        this(null);
    }

    public RegisterGuiLayersEvent(RegisterGuiOverlaysEvent forge) {
        this.forge = forge;
    }

    public void registerBelowAll(ResourceLocation id, GuiLayer layer) {
        this.forge.registerBelowAll(path(id), overlay(layer));
    }

    public void registerBelow(ResourceLocation other, ResourceLocation id, GuiLayer layer) {
        this.forge.registerBelow(other, path(id), overlay(layer));
    }

    public void registerAbove(ResourceLocation other, ResourceLocation id, GuiLayer layer) {
        this.forge.registerAbove(other, path(id), overlay(layer));
    }

    public void registerAboveAll(ResourceLocation id, GuiLayer layer) {
        this.forge.registerAboveAll(path(id), overlay(layer));
    }

    private static String path(ResourceLocation id) {
        if (!id.getNamespace().equals(RubinatedNether.MODID)) throw new IllegalArgumentException("Can't register a layer for another mod: " + id);
        return id.getPath();
    }

    private static IGuiOverlay overlay(GuiLayer layer) {
        return (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
            gui.setupOverlayRenderState(true, false);
            layer.render(guiGraphics, partialTick);
        };
    }
}
