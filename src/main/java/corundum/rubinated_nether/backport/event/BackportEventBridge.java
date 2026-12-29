package corundum.rubinated_nether.backport.event;

import corundum.rubinated_nether.RubinatedNether;
import corundum.rubinated_nether.backport.event.client.BackportClientEventBridge;
import corundum.rubinated_nether.backport.network.PayloadChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BackportEventBridge {
    private BackportEventBridge() {}

    public static void register(IEventBus modBus) {
        EventBusSubscriber.Scanner.register(modBus);
        modBus.addListener(EventPriority.NORMAL, false, FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
            PayloadChannel.setup(modBus);
            modBus.post(new BlockEntityTypeAddBlocksEvent());
            modBus.post(new RegisterBrewingRecipesEvent());
            modBus.post(new RegisterTicketControllersEvent());
        }));
        MinecraftForge.EVENT_BUS.addListener(BackportEventBridge::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(BackportEventBridge::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(BackportEventBridge::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(BackportEventBridge::onItemPickup);
        MinecraftForge.EVENT_BUS.addListener(BackportEventBridge::onItemPickedUp);
        if (FMLEnvironment.dist.isClient()) BackportClientEventBridge.register(modBus);
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        MinecraftForge.EVENT_BUS.post(event.phase == TickEvent.Phase.START
                ? new ServerTickEvent.Pre(event::haveTime, event.getServer())
                : new ServerTickEvent.Post(event::haveTime, event.getServer()));
    }

    private static void onLevelTick(TickEvent.LevelTickEvent event) {
        MinecraftForge.EVENT_BUS.post(event.phase == TickEvent.Phase.START
                ? new LevelTickEvent.Pre(event::haveTime, event.level)
                : new LevelTickEvent.Post(event::haveTime, event.level));
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        MinecraftForge.EVENT_BUS.post(event.phase == TickEvent.Phase.START
                ? new PlayerTickEvent.Pre(event.player)
                : new PlayerTickEvent.Post(event.player));
    }

    private static void onItemPickup(EntityItemPickupEvent event) {
        ItemEntityPickupEvent.Pre pre = new ItemEntityPickupEvent.Pre(event.getEntity(), event.getItem());
        MinecraftForge.EVENT_BUS.post(pre);
        if (pre.canPickup().isFalse()) event.setCanceled(true);
    }

    private static void onItemPickedUp(PlayerEvent.ItemPickupEvent event) {
        ItemEntity item = event.getOriginalEntity();
        ItemStack original = event.getStack().copy();
        original.setCount(original.getCount() + item.getItem().getCount());
        MinecraftForge.EVENT_BUS.post(new ItemEntityPickupEvent.Post(event.getEntity(), item, original));
    }

    public static boolean entityTickPre(Entity entity) {
        return !MinecraftForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity));
    }

    public static void entityTickPost(Entity entity) {
        MinecraftForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
    }

    public static LivingIncomingDamageEvent livingIncomingDamage(LivingEntity entity, DamageSource source, float amount) {
        LivingIncomingDamageEvent event = new LivingIncomingDamageEvent(entity, source, amount);
        MinecraftForge.EVENT_BUS.post(event);
        return event;
    }

    public static LivingDamageEvent.Pre livingDamagePre(LivingEntity entity, DamageSource source, float damage) {
        LivingDamageEvent.Pre event = new LivingDamageEvent.Pre(entity, source, ((OriginalDamageHolder) entity).rubinated_nether$getOriginalDamage(), damage);
        MinecraftForge.EVENT_BUS.post(event);
        return event;
    }

    public static void livingDamagePost(LivingDamageEvent.Pre pre, float damage) {
        MinecraftForge.EVENT_BUS.post(new LivingDamageEvent.Post(pre.getEntity(), pre.getSource(), pre.getOriginalDamage(), damage));
    }

    public static boolean blockDrops(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, List<ItemEntity> drops, @Nullable Entity breaker, ItemStack tool) {
        BlockDropsEvent event = new BlockDropsEvent(level, pos, state, blockEntity, drops, breaker, tool);
        if (MinecraftForge.EVENT_BUS.post(event)) return false;
        for (ItemEntity entity : event.getDrops()) {
            level.addFreshEntity(entity);
        }
        return true;
    }

    public static boolean removeAllCurable(LivingEntity entity) {
        List<MobEffect> curable = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect());
            boolean incurable = id != null && id.getNamespace().equals(RubinatedNether.MODID) && instance.getCurativeItems().isEmpty();
            if (!incurable) curable.add(instance.getEffect());
        }
        if (curable.size() == entity.getActiveEffects().size()) return false;
        curable.forEach(entity::removeEffect);
        return true;
    }

    public static int enchantmentLevel(ItemStack stack, Enchantment enchantment, int level) {
        Map<Enchantment, Integer> levels = new HashMap<>(4);
        if (level > 0) levels.put(enchantment, level);
        GetEnchantmentLevelEvent event = new GetEnchantmentLevelEvent(stack, levels, enchantment);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getEnchantments().getLevel(enchantment);
    }

    public static Map<Enchantment, Integer> allEnchantments(ItemStack stack, Map<Enchantment, Integer> enchantments) {
        GetEnchantmentLevelEvent event = new GetEnchantmentLevelEvent(stack, new LinkedHashMap<>(enchantments), null);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getEnchantments().map();
    }
}
