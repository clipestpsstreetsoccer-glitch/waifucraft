package com.venice.waifucraft.event;

import com.venice.waifucraft.WaifuVariant;
import com.venice.waifucraft.entity.WaifuEntity;
import com.venice.waifucraft.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;

import java.util.List;

public class WaifuSpawner {

    private static final int INTERVALO = 200;
    private static final int MAXIMO_POR_JOGADOR = 3;
    private static final double RAIO = 48.0D;

    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        if (level.getGameTime() % INTERVALO != 0) {
            return;
        }

        for (ServerPlayer jogador : level.players()) {
            tentar(level, jogador);
        }
    }

    private static void tentar(ServerLevel level, ServerPlayer jogador) {
        List<WaifuEntity> perto = level.getEntitiesOfClass(WaifuEntity.class,
                jogador.getBoundingBox().inflate(RAIO));
        if (perto.size() >= MAXIMO_POR_JOGADOR) {
            return;
        }

        RandomSource random = level.getRandom();

        for (int tentativa = 0; tentativa < 16; tentativa++) {
            double angulo = random.nextDouble() * Math.PI * 2.0D;
            double distancia = 24.0D + random.nextDouble() * (RAIO - 24.0D);
            int x = Mth.floor(jogador.getX() + Math.cos(angulo) * distancia);
            int z = Mth.floor(jogador.getZ() + Math.sin(angulo) * distancia);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);

            if (!level.isLoaded(pos) || !level.hasChunkAt(pos)) {
                continue;
            }
            if (!WaifuEntity.podeFicar(level, pos)) {
                continue;
            }

            WaifuVariant[] variantes = WaifuVariant.values();
            WaifuVariant variante = variantes[random.nextInt(variantes.length)];
            WaifuEntity waifu = ModEntities.get(variante).get().create(level);
            if (waifu == null) {
                continue;
            }

            waifu.moveTo(x + 0.5D, y, z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(waifu)) {
                waifu.discard();
                continue;
            }

            waifu.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
            level.addFreshEntity(waifu);
            return;
        }
    }
}
