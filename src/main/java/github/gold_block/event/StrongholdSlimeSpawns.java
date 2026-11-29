package github.gold_block.event;

import github.gold_block.TwilightDusk;
import com.mojang.logging.LogUtils;
import java.util.TreeMap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.nbt.CompoundTag;
import twilightforest.world.components.structures.start.TFStructureStart;
import github.gold_block.entity.StrongholdSlime;
import github.gold_block.registry.ModEntities;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID)
public final class StrongholdSlimeSpawns {
    private static final ResourceLocation STRONGHOLD = new ResourceLocation("twilightforest", "knight_stronghold");

    private static final boolean DIAGNOSTICS =
            Boolean.parseBoolean(System.getProperty("twilight_dusk.spawnDiagnostics", "true"));
    private static final TreeMap<String, Integer> COUNTS = new TreeMap<>();
    private static int elapsedTicks;
    private static final String NATURAL_MARKER = "twilight_dusk:diagnostic_natural";

    private static void count(String reason) {
        if (DIAGNOSTICS) {
            COUNTS.merge(reason, 1, Integer::sum);
        }
    }

    @SubscribeEvent
    public static void report(TickEvent.ServerTickEvent event) {
        if (DIAGNOSTICS && event.phase == TickEvent.Phase.END && ++elapsedTicks >= 200) {
            elapsedTicks = 0;
            if (!COUNTS.isEmpty()) {
                LogUtils.getLogger().info("[StrongholdSlimeSpawn] Last 200 server ticks: {}", COUNTS);
                COUNTS.clear();
            }
        }
    }

    @SubscribeEvent
    public static void trackAttempt(MobSpawnEvent.FinalizeSpawn event) {
        if (DIAGNOSTICS && event.getEntity() instanceof StrongholdSlime slime && isNatural(event.getSpawnType())) {
            count("finalize_natural");
            slime.getPersistentData().putBoolean(NATURAL_MARKER, true);
        }
    }

    @SubscribeEvent(priority = EventPriority.MONITOR)
    public static void trackJoin(EntityJoinLevelEvent event) {
        if (DIAGNOSTICS && !event.getLevel().isClientSide() && event.getEntity() instanceof StrongholdSlime slime) {
            CompoundTag data = slime.getPersistentData();
            if (data.getBoolean(NATURAL_MARKER)) {
                data.remove(NATURAL_MARKER);
                count("joined_natural");
            }
        }
    }

    private static final class SpawnEntry {
        // 复用同一候选条目，使抽选和位置复查匹配同一个对象。
        private static final MobSpawnSettings.SpawnerData SLIME =
                new MobSpawnSettings.SpawnerData(ModEntities.STRONGHOLD_SLIME.get(), 5, 1, 2);
    }

    private StrongholdSlimeSpawns() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void addPotentialSpawn(LevelEvent.PotentialSpawns event) {
        if (event.getMobCategory() != MobCategory.MONSTER || !(event.getLevel() instanceof ServerLevel level)
                || level.getDifficulty() == Difficulty.PEACEFUL
                || (!DIAGNOSTICS && event.getSpawnerDataList().isEmpty())
                || !ModEntities.STRONGHOLD_SLIME.isPresent() || !isInStronghold(level, event.getPos())) {
            return;
        }

        count("candidate_inside_stronghold");
        if (event.getSpawnerDataList().isEmpty()) {
            count("candidate_original_table_empty");
            return;
        }

        EntityType<StrongholdSlime> type = ModEntities.STRONGHOLD_SLIME.get();
        if (event.getSpawnerDataList().stream().noneMatch(entry -> entry.type == type)) {
            event.addSpawnerData(SpawnEntry.SLIME);
            count(event.getSpawnerDataList().contains(SpawnEntry.SLIME)
                    ? "candidate_added" : "candidate_add_failed");
        } else {
            count("candidate_already_present");
        }
    }

    static boolean checkSpawnRules(EntityType<StrongholdSlime> type, ServerLevelAccessor level,
                                   MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!isNatural(reason)) {
            return Mob.checkMobSpawnRules(type, level, reason, pos, random);
        }
        count("placement_checked");
        if (!(level instanceof ServerLevel server) || !isInStronghold(server, pos)) {
            count("placement_rejected_location");
            return false;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL || !Mob.checkMobSpawnRules(type, level, reason, pos, random)) {
            count("placement_rejected_mob_rules");
            return false;
        }
        boolean dark = Monster.isDarkEnoughToSpawn(level, pos, random);
        count(dark ? "placement_pass" : "placement_rejected_light");
        return dark;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void restrictNaturalSpawn(MobSpawnEvent.PositionCheck event) {
        if (event.getEntity() instanceof StrongholdSlime slime && isNatural(event.getSpawnType())
                && (!(event.getLevel() instanceof ServerLevel level) || !isInStronghold(level, slime.blockPosition()))) {
            count("position_rejected_location");
            event.setResult(Event.Result.DENY);
        }
    }

    private static boolean isNatural(MobSpawnType reason) {
        return reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION;
    }

    static boolean isInStronghold(ServerLevel level, BlockPos pos) {
        var chunks = level.getChunkSource();
        var chunk = chunks.getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        var structure = level.registryAccess().registry(Registries.STRUCTURE)
                .flatMap(registry -> registry.getOptional(STRONGHOLD)).orElse(null);
        if (chunk == null || structure == null) {
            return false;
        }
        var structureReferences = chunk.getReferencesForStructure(structure);
        if (structureReferences.isEmpty()) {
            return false;
        }
        count("structure_reference_found");
        LongIterator references = structureReferences.iterator();
        while (references.hasNext()) {
            long reference = references.nextLong();
            var origin = chunks.getChunkNow(ChunkPos.getX(reference), ChunkPos.getZ(reference));
            if (origin == null) {
                count("structure_origin_unloaded");
                continue;
            }
            var start = origin.getStartForStructure(structure);
            if (start != null && start.isValid()
                    && start.getPieces().stream().anyMatch(piece -> piece.getBoundingBox().isInside(pos))) {
                if (DIAGNOSTICS && start instanceof TFStructureStart twilightStart) {
                    count(twilightStart.isConquered() ? "inside_conquered" : "inside_unconquered");
                }
                return true;
            }
        }
        count("structure_no_matching_piece");
        return false;
    }

}
