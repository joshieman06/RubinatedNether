package corundum.rubinated_nether.backport.event.client;

import net.minecraft.client.gui.GuiGraphics;

@FunctionalInterface
public interface GuiLayer {
    void render(GuiGraphics guiGraphics, float partialTick);
}
