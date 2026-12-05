package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import github.gold_block.world.structure.LichTowerPiece;
import github.gold_block.world.structure.lich.LichJigsawPiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModStructurePieces {

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, TwilightDusk.MODID);

    public static final RegistryObject<StructurePieceType> LICH_TOWER =
            STRUCTURE_PIECES.register("lich_tower", () -> (context, tag) -> new LichTowerPiece(context, tag));

    public static final RegistryObject<StructurePieceType> LICH_TOWER_JIGSAW =
            STRUCTURE_PIECES.register("lich_tower_jigsaw",
                    () -> (context, tag) -> LichJigsawPiece.defaultDeserialize(context, tag));
}
