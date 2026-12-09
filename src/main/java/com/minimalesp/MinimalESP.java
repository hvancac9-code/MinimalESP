package com.minimalesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;

import net.minecraft.block.*;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShapes;

import org.lwjgl.glfw.GLFW;

public class MinimalESP implements ClientModInitializer {

    private static boolean chests = true;
    private static boolean items = true;

    private static KeyBinding chestKey;
    private static KeyBinding itemKey;

    @Override
    public void onInitializeClient() {

        chestKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.minimalesp.chest",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                KeyBinding.Category.MISC
            )
        );

        itemKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.minimalesp.item",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyBinding.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (chestKey.wasPressed()) {
                chests = !chests;
            }

            while (itemKey.wasPressed()) {
                items = !items;
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(
            MinimalESP::draw
        );
    }

    private static void draw(WorldRenderContext ctx) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || client.player == null) {
            return;
        }

        if (!chests && !items) {
            return;
        }

        MatrixStack matrices = ctx.matrices();
        VertexConsumerProvider providers = ctx.consumers();

        if (providers == null) {
            return;
        }

        Camera camera = client.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getCameraPos();

        VertexConsumer out = providers.getBuffer(RenderLayers.lines());

        matrices.push();
        matrices.translate(
            -cameraPos.x,
            -cameraPos.y,
            -cameraPos.z
        );

        if (chests) {
            BlockPos.iterateOutwards(
                client.player.getBlockPos(),
                24, 24, 24
            ).forEach(pos -> {

                Block block = client.world
                    .getBlockState(pos)
                    .getBlock();

                if (
                    block instanceof ChestBlock ||
                    block instanceof EnderChestBlock ||
                    block instanceof BarrelBlock ||
                    block instanceof ShulkerBoxBlock
                ) {
                    VertexRendering.drawOutline(
                        matrices,
                        out,
                        VoxelShapes.fullCube(),
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        0xFFFFC71F,
                        1.5f
                    );
                }
            });
        }

        if (items) {
            for (ItemEntity entity :
                client.world.getEntitiesByClass(
                    ItemEntity.class,
                    client.player.getBoundingBox().expand(40),
                    Entity -> Entity.isAlive()
                )
            ) {
                VertexRendering.drawOutline(
                    matrices,
                    out,
                    VoxelShapes.cuboid(
                        entity.getBoundingBox().expand(0.08)
                    ),
                    0, 0, 0,
                    0xFF33FF59,
                    1.5f
                );
            }
        }

        matrices.pop();
    }
}
