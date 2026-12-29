package corundum.rubinated_nether.backport.event.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

public abstract class RenderGuiLayerEvent extends Event {
    private final GuiGraphics guiGraphics;
    private final float partialTick;
    private final ResourceLocation name;

    protected RenderGuiLayerEvent(GuiGraphics guiGraphics, float partialTick, ResourceLocation name) {
        this.guiGraphics = guiGraphics;
        this.partialTick = partialTick;
        this.name = name;
    }

    public GuiGraphics getGuiGraphics() {
        return this.guiGraphics;
    }

    public float getPartialTick() {
        return this.partialTick;
    }

    public ResourceLocation getName() {
        return this.name;
    }

    @Cancelable
    public static class Pre extends RenderGuiLayerEvent {
        public Pre() {
            this(null, 0.0F, null);
        }

        public Pre(GuiGraphics guiGraphics, float partialTick, ResourceLocation name) {
            super(guiGraphics, partialTick, name);
        }
    }

    public static class Post extends RenderGuiLayerEvent {
        public Post() {
            this(null, 0.0F, null);
        }

        public Post(GuiGraphics guiGraphics, float partialTick, ResourceLocation name) {
            super(guiGraphics, partialTick, name);
        }
    }
}
