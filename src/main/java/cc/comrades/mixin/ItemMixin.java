package cc.comrades.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(Item.class)
public abstract class ItemMixin {

    @Unique
    private static final Map<Block, BlockState> CRACKABLES = Map.of(
            Blocks.STONE, Blocks.COBBLESTONE.defaultBlockState(),
            Blocks.COBBLESTONE, Blocks.GRAVEL.defaultBlockState(),
            Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),
            Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
            Blocks.INFESTED_STONE_BRICKS, Blocks.INFESTED_CRACKED_STONE_BRICKS.defaultBlockState(),
            Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS, Blocks.CRACKED_NETHER_BRICKS.defaultBlockState(),
            Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState(),
            Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE.defaultBlockState()
    );

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    public void useOnOn(UseOnContext useOnContext, CallbackInfoReturnable<InteractionResult> cir) {
        Level level = useOnContext.getLevel();
        BlockPos blockPos = useOnContext.getClickedPos();
        Player player = useOnContext.getPlayer();
        BlockState targetBlock = level.getBlockState(blockPos);

        ItemStack itemStack = useOnContext.getItemInHand();
        if (!itemStack.is(ItemTags.PICKAXES)) {
            return;
        }

        if (player != null && !player.getOffhandItem().isEmpty()) {
            return;
        }

        BlockState crackedBlock = CRACKABLES.get(targetBlock.getBlock());

        if (crackedBlock != null) {
            level.playSound(player, blockPos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);

            if (!level.isClientSide()) {
                level.setBlock(blockPos, crackedBlock, 11);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, crackedBlock));
                if (player != null) {
                    useOnContext.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(useOnContext.getHand()));
                }
            }

            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
