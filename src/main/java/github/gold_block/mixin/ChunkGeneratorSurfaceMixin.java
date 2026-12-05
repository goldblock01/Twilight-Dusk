package github.gold_block.mixin;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class ChunkGeneratorSurfaceMixin {

    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("HEAD"))
    private void twilightDusk$flattenCourtyard(WorldGenRegion region, StructureManager structures,
                                               RandomState random, ChunkAccess chunk, CallbackInfo ci) {
        // 地形整平已停用：旧算法把地标周围 ±72 格按 seaLevel+5 削平并按 squish 分圈抬升，
        // 生成层层台阶的“千层饼”并挖空周边，且每个区块 256 列 × 128 层全量扫描导致卡死。
    }
}
