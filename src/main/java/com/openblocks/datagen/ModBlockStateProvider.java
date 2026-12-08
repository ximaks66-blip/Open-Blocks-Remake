package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.skyblock.SkyBlock;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, OpenBlocks.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        ModelFile elevatorBase = models().withExistingParent("block/elevator_base", mcLoc("block/block"))
            .texture("all", modLoc("block/elevator"))
            .texture("particle", "#all")
            .element()
            .from(0, 0, 0)
            .to(16, 16, 16)
            .allFaces((dir, face) -> face.texture("#all").cullface(dir).tintindex(0))
            .end();

        for (DyeColor color : DyeColor.values()) {
            var block = ModBlocks.ELEVATORS.get(color).get();
            ModelFile model = models().withExistingParent(color.getName() + "_elevator", elevatorBase.getLocation());
            simpleBlockWithItem(block, model);
        }

        simpleBlockWithItem(ModBlocks.SPONGE.get(), cubeAll(ModBlocks.SPONGE.get()));

        ModelFile fanModel = models().orientable(
            "fan",
            modLoc("block/fan_frame"),
            modLoc("block/fan_blades"),
            modLoc("block/fan_frame")
        );
        horizontalBlock(ModBlocks.FAN.get(), fanModel);
        simpleBlockItem(ModBlocks.FAN.get(), fanModel);

        ModelFile bearTrapOpen = models().withExistingParent("bear_trap_open", mcLoc("block/block"))
            .texture("trap", modLoc("block/beartrap"))
            .texture("particle", "#trap")
            .element()
            .from(1.6F, 0.0F, 1.6F)
            .to(14.4F, 1.5F, 14.4F)
            .allFaces((dir, face) -> face.texture("#trap"))
            .end()
            .element()
            .from(1.6F, 1.5F, 1.6F)
            .to(4.6F, 3.0F, 14.4F)
            .allFaces((dir, face) -> face.texture("#trap"))
            .end()
            .element()
            .from(11.4F, 1.5F, 1.6F)
            .to(14.4F, 3.0F, 14.4F)
            .allFaces((dir, face) -> face.texture("#trap"))
            .end();

        ModelFile bearTrapClosed = models().withExistingParent("bear_trap_closed", mcLoc("block/block"))
            .texture("trap", modLoc("block/beartrap"))
            .texture("particle", "#trap")
            .element()
            .from(1.6F, 0.0F, 1.6F)
            .to(14.4F, 1.5F, 14.4F)
            .allFaces((dir, face) -> face.texture("#trap"))
            .end()
            .element()
            .from(4.5F, 1.5F, 2.0F)
            .to(7.5F, 6.4F, 14.0F)
            .allFaces((dir, face) -> face.texture("#trap"))
            .end()
            .element()
            .from(8.5F, 1.5F, 2.0F)
            .to(11.5F, 6.4F, 14.0F)
            .allFaces((dir, face) -> face.texture("#trap"))
            .end();

        horizontalBlock(
            ModBlocks.BEAR_TRAP.get(),
            state -> state.getValue(BearTrapBlock.OPEN) ? bearTrapOpen : bearTrapClosed
        );
        simpleBlockItem(ModBlocks.BEAR_TRAP.get(), bearTrapOpen);

        simpleBlock(
            ModBlocks.LIQUID_XP.get(),
            models().getBuilder("liquid_xp").texture("particle", modLoc("block/xp_juice_still"))
        );

        ModelFile tankModel = models().withExistingParent("tank", mcLoc("block/cube_all"))
            .texture("all", modLoc("block/tank"))
            .renderType("cutout");
        simpleBlockWithItem(ModBlocks.TANK.get(), tankModel);

        ModelFile vacuumHopperModel = models().withExistingParent("vacuum_hopper", mcLoc("block/block"))
            .texture("all", modLoc("block/vacuum_hopper"))
            .texture("particle", "#all")
            .element()
            .from(2.0F, 2.0F, 2.0F)
            .to(14.0F, 14.0F, 14.0F)
            .allFaces((dir, face) -> face.texture("#all"))
            .end();
        simpleBlockWithItem(ModBlocks.VACUUM_HOPPER.get(), vacuumHopperModel);

        ModelFile xpDrainModel = models().withExistingParent("xp_drain", mcLoc("block/block"))
            .texture("all", modLoc("block/xp_drain"))
            .texture("particle", "#all")
            .renderType("cutout")
            .element()
            .from(0.0F, 0.0F, 0.0F)
            .to(16.0F, 1.0F, 16.0F)
            .allFaces((dir, face) -> face.texture("#all"))
            .end();
        simpleBlockWithItem(ModBlocks.XP_DRAIN.get(), xpDrainModel);

        ModelFile xpShowerModel = models().withExistingParent("xp_shower", mcLoc("block/block"))
            .texture("all", modLoc("block/xp_shower"))
            .texture("particle", "#all")
            .element()
            .from(6.0F, 6.0F, 8.0F)
            .to(10.0F, 10.0F, 16.0F)
            .allFaces((dir, face) -> face.texture("#all"))
            .end();
        horizontalBlock(ModBlocks.XP_SHOWER.get(), xpShowerModel);
        simpleBlockItem(ModBlocks.XP_SHOWER.get(), xpShowerModel);

        ModelFile graveModel = models().withExistingParent("grave", mcLoc("block/block"))
            .texture("front", modLoc("block/grave_front"))
            .texture("back", modLoc("block/grave_back"))
            .texture("base", modLoc("block/grave_base"))
            .texture("particle", "#base")
            .element()
            .from(1.0F, 0.0F, 1.0F)
            .to(15.0F, 3.0F, 15.0F)
            .allFaces((dir, face) -> face.texture("#base"))
            .end()
            .element()
            .from(3.0F, 3.0F, 10.0F)
            .to(13.0F, 15.0F, 14.0F)
            .allFaces((dir, face) -> face.texture(
                switch (dir) {
                    case NORTH -> "#front";
                    case SOUTH -> "#back";
                    default -> "#base";
                }
            ))
            .end();
        horizontalBlock(ModBlocks.GRAVE.get(), graveModel);
        simpleBlockItem(ModBlocks.GRAVE.get(), graveModel);

        ModelFile guideModel = models().withExistingParent("guide", mcLoc("block/cube_all"))
            .texture("all", modLoc("block/guide"));
        ModelFile enhancedGuideModel = models().withExistingParent("enhanced_guide", mcLoc("block/cube_all"))
            .texture("all", modLoc("block/guide_new"));
        simpleBlockWithItem(ModBlocks.GUIDE.get(), guideModel);
        simpleBlockWithItem(ModBlocks.ENHANCED_GUIDE.get(), enhancedGuideModel);

        ModelFile canvasModel = models().withExistingParent("canvas", mcLoc("block/cube_all"))
            .texture("all", modLoc("block/canvas"));
        simpleBlockWithItem(ModBlocks.CANVAS.get(), canvasModel);

        ModelFile mixerModel = models().withExistingParent("paint_mixer", mcLoc("block/cube_bottom_top"))
            .texture("side", modLoc("block/paint_mixer"))
            .texture("bottom", modLoc("block/paint_can_bottom"))
            .texture("top", modLoc("block/paint_can_top"));
        horizontalBlock(ModBlocks.PAINT_MIXER.get(), mixerModel);
        simpleBlockItem(ModBlocks.PAINT_MIXER.get(), mixerModel);

        ModelFile skyModel = models().withExistingParent("sky_inactive", mcLoc("block/cube_all"))
            .texture("all", modLoc("block/sky_inactive"));
        for (var skyBlock : java.util.List.of(ModBlocks.SKY_BLOCK.get(), ModBlocks.INVERTED_SKY_BLOCK.get())) {
            getVariantBuilder(skyBlock).forAllStates(state -> ConfiguredModel.builder().modelFile(skyModel).build());
            simpleBlockItem(skyBlock, skyModel);
        }

        ModelFile trophyModel = models().withExistingParent("trophy", mcLoc("block/block"))
            .texture("all", modLoc("block/trophy"))
            .texture("particle", "#all")
            .element().from(2, 0, 2).to(14, 3, 14).allFaces((dir, face) -> face.texture("#all")).end()
            .element().from(4, 3, 4).to(12, 5, 12).allFaces((dir, face) -> face.texture("#all")).end();
        horizontalBlock(ModBlocks.TROPHY.get(), trophyModel);
    }
}
