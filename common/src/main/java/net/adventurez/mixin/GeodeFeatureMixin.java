package net.adventurez.mixin;

import net.adventurez.entity.AmethystGolemEntity;
import net.adventurez.init.ConfigInit;
import net.adventurez.init.EntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GeodeFeature.class)
public class GeodeFeatureMixin {

    @Inject(method = "place", at = @At(value = "RETURN"))
    private void generateMixin(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin, CallbackInfoReturnable<Boolean> info) {
        if (!level.isClientSide() && info.getReturnValue()) {
            int amethystSpawnChance = ConfigInit.CONFIG.amethyst_golem_spawn_chance;
            if (amethystSpawnChance != 0 && level.getRandom().nextFloat() < ((float) amethystSpawnChance / 100f)) {
                BlockPos.MutableBlockPos spawnPos = origin.offset(4, 4, 4).mutable();
                for (int i = 0; i < 5; i++, spawnPos.move(Direction.DOWN)) { // never used this before lul
                    if (level.noCollision(EntityInit.AMETHYST_GOLEM.getSpawnAABB(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D)) && !level.getBlockState(spawnPos.below()).isAir()) {

                        AmethystGolemEntity amethystGolemEntity = EntityInit.AMETHYST_GOLEM.create(level.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
                        amethystGolemEntity.getEntityData().set(AmethystGolemEntity.DEEPSLATE_VARIANT, spawnPos.getY() <= 0);
                        amethystGolemEntity.snapTo(spawnPos, random.nextFloat() * 360F, 0.0F);
                        level.addFreshEntity(amethystGolemEntity);
                        break;
                    }
                }
            }
        }
    }
}
