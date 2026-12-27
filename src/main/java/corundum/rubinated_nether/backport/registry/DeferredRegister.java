package corundum.rubinated_nether.backport.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public class DeferredRegister<T> {
	private final ResourceKey<? extends Registry<T>> registryKey;
	private final String namespace;
	@Nullable
	private final net.minecraftforge.registries.DeferredRegister<T> forge;
	private final Set<DeferredHolder<T, ? extends T>> entries = new LinkedHashSet<>();
	private final Set<DeferredHolder<T, ? extends T>> entriesView = Collections.unmodifiableSet(this.entries);
	private final Map<ResourceLocation, ResourceLocation> aliases = new HashMap<>();
	private boolean registered;

	protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
		this.registryKey = registryKey;
		this.namespace = namespace;
		this.forge = BackportRegistries.isLocal(registryKey) ? null : net.minecraftforge.registries.DeferredRegister.create(registryKey, namespace);
	}

	public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
		return new DeferredRegister<>(registry.key(), namespace);
	}

	public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
		return new DeferredRegister<>(key, namespace);
	}

	public static <T> DeferredRegister<T> create(IForgeRegistry<T> registry, String namespace) {
		return new DeferredRegister<>(registry.getRegistryKey(), namespace);
	}

	public static Items createItems(String modid) {
		return new Items(modid);
	}

	public static Blocks createBlocks(String modid) {
		return new Blocks(modid);
	}

	public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> sup) {
		return this.register(name, key -> sup.get());
	}

	public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> func) {
		ResourceLocation id = new ResourceLocation(this.namespace, name);
		ResourceKey<T> key = ResourceKey.create(this.registryKey, id);
		DeferredHolder<T, I> holder;
		if (this.forge == null) {
			holder = new DeferredHolder<>(key, () -> func.apply(id));
			BackportRegistries.add(this.registryKey, holder);
		} else {
			RegistryObject<I> object = this.forge.register(name, () -> func.apply(id));
			holder = this.createHolder(key, object);
		}
		this.entries.add(holder);
		return holder;
	}

	protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<T> key, RegistryObject<I> object) {
		return new DeferredHolder<>(key, object);
	}

	public void addAlias(ResourceLocation from, ResourceLocation to) {
		if (from.equals(to)) return;
		this.aliases.put(from, to);
	}

	public void register(IEventBus bus) {
		if (this.registered) throw new IllegalStateException("Cannot register DeferredRegister to more than one event bus.");
		this.registered = true;
		if (this.forge == null) return;
		this.forge.register(bus);
		bus.addListener(this::registerAliases);
		MinecraftForge.EVENT_BUS.addListener(this::remapMissing);
	}

	private void registerAliases(RegisterEvent event) {
		if (this.aliases.isEmpty() || !event.getRegistryKey().equals(this.registryKey)) return;
		if (event.getForgeRegistry() instanceof ForgeRegistry<?> registry) this.aliases.forEach(registry::addAlias);
	}

	private void remapMissing(MissingMappingsEvent event) {
		if (this.aliases.isEmpty() || !event.getKey().equals(this.registryKey)) return;
		IForgeRegistry<T> registry = net.minecraftforge.registries.RegistryManager.ACTIVE.getRegistry(this.registryKey.location());
		for (MissingMappingsEvent.Mapping<T> mapping : event.<T>getAllMappings(this.registryKey)) {
			ResourceLocation target = this.aliases.get(mapping.getKey());
			while (target != null && this.aliases.containsKey(target)) target = this.aliases.get(target);
			if (target != null && registry.containsKey(target)) mapping.remap(registry.getValue(target));
		}
	}

	public Collection<DeferredHolder<T, ? extends T>> getEntries() {
		return this.entriesView;
	}

	public ResourceKey<? extends Registry<T>> getRegistryKey() {
		return this.registryKey;
	}

	public ResourceLocation getRegistryName() {
		return this.registryKey.location();
	}

	public String getNamespace() {
		return this.namespace;
	}

	public static class Blocks extends DeferredRegister<Block> {
		protected Blocks(String namespace) {
			super(Registries.BLOCK, namespace);
		}

		@Override
		public <B extends Block> DeferredBlock<B> register(String name, Function<ResourceLocation, ? extends B> func) {
			return (DeferredBlock<B>) super.<B>register(name, func);
		}

		@Override
		public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> sup) {
			return this.register(name, key -> sup.get());
		}

		public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, BlockBehaviour.Properties props) {
			return this.register(name, () -> func.apply(props));
		}

		public DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties props) {
			return this.registerBlock(name, Block::new, props);
		}

		@Override
		protected <I extends Block> DeferredBlock<I> createHolder(ResourceKey<Block> key, RegistryObject<I> object) {
			return new DeferredBlock<>(key, object);
		}
	}

	public static class Items extends DeferredRegister<Item> {
		protected Items(String namespace) {
			super(Registries.ITEM, namespace);
		}

		@Override
		public <I extends Item> DeferredItem<I> register(String name, Function<ResourceLocation, ? extends I> func) {
			return (DeferredItem<I>) super.<I>register(name, func);
		}

		@Override
		public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
			return this.register(name, key -> sup.get());
		}

		public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Item.Properties properties) {
			return this.register(name, key -> new BlockItem(block.get(), properties));
		}

		public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
			return this.registerSimpleBlockItem(name, block, new Item.Properties());
		}

		public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<? extends Block> block, Item.Properties properties) {
			return this.registerSimpleBlockItem(block.unwrapKey().orElseThrow().location().getPath(), block, properties);
		}

		public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<? extends Block> block) {
			return this.registerSimpleBlockItem(block, new Item.Properties());
		}

		public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, Item.Properties props) {
			return this.register(name, () -> func.apply(props));
		}

		public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func) {
			return this.registerItem(name, func, new Item.Properties());
		}

		public DeferredItem<Item> registerSimpleItem(String name, Item.Properties props) {
			return this.registerItem(name, Item::new, props);
		}

		public DeferredItem<Item> registerSimpleItem(String name) {
			return this.registerItem(name, Item::new, new Item.Properties());
		}

		@Override
		protected <I extends Item> DeferredItem<I> createHolder(ResourceKey<Item> key, RegistryObject<I> object) {
			return new DeferredItem<>(key, object);
		}
	}
}
