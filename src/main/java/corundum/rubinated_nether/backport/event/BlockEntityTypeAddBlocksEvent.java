package corundum.rubinated_nether.backport.event;

import corundum.rubinated_nether.mixin.accessors.BackportBlockEntityTypeAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

import java.util.HashSet;
import java.util.Set;

public class BlockEntityTypeAddBlocksEvent extends Event implements IModBusEvent {
    public BlockEntityTypeAddBlocksEvent() {}

    public void modify(BlockEntityType<?> type, Block... blocksToAdd) {
        BackportBlockEntityTypeAccessor accessor = (BackportBlockEntityTypeAccessor) type;
        Set<Block> blocks = new HashSet<>(accessor.rn$getValidBlocks());
        blocks.addAll(Set.of(blocksToAdd));
        accessor.rn$setValidBlocks(blocks);
    }
}
