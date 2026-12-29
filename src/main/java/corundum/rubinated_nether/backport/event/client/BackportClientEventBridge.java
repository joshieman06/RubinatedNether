package corundum.rubinated_nether.backport.event.client;

import corundum.rubinated_nether.backport.event.PlayerHeartTypeEvent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import javax.annotation.Nullable;

public final class BackportClientEventBridge {
    private static final ResourceLocation GUI_ICONS = new ResourceLocation("textures/gui/icons.png");

    private BackportClientEventBridge() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(EventPriority.NORMAL, false, RegisterGuiOverlaysEvent.class, event -> modBus.post(new RegisterGuiLayersEvent(event)));
        modBus.addListener(EventPriority.NORMAL, false, FMLClientSetupEvent.class, event -> event.enqueueWork(() -> {
            modBus.post(new RegisterMenuScreensEvent());
            modBus.post(new RegisterRenderBuffersEvent());
            modBus.post(new RegisterClientExtensionsEvent());
        }));
        MinecraftForge.EVENT_BUS.addListener(BackportClientEventBridge::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(BackportClientEventBridge::onOverlayPre);
        MinecraftForge.EVENT_BUS.addListener(BackportClientEventBridge::onOverlayPost);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        MinecraftForge.EVENT_BUS.post(event.phase == TickEvent.Phase.START ? new ClientTickEvent.Pre() : new ClientTickEvent.Post());
    }

    private static void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (MinecraftForge.EVENT_BUS.post(new RenderGuiLayerEvent.Pre(event.getGuiGraphics(), event.getPartialTick(), event.getOverlay().id()))) {
            event.setCanceled(true);
        }
    }

    private static void onOverlayPost(RenderGuiOverlayEvent.Post event) {
        MinecraftForge.EVENT_BUS.post(new RenderGuiLayerEvent.Post(event.getGuiGraphics(), event.getPartialTick(), event.getOverlay().id()));
    }

    @Nullable
    public static HeartType playerHeartType(Player player) {
        PlayerHeartTypeEvent event = new PlayerHeartTypeEvent(player);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getType();
    }

    public static void renderHeart(GuiGraphics guiGraphics, HeartType type, int x, int y, boolean hardcore, boolean blinking, boolean halfHeart) {
        ResourceLocation sprite = type.getSprite(hardcore, halfHeart, blinking);
        guiGraphics.blit(new ResourceLocation(sprite.getNamespace(), "textures/gui/sprites/" + sprite.getPath() + ".png"), x, y, 0.0F, 0.0F, 9, 9, 9, 9);
    }

    public static void renderAbsorptionHeart(GuiGraphics guiGraphics, int x, int y, int yOffset, boolean halfHeart) {
        guiGraphics.blit(GUI_ICONS, x, y, 16 + (8 * 2 + (halfHeart ? 1 : 0)) * 9, yOffset, 9, 9);
    }
}
