package io.github.lounode.ae2cs.client.gui.icon;

import io.github.lounode.ae2cs.AE2CrystalScience;

import appeng.client.gui.style.Blitter;

import net.minecraft.resources.ResourceLocation;

public final class AECSBlitter {

    private AECSBlitter() {}

    public static final ResourceLocation STATES_TEXTURE = AE2CrystalScience.makeId("textures/gui/states.png");

    public static final Blitter energyBarBase = Blitter.texture(STATES_TEXTURE)
            .src(244, 192, 6, 18);

    public static final Blitter energyBarOverlay = Blitter.texture(STATES_TEXTURE)
            .src(250, 192, 6, 18);

    public static final Blitter fluidCellOverlay = Blitter.texture(STATES_TEXTURE)
            .src(0, 196, 18, 60);

    public static final Blitter energyProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/circuit_etcher_menu.png"))
            .src(176, 34, 6, 18);

    public static final Blitter circuitEtcherProgressBase = Blitter.texture(AE2CrystalScience.makeId("textures/gui/circuit_etcher_menu.png"))
            .src(176, 0, 22, 33);

    public static final Blitter circuitEtcherProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/circuit_etcher_menu.png"))
            .src(199, 0, 22, 33);

    public static final Blitter crystalAggregatorEnergy = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_aggregator_menu.png"))
            .src(176, 34, 6, 18);

    public static final Blitter crystalAggregatorProgressBase = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_aggregator_menu.png"))
            .src(176, 0, 22, 33);

    public static final Blitter crystalAggregatorProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_aggregator_menu.png"))
            .src(199, 0, 22, 33);

    public static final Blitter crystalPulverizerEnergy = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_pulverizer_menu.png"))
            .src(176, 34, 6, 18);

    public static final Blitter crystalPulverizerProgressBase = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_pulverizer_menu.png"))
            .src(176, 0, 22, 16);

    public static final Blitter crystalPulverizerProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_pulverizer_menu.png"))
            .src(176, 17, 22, 16);

    public static final Blitter crystalInfuserProgressBase = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_infuser_menu.png"))
            .src(176, 0, 22, 27);

    public static final Blitter crystalInfuserProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_infuser_menu.png"))
            .src(199, 0, 22, 27);

    public static final Blitter crystalInfuserEnergy = Blitter.texture(AE2CrystalScience.makeId("textures/gui/crystal_infuser_menu.png"))
            .src(176, 34, 6, 18);

    public static final Blitter entropyVariationProgressBase = Blitter.texture(AE2CrystalScience.makeId("textures/gui/entropy_variation_reaction_chamber_menu.png"))
            .src(176, 0, 22, 16);

    public static final Blitter entropyVariationProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/entropy_variation_reaction_chamber_menu.png"))
            .src(176, 17, 22, 16);

    public static final Blitter entropyVariationEnergy = Blitter.texture(AE2CrystalScience.makeId("textures/gui/entropy_variation_reaction_chamber_menu.png"))
            .src(176, 34, 6, 18);

    public static final Blitter pulseCentrifugeEnergy = Blitter.texture(AE2CrystalScience.makeId("textures/gui/pulse_centrifuge_menu.png"))
            .src(176, 34, 6, 18);

    public static final Blitter pulseCentrifugeProgressBase = Blitter.texture(AE2CrystalScience.makeId("textures/gui/pulse_centrifuge_menu.png"))
            .src(176, 0, 22, 23);

    public static final Blitter pulseCentrifugeProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/pulse_centrifuge_menu.png"))
            .src(199, 0, 22, 23);

    public static final Blitter resonatingAggregatorFactoryEnergy = Blitter.texture(AE2CrystalScience.makeId("textures/gui/resonating_aggregator_factory_menu.png"))
            .src(176, 34, 6, 18);

    public static final Blitter resonatingAggregatorFactoryProgressBase = Blitter.texture(AE2CrystalScience.makeId("textures/gui/resonating_aggregator_factory_menu.png"))
            .src(176, 0, 22, 33);

    public static final Blitter resonatingAggregatorFactoryProgress = Blitter.texture(AE2CrystalScience.makeId("textures/gui/resonating_aggregator_factory_menu.png"))
            .src(199, 0, 22, 33);
}
