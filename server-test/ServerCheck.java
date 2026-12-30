package probe;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.network.*;
import net.minecraft.network.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.item.*;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.text.Text;
import net.minecraft.entity.ItemEntity;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import me.roundaround.itemsigns.block.entity.SignBlockEntityExtensions;
import me.roundaround.itemsigns.server.SignItemStorage;
public class ServerCheck implements DedicatedServerModInitializer {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 public void onInitializeServer(){
  ServerLifecycleEvents.SERVER_STARTED.register(server->{
   var w=server.getOverworld();
   var p=new ServerPlayerEntity(server,w,new GameProfile(UUID.randomUUID(),"SignProbe"));
   new ServerPlayNetworkHandler(server,new ClientConnection(NetworkSide.SERVERBOUND),p);
   var pos=new BlockPos(4,95,4);
   var hit=new BlockHitResult(Vec3d.ofCenter(pos),Direction.SOUTH,pos,false);
   boolean reload=Boolean.getBoolean("itemsigns.testReload");
   if(!reload){
    check(w.isAir(pos),"empty test area");
    w.setBlockState(pos.down(),Blocks.STONE.getDefaultState());
    w.setBlockState(pos,Blocks.OAK_SIGN.getDefaultState());
   }
   var sign=(SignBlockEntity)w.getBlockEntity(pos);
   var slots=(SignBlockEntityExtensions)sign;
   var state=w.getBlockState(pos);
   p.setPosition(4.5,95,6.5);
   check(sign.isPlayerFacingFront(p),"orientation");
   if(!reload){
    var held=new ItemStack(Items.DIAMOND,5).setCustomName(Text.literal("Blue"));
    p.setStackInHand(Hand.MAIN_HAND,held);
    state.onUse(w,p,Hand.MAIN_HAND,hit);
    check(held.getCount()==4&&slots.itemsigns$getFrontStack().getCount()==1,"front split");
    var mirror=new SignBlockEntity(pos,state);
    mirror.readNbt(sign.toInitialChunkDataNbt());
    check(((SignBlockEntityExtensions)mirror).itemsigns$getFrontStack().isOf(Items.DIAMOND),"client NBT");
    sign.setWaxed(true);
    state.onUse(w,p,Hand.MAIN_HAND,hit);
    check(slots.itemsigns$getFrontStack().isOf(Items.DIAMOND)&&held.getCount()==4,"wax");
    sign.setWaxed(false);
    p.setPosition(4.5,95,2.5);
    check(!sign.isPlayerFacingFront(p),"back");
    p.setStackInHand(Hand.MAIN_HAND,new ItemStack(Items.EMERALD,3));
    state.onUse(w,p,Hand.MAIN_HAND,hit);
    check(slots.itemsigns$getBackStack().isOf(Items.EMERALD)&&p.getMainHandStack().getCount()==2,"back split");
    var h=pos.east(3);
    w.setBlockState(h.up(),Blocks.STONE.getDefaultState());
    w.setBlockState(h,Blocks.OAK_HANGING_SIGN.getDefaultState());
    var hanging=(SignBlockEntity)w.getBlockEntity(h);
    var face=(SignBlockEntityExtensions)hanging;
    var hhit=new BlockHitResult(Vec3d.ofCenter(h),Direction.SOUTH,h,false);
    p.setPosition(7.5,95,6.5);
    var stack=new ItemStack(Items.GOLD_INGOT,3);
    p.setStackInHand(Hand.MAIN_HAND,stack);
    hanging.setText(new SignText().withMessage(0,Text.literal("Keep")),hanging.isPlayerFacingFront(p));
    w.getBlockState(h).onUse(w,p,Hand.MAIN_HAND,hhit);
    check(stack.getCount()==3&&face.itemsigns$getItems().stream().allMatch(ItemStack::isEmpty),"text protected");
    hanging.setEditor(null);
    hanging.setText(new SignText(),hanging.isPlayerFacingFront(p));
    w.getBlockState(h).onUse(w,p,Hand.MAIN_HAND,hhit);
    check(stack.getCount()==2&&face.itemsigns$hasItemFacingPlayer(p),"hanging sign");
    System.out.println("PASS text protected and hanging sign placement");
    System.out.println("PASS two sides, stack splitting, wax protection and initial chunk NBT");
   }else{
    check(slots.itemsigns$getFrontStack().getName().getString().equals("Blue")&&slots.itemsigns$getBackStack().isOf(Items.EMERALD),"restored");
    state.onUse(w,p,Hand.MAIN_HAND,hit);
    check(slots.itemsigns$getFrontStack().isEmpty()&&!slots.itemsigns$getBackStack().isEmpty(),"remove");
    var h=pos.east(3);
    var hanging=(SignBlockEntityExtensions)w.getBlockEntity(h);
    check(hanging.itemsigns$getItems().stream().filter(s->s.isOf(Items.GOLD_INGOT)).count()==1,"hanging reload");
    w.removeBlock(h,false);
    w.removeBlock(pos,false);
    check(SignItemStorage.getInstance(w).get(pos)==null,"remove from storage");
    var drops=w.getEntitiesByClass(ItemEntity.class,new Box(pos).expand(2),e->true);
    for(Item item:new Item[]{Items.DIAMOND,Items.EMERALD})
      check(drops.stream().map(ItemEntity::getStack).filter(s->s.isOf(item)).mapToInt(ItemStack::getCount).sum()==1,"drop "+item);
    System.out.println("PASS disk reload, custom name, face removal, break drops exactly once, storage cleared");
   }
  });
 }
}
