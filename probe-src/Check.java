package probe;
import net.minecraft.client.render.block.entity.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector3f;
public class Check implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
 public void onPreLaunch(){try{
 net.minecraft.SharedConstants.createGameVersion();net.minecraft.Bootstrap.initialize();
 var f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);
 var allocator=(sun.misc.Unsafe)f.get(null);
 var transform=java.util.Arrays.stream(SignBlockEntityRenderer.class.getDeclaredMethods())
   .filter(m->m.getName().contains("applyItemTransforms")).findFirst().orElseThrow();
 transform.setAccessible(true);
 for(var c:new Class<?>[]{SignBlockEntityRenderer.class,HangingSignBlockEntityRenderer.class}){
  var renderer=allocator.allocateInstance(c);
  var a=new MatrixStack();var b=new MatrixStack();
  transform.invoke(renderer,a,true);transform.invoke(renderer,b,false);
  var front=a.peek().getPositionMatrix();var back=b.peek().getPositionMatrix();
  check(front.m32()>0&&Math.abs(front.m32()+back.m32())<0.0001&&front.m00()*back.m00()<0,"faces "+c);
  check(front.m11()>0&&front.m11()==back.m11(),"scale");
 }
 System.out.println("PASS normal and hanging renderer transforms, opposite faces and matched scale");
 Runtime.getRuntime().halt(0);
 }catch(Throwable t){t.printStackTrace();Runtime.getRuntime().halt(1);}}
}
