package com.killcubes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class KillCubesClient implements ClientModInitializer {
    private final Set<UUID> spawnedFor = new HashSet<>();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) {
                spawnedFor.clear();
                return;
            }

            ClientWorld world = client.world;
            Set<UUID> aliveDeadIds = new HashSet<>();

            for (Entity entity : world.getEntities()) {
                if (entity instanceof LivingEntity living && entity != client.player) {
                    if (living.deathTime == 1 || (living.isDead() && !spawnedFor.contains(living.getUuid()))) {
                        spawnCubes(world, living);
                        spawnedFor.add(living.getUuid());
                    }
                    if (living.isDead()) {
                        aliveDeadIds.add(living.getUuid());
                    }
                }
            }

            spawnedFor.retainAll(aliveDeadIds);
        });
    }

    private void spawnCubes(ClientWorld world, LivingEntity target) {
        double x = target.getX();
        double y = target.getY() + target.getHeight() * 0.5;
        double z = target.getZ();

        // Осколки чёрного / тёмного блока + редкие светящиеся акценты
        BlockStateParticleEffect cubeEffect = new BlockStateParticleEffect(
                ParticleTypes.BLOCK,
                Blocks.BLACKSTONE.getDefaultState()
        );
        BlockStateParticleEffect accentEffect = new BlockStateParticleEffect(
                ParticleTypes.BLOCK,
                Blocks.AMETHYST_BLOCK.getDefaultState()
        );

        int count = 35;
        for (int i = 0; i < count; i++) {
            double vx = (world.random.nextDouble() - 0.5) * 0.45;
            double vy = world.random.nextDouble() * 0.35 + 0.1;
            double vz = (world.random.nextDouble() - 0.5) * 0.45;

            BlockStateParticleEffect chosen = (i % 4 == 0) ? accentEffect : cubeEffect;
            world.addParticle(chosen, true, false, x, y, z, vx, vy, vz);
        }
    }
}
