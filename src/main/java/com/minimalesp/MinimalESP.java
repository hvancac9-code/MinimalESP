package com.minimalesp;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.block.*;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.*;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

public class MinimalESP implements ClientModInitializer {
 private static boolean chests=true, items=true;
 private static KeyBinding chestKey,itemKey;
 public void onInitializeClient() {
  chestKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minimalesp.chest",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_J,KeyBinding.Category.MISC));
  itemKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minimalesp.item",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_K,KeyBinding.Category.MISC));
  ClientTickEvents.END_CLIENT_TICK.register(c->{while(chestKey.wasPressed()) chests=!chests; while(itemKey.wasPressed()) items=!items;});
  WorldRenderEvents.LAST.register(ctx->draw(ctx.matrixStack(),ctx.camera(),ctx.consumers()));
 }
 private static void draw(MatrixStack m, Camera camera, VertexConsumerProvider providers) {
  MinecraftClient c=MinecraftClient.getInstance();
  if(c.world==null||c.player==null||providers==null)return;
  Vec3d v=camera.getPos(); VertexConsumer out=providers.getBuffer(RenderLayer.getLines());
  if(chests) {
   BlockPos.iterateOutwards(c.player.getBlockPos(),24,24,24).forEach(p->{
    Block b=c.world.getBlockState(p).getBlock();
    if(b instanceof ChestBlock||b instanceof EnderChestBlock||b instanceof BarrelBlock||b instanceof ShulkerBoxBlock)
     WorldRenderer.drawBox(m,out,new Box(p).offset(-v.x,-v.y,-v.z),1f,.78f,.12f,1f);
   });
  }
  if(items) for(ItemEntity e:c.world.getEntitiesByClass(ItemEntity.class,c.player.getBoundingBox().expand(40),x->x.isAlive()))
   WorldRenderer.drawBox(m,out,e.getBoundingBox().expand(.08).offset(-v.x,-v.y,-v.z),.2f,1f,.35f,1f);
 }
}
