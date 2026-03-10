package com.dungeonmod.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.heightprovider.HeightProvider;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.util.math.BlockPos;

import java.util.Optional;

public class DungeonTowerStructure extends Structure {

    public static final Codec<DungeonTowerStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Structure.configCodecBuilder(instance),
            StructurePool.REGISTRY_CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
            Identifier.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
            Codec.intRange(0, 30).fieldOf("size").forGetter(structure -> structure.size),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
            Heightmap.Type.CODEC.optionalFieldOf("project_start_to_heightmap")
                    .forGetter(structure -> structure.projectStartToHeightmap),
            Codec.intRange(1, 128).fieldOf("max_distance_from_center")
                    .forGetter(structure -> structure.maxDistanceFromCenter))
            .apply(instance, DungeonTowerStructure::new));

    private final RegistryEntry<StructurePool> startPool;
    private final Optional<Identifier> startJigsawName;
    private final int size;
    private final HeightProvider startHeight;
    private final Optional<Heightmap.Type> projectStartToHeightmap;
    private final int maxDistanceFromCenter;

    public DungeonTowerStructure(Structure.Config config, RegistryEntry<StructurePool> startPool,
            Optional<Identifier> startJigsawName, int size, HeightProvider startHeight,
            Optional<Heightmap.Type> projectStartToHeightmap, int maxDistanceFromCenter) {
        super(config);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.size = size;
        this.startHeight = startHeight;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
    }

    @Override
    public Optional<Structure.StructurePosition> getStructurePosition(Structure.Context context) {
        // Enforce fixed generation at chunk (10, 10)
        if (context.chunkPos().x != 10 || context.chunkPos().z != 10) {
            return Optional.empty();
        }

        // Calculate Y position
        int y = this.startHeight.get(context.random(), new HeightContext(context.chunkGenerator(), context.world()));
        BlockPos pos = new BlockPos(context.chunkPos().getStartX(), y, context.chunkPos().getStartZ());

        return StructurePoolBasedGenerator.generate(
                context,
                this.startPool,
                this.startJigsawName,
                this.size,
                pos,
                false, // useExpansionHack
                this.projectStartToHeightmap,
                this.maxDistanceFromCenter);
    }

    @Override
    public StructureType<?> getType() {
        return ModStructures.DUNGEON_TOWER;
    }
}
