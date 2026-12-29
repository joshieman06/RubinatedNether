package corundum.rubinated_nether.backport.event.client;

import net.minecraft.resources.ResourceLocation;

public record HeartType(ResourceLocation full, ResourceLocation fullBlinking, ResourceLocation half, ResourceLocation halfBlinking,
                        ResourceLocation hardcoreFull, ResourceLocation hardcoreFullBlinking, ResourceLocation hardcoreHalf, ResourceLocation hardcoreHalfBlinking) {
    public ResourceLocation getSprite(boolean hardcore, boolean halfHeart, boolean blinking) {
        if (hardcore) {
            if (halfHeart) return blinking ? this.hardcoreHalfBlinking : this.hardcoreHalf;
            return blinking ? this.hardcoreFullBlinking : this.hardcoreFull;
        }
        if (halfHeart) return blinking ? this.halfBlinking : this.half;
        return blinking ? this.fullBlinking : this.full;
    }
}
