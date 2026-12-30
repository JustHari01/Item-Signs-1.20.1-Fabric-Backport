package me.roundaround.itemsigns.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.roundaround.itemsigns.server.SignItemStorage;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SignChangingItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import me.roundaround.itemsigns.block.entity.SignBlockEntityExtensions;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Supplier;

@Mixin(AbstractSignBlock.class)
public abstract class AbstractSignBlockMixin extends BlockWithEntity {
  protected AbstractSignBlockMixin(Settings settings) {
    super(settings);
  }

  @WrapMethod(method = "onUse")
  private ActionResult itemsigns$use(BlockState state, World world, BlockPos pos, PlayerEntity player,
      Hand hand, BlockHitResult hit, Operation<ActionResult> original) {
    ItemStack stack = player.getStackInHand(hand);
    if (!(world.getBlockEntity(pos) instanceof SignBlockEntity sign)
        || !player.canModifyBlocks() || sign.isWaxed() || sign.getEditor() != null
        || sign.getTextFacing(player).hasText(player)
        || (stack.getItem() instanceof SignChangingItem change && change.canUseOnSignText(sign.getTextFacing(player),player))) {
      return original.call(state,world,pos,player,hand,hit);
    }
    var slots = (SignBlockEntityExtensions) sign;
    if (slots.itemsigns$hasItemFacingPlayer(player)) {
      if (!world.isClient) slots.itemsigns$dropItemFacingPlayer(world,player);
      return ActionResult.SUCCESS;
    }
    if (stack.isEmpty()) return original.call(state,world,pos,player,hand,hit);
    if (!world.isClient) slots.itemsigns$placeItemFacingPlayer(world,player,stack);
    return ActionResult.SUCCESS;
  }

  @Override
  public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
    if (!state.isOf(newState.getBlock())) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (!world.isClient && blockEntity instanceof SignBlockEntity signBlockEntity) {
        ItemScatterer.spawn(world, pos, ((me.roundaround.itemsigns.block.entity.SignBlockEntityExtensions) signBlockEntity).itemsigns$getItems());
        SignItemStorage.getInstance((ServerWorld) world).remove(pos);
      }

      super.onStateReplaced(state, world, pos, newState, moved);
    }
  }
}
