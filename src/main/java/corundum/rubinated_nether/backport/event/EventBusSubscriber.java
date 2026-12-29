package corundum.rubinated_nether.backport.event;

import com.mojang.logging.LogUtils;
import corundum.rubinated_nether.RubinatedNether;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.GenericEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.moddiscovery.ModAnnotation;
import net.minecraftforge.forgespi.language.ModFileScanData;
import org.objectweb.asm.Type;
import org.slf4j.Logger;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.function.Consumer;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {
    Dist[] value() default {Dist.CLIENT, Dist.DEDICATED_SERVER};

    String modid() default "";

    Bus bus() default Bus.GAME;

    enum Bus {
        GAME,
        MOD
    }

    final class Scanner {
        private static final Logger LOGGER = LogUtils.getLogger();
        private static final Type ANNOTATION = Type.getType(EventBusSubscriber.class);

        private Scanner() {}

        public static void register(IEventBus modBus) {
            ModFileScanData scanData = ModList.get().getModFileById(RubinatedNether.MODID).getFile().getScanResult();
            for (ModFileScanData.AnnotationData data : scanData.getAnnotations()) {
                if (!ANNOTATION.equals(data.annotationType()) || !isForThisSide(data)) continue;
                String modid = (String) data.annotationData().getOrDefault("modid", "");
                if (!modid.isEmpty() && !modid.equals(RubinatedNether.MODID)) continue;
                String name = data.clazz().getClassName();
                try {
                    registerClass(Class.forName(name, true, Scanner.class.getClassLoader()), modBus);
                } catch (Throwable t) {
                    LOGGER.error("Failed to register event handlers of {}", name, t);
                    throw new RuntimeException("Failed to register event handlers of " + name, t);
                }
            }
        }

        private static boolean isForThisSide(ModFileScanData.AnnotationData data) {
            if (!(data.annotationData().get("value") instanceof List<?> sides)) return true;
            for (Object side : sides) {
                if (Dist.valueOf(((ModAnnotation.EnumHolder) side).getValue()) == FMLEnvironment.dist) return true;
            }
            return false;
        }

        private static void registerClass(Class<?> type, IEventBus modBus) throws Throwable {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(type, MethodHandles.lookup());
            int count = 0;
            for (Method method : type.getMethods()) {
                SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
                if (annotation == null || method.getDeclaringClass() != type) continue;
                if (!Modifier.isStatic(method.getModifiers())) throw new IllegalArgumentException("Event handler must be static: " + method);
                if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    throw new IllegalArgumentException("Event handler must take one event: " + method);
                }
                registerMethod(lookup, method, annotation, modBus);
                count++;
            }
            if (count == 0) throw new IllegalArgumentException(type + " has no public @SubscribeEvent methods");
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static void registerMethod(MethodHandles.Lookup lookup, Method method, SubscribeEvent annotation, IEventBus modBus) throws Throwable {
            Class eventType = method.getParameterTypes()[0];
            IEventBus bus = IModBusEvent.class.isAssignableFrom(eventType) ? modBus : MinecraftForge.EVENT_BUS;
            Consumer handler = consumer(lookup, method, eventType);
            if (GenericEvent.class.isAssignableFrom(eventType)) {
                java.lang.reflect.Type filter = ((ParameterizedType) method.getGenericParameterTypes()[0]).getActualTypeArguments()[0];
                Class filterClass = (Class) (filter instanceof ParameterizedType parameterized ? parameterized.getRawType() : filter);
                bus.addGenericListener(filterClass, annotation.priority(), annotation.receiveCanceled(), eventType, handler);
            } else {
                bus.addListener(annotation.priority(), annotation.receiveCanceled(), eventType, handler);
            }
        }

        private static Consumer<?> consumer(MethodHandles.Lookup lookup, Method method, Class<?> eventType) throws Throwable {
            MethodHandle handle = lookup.unreflect(method);
            return (Consumer<?>) LambdaMetafactory.metafactory(lookup, "accept",
                    MethodType.methodType(Consumer.class),
                    MethodType.methodType(void.class, Object.class),
                    handle,
                    MethodType.methodType(void.class, eventType)).getTarget().invoke();
        }
    }
}
