package com.dungeonmod.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.heightprovider.HeightProvider;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Optional;

public class ChurchStructure extends Structure {

    public static final Codec<ChurchStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Structure.configCodecBuilder(instance),
            StructurePool.REGISTRY_CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
            Identifier.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
            Codec.intRange(0, 30).fieldOf("size").forGetter(structure -> structure.size),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
            Heightmap.Type.CODEC.optionalFieldOf("project_start_to_heightmap")
                    .forGetter(structure -> structure.projectStartToHeightmap),
            Codec.intRange(1, 128).fieldOf("max_distance_from_center")
                    .forGetter(structure -> structure.maxDistanceFromCenter))
            .apply(instance, ChurchStructure::new));

    private final RegistryEntry<StructurePool> startPool;
    private final Optional<Identifier> startJigsawName;
    private final int size;
    private final HeightProvider startHeight;
    private final Optional<Heightmap.Type> projectStartToHeightmap;
    private final int maxDistanceFromCenter;

    public ChurchStructure(Structure.Config config, RegistryEntry<StructurePool> startPool,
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
        int x = context.chunkPos().getStartX();
        int z = context.chunkPos().getStartZ();
        long distSq = (long) x * x + (long) z * z;

        long minDist = 1500;
        long maxDist = 2000;
        long minSq = minDist * minDist;
        long maxSq = maxDist * maxDist;

        // Check ring placement
        // To avoid finding structures in EVERY chunk in the ring, rely on RandomSpread
        // via config.
        // But enforce the ring bounds here.
        if (distSq < minSq || distSq > maxSq) {
            return Optional.empty();
        }

        int y = this.startHeight.get(context.random(), new HeightContext(context.chunkGenerator(), context.world()));
        BlockPos pos = new BlockPos(x, y, z);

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
        return ModStructures.CHURCH;
    }
}
