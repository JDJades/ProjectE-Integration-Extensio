package com.wjx.neoforge.projecteintegration_ext;

import com.google.gson.JsonParser;
import com.hollingsworth.arsnouveau.common.crafting.recipes.CrushRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeSerializer;
import com.wjx.neoforge.projecteintegration_ext.addons.ArsNouveauAddon.ANCrushMapper;
import com.wjx.neoforge.projecteintegration_ext.addons.CreateAddon.CreateSequencedAssemblyMapper;
import com.wjx.neoforge.projecteintegration_ext.addons.ExNihiloSequentiaAddon.ENSPrecipitateMapper;
import com.wjx.neoforge.projecteintegration_ext.addons.ExNihiloSequentiaAddon.ENSSiftingMapper;
import com.wjx.neoforge.projecteintegration_ext.addons.ImmersiveEngineeringAddon.IEAlloyMapper;
import com.wjx.neoforge.projecteintegration_ext.addons.ImmersiveEngineeringAddon.IEMetalPressMapper;
import com.wjx.neoforge.projecteintegration_ext.addons.IndustrialForegoingAddon.IFDissolutionChamberMapper;
import com.wjx.neoforge.projecteintegration_ext.addons.PneumaticCraftAddon.PCRThermoPlantMapper;
import me.desht.pneumaticcraft.api.crafting.TemperatureRange;
import me.desht.pneumaticcraft.api.crafting.ingredient.FluidIngredient;
import me.desht.pneumaticcraft.common.recipes.machine.ThermoPlantRecipeImpl;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.mapper.recipe.IRecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSFake;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.EMCMappingHandler;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import novamachina.exnihilosequentia.world.item.MeshType;
import novamachina.exnihilosequentia.world.item.crafting.MeshWithChance;
import novamachina.exnihilosequentia.world.item.crafting.SiftingRecipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@GameTestHolder(PEIntegration.MODID)
@PrefixGameTestTemplate(false)
public class RecipeMappingGameTests {
    @GameTest(template = "empty")
    public static void precipitate(GameTestHelper test) {
        Recipe<?> coral = recipe(test, "exnihilosequentia:precipitate/ens_brain_coral");
        expect(test, map(test, new ENSPrecipitateMapper(), coral), 1, NSSItem.createItem(Items.BRAIN_CORAL_BLOCK), Map.of(
                item("exnihilosequentia:brain_coral_larva"), 1, fluid("exnihilosequentia:sea_water"), 1000));
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void pneumaticFluidIngredients(GameTestHelper test) {
        PCRThermoPlantMapper mapper = new PCRThermoPlantMapper();
        NSSItem input = NSSItem.createItem(Items.COAL);
        NSSItem output = NSSItem.createItem(Items.DIAMOND);
        NSSFluid water = NSSFluid.createFluid(Fluids.WATER);
        NSSFluid lava = NSSFluid.createFluid(Fluids.LAVA);

        expect(test, map(test, mapper, thermoPlant(FluidIngredient.of(250, Fluids.WATER))), 1, output,
                Map.of(input, 1, water, 250));

        List<Conversion> alternatives = map(test, mapper, thermoPlant(FluidIngredient.of(600, Fluids.WATER, Fluids.LAVA)));
        NormalizedSimpleStack group = alternatives.stream().filter(c -> c.inputs().equals(Map.of(water, 1)))
                .findFirst().orElseThrow().output();
        expect(test, alternatives, 1, group, Map.of(lava, 1));
        expect(test, alternatives, 1, output, Map.of(input, 1, group, 600));

        FluidIngredient missing = FluidIngredient.of(250, FluidTags.create(id("projecteintegration_ext:missing_fluid")));
        test.assertTrue(map(test, mapper, thermoPlant(missing)).isEmpty(), "An unresolved fluid tag must prevent the conversion");
        expect(test, map(test, mapper, thermoPlant(FluidIngredient.EMPTY)), 1, output, Map.of(input, 1));
        expect(test, map(test, mapper, thermoPlant(FluidIngredient.of(0))), 1, output, Map.of(input, 1));
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void arsCrushing(GameTestHelper test) {
        ANCrushMapper mapper = new ANCrushMapper();
        Map<NormalizedSimpleStack, Integer> cornflower = Map.of(NSSItem.createItem(Items.CORNFLOWER), 1);
        expect(test, map(test, mapper, recipe(test, "ars_nouveau:crush_blue_dye")), 2, NSSItem.createItem(Items.BLUE_DYE), cornflower);

        CrushRecipe mixed = new CrushRecipe("mapping_test", Ingredient.of(Items.CORNFLOWER))
                .withItems(new ItemStack(Items.BLUE_DYE, 2), 1f)
                .withItems(new ItemStack(Items.DIAMOND), 0.25f);
        List<Conversion> conversions = map(test, mapper, mixed);
        expect(test, conversions, 2, NSSItem.createItem(Items.BLUE_DYE), cornflower);
        test.assertTrue(conversions.size() == 1, "A chance-based byproduct was mapped");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void immersiveEngineeringInputs(GameTestHelper test) {
        Recipe<?> press = recipe(test, "immersiveengineering:metalpress/blaze_rod");
        expect(test, map(test, new IEMetalPressMapper(), press), 1, NSSItem.createItem(Items.BLAZE_ROD),
                Map.of(NSSItem.createItem(Items.BLAZE_POWDER), 5));

        Recipe<?> alloy = recipe(test, "immersiveengineering:alloysmelter/insulating_glass");
        List<Conversion> conversions = map(test, new IEAlloyMapper(), alloy);
        Conversion output = conversions.stream().filter(c -> c.output().equals(item("immersiveengineering:insulating_glass")))
                .findFirst().orElseThrow();
        test.assertTrue(output.amount() == 2 && output.inputs().size() == 2
                        && uses(conversions, output, NSSItem.createItem(Items.GLASS), 2)
                        && uses(conversions, output, item("immersiveengineering:dust_iron"), 1),
                "Insulating glass should use two glass and one iron dust: " + output);
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void createAssembly(GameTestHelper test) {
        CreateSequencedAssemblyMapper mapper = new CreateSequencedAssemblyMapper();
        List<Conversion> tracks = map(test, mapper, recipe(test, "create:sequenced_assembly/track"));
        NSSItem iron = NSSItem.createItem(Items.IRON_NUGGET);
        NormalizedSimpleStack nuggets = tracks.stream().filter(c -> c.inputs().equals(Map.of(iron, 1)))
                .findFirst().orElseThrow().output();
        expect(test, tracks, 1, nuggets, Map.of(item("create:zinc_nugget"), 1));
        Conversion track = tracks.stream().filter(c -> c.output().equals(item("create:track"))).findFirst().orElseThrow();
        test.assertTrue(track.amount() == 1 && track.inputs().size() == 2 && track.inputs().getOrDefault(nuggets, 0) == 2
                        && uses(tracks, track, NSSItem.createItem(Items.STONE_SLAB), 1),
                "Each track requires one sleeper and two nuggets: " + track);

        List<Conversion> sheets = map(test, mapper, recipe(test, "create:sequenced_assembly/sturdy_sheet"));
        Conversion sheet = sheets.stream().filter(c -> c.output().equals(item("create:sturdy_sheet"))).findFirst().orElseThrow();
        test.assertTrue(sheet.amount() == 1 && sheet.inputs().size() == 2
                        && uses(sheets, sheet, item("create:powdered_obsidian"), 1)
                        && uses(sheets, sheet, NSSFluid.createFluid(Fluids.LAVA), 500),
                "A sturdy sheet requires powdered obsidian and 500 mB of lava: " + sheet);

        Recipe<?> repeated = new SequencedAssemblyRecipeSerializer().fromJson(id("projecteintegration_ext:repeated_assembly"),
                JsonParser.parseString("""
                        {"ingredient":{"item":"minecraft:iron_ingot"},"loops":3,
                         "transitionalItem":{"item":"minecraft:paper"},"results":[{"item":"minecraft:redstone"}],
                         "sequence":[
                           {"type":"create:deploying","ingredients":[{"item":"minecraft:paper"},{"item":"minecraft:stick"}],"results":[{"item":"minecraft:paper"}]},
                           {"type":"create:deploying","keepHeldItem":true,"ingredients":[{"item":"minecraft:paper"},{"item":"minecraft:blaze_rod"}],"results":[{"item":"minecraft:paper"}]},
                           {"type":"create:deploying","ingredients":[{"item":"minecraft:paper"},{"item":"minecraft:diamond_sword"}],"results":[{"item":"minecraft:paper"}]},
                           {"type":"create:filling","ingredients":[{"item":"minecraft:paper"},{"fluid":"minecraft:water","amount":100}],"results":[{"item":"minecraft:paper"}]}
                         ]}
                        """).getAsJsonObject());
        expect(test, map(test, mapper, repeated), 1, NSSItem.createItem(Items.REDSTONE), Map.of(
                NSSItem.createItem(Items.IRON_INGOT), 1, NSSItem.createItem(Items.STICK), 3, NSSFluid.createFluid(Fluids.WATER), 300));
        List<Conversion> precision = map(test, mapper, recipe(test, "create:sequenced_assembly/precision_mechanism"));
        Conversion mechanism = precision.stream().filter(c -> c.output().equals(item("create:precision_mechanism")))
                .findFirst().orElseThrow();
        test.assertTrue(mechanism.amount() == 4 && uses(precision, mechanism, item("create:golden_sheet"), 5)
                        && uses(precision, mechanism, item("create:cogwheel"), 25)
                        && uses(precision, mechanism, item("create:large_cogwheel"), 25)
                        && uses(precision, mechanism, NSSItem.createItem(Items.IRON_NUGGET), 25),
                "Precision mechanisms should use the 120/150 weighted probability: " + mechanism);

        Recipe<?> weighted = new SequencedAssemblyRecipeSerializer().fromJson(id("projecteintegration_ext:weighted_assembly"),
                JsonParser.parseString("""
                        {"ingredient":{"item":"minecraft:iron_ingot"},"loops":1,
                         "transitionalItem":{"item":"minecraft:paper"},
                         "results":[{"item":"minecraft:redstone","count":2,"chance":3},
                                    {"item":"minecraft:redstone","chance":1},
                                    {"item":"minecraft:diamond","chance":4},
                                    {"item":"minecraft:emerald","chance":0}],
                         "sequence":[{"type":"create:pressing","ingredients":[{"item":"minecraft:paper"}],"results":[{"item":"minecraft:paper"}]}]}
                        """).getAsJsonObject());
        List<Conversion> weightedConversions = map(test, mapper, weighted);
        expect(test, weightedConversions, 7, NSSItem.createItem(Items.REDSTONE), Map.of(NSSItem.createItem(Items.IRON_INGOT), 8));
        expect(test, weightedConversions, 1, NSSItem.createItem(Items.DIAMOND), Map.of(NSSItem.createItem(Items.IRON_INGOT), 2));
        test.assertTrue(weightedConversions.size() == 2, "Zero-weight results must not be mapped");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void dissolutionChamber(GameTestHelper test) {
        List<Conversion> conversions = map(test, new IFDissolutionChamberMapper(),
                recipe(test, "industrialforegoing:dissolution_chamber/laser_lens5"));
        Conversion lens = conversions.stream().filter(c -> c.output().equals(item("industrialforegoing:laser_lens5")))
                .findFirst().orElseThrow();
        test.assertTrue(lens.amount() == 1 && lens.inputs().size() == 3
                        && uses(conversions, lens, NSSItem.createItem(Items.GLASS_PANE), 4)
                        && uses(conversions, lens, NSSItem.createItem(Items.LIME_DYE), 1)
                        && lens.inputs().getOrDefault(fluid("industrialforegoing:latex"), 0) == 250,
                "Expected four glass panes, one lime dye and 250 mB of latex: " + lens);
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void sifting(GameTestHelper test) {
        ENSSiftingMapper mapper = new ENSSiftingMapper();
        Recipe<?> acacia = recipe(test, "exnihilosequentia:sifting/ens_acacia_leaves");
        test.assertTrue(map(test, mapper, acacia).isEmpty(), "Acacia saplings should not be guaranteed");
        SiftingRecipe mixed = new SiftingRecipe(id("projecteintegration_ext:mixed_sifting"), Ingredient.of(Items.GRAVEL),
                new ItemStack(Items.FLINT), false, new MeshWithChance(MeshType.STRING, 0.5f), new MeshWithChance(MeshType.IRON, 1f));
        test.assertTrue(map(test, mapper, mixed).isEmpty(), "A guarantee that depends on the mesh should be skipped");
        SiftingRecipe guaranteed = new SiftingRecipe(id("projecteintegration_ext:guaranteed_sifting"), Ingredient.of(Items.GRAVEL),
                new ItemStack(Items.FLINT, 2), false, new MeshWithChance(MeshType.STRING, 1f), new MeshWithChance(MeshType.IRON, 1f),
                new MeshWithChance(MeshType.IRON, 0.25f));
        expect(test, map(test, mapper, guaranteed), 2, NSSItem.createItem(Items.FLINT), Map.of(NSSItem.createItem(Items.GRAVEL), 1));
        test.succeed();
    }

    @GameTest(template = "empty", batch = "emc_reload", timeoutTicks = 1200)
    public static void emcReload(GameTestHelper test) {
        var server = test.getLevel().getServer();
        int previousLoad = EMCMappingHandler.getLoadIndex();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "reload");
        test.succeedWhen(() -> test.assertTrue(EMCMappingHandler.getLoadIndex() > previousLoad
                && EMCMappingHandler.getEmcMapSize() > 0, "ProjectE should rebuild a populated EMC map after reload"));
    }

    private static ThermoPlantRecipeImpl thermoPlant(FluidIngredient ingredient) {
        return new ThermoPlantRecipeImpl(id("projecteintegration_ext:thermo_test"), ingredient, Ingredient.of(Items.COAL),
                FluidStack.EMPTY, new ItemStack(Items.DIAMOND), TemperatureRange.any(), 0, 1, 1, false);
    }

    private static Recipe<?> recipe(GameTestHelper test, String id) {
        return test.getLevel().getRecipeManager().byKey(id(id)).orElseThrow(() -> new IllegalStateException("Missing recipe " + id));
    }

    private static ResourceLocation id(String id) {
        return new ResourceLocation(id);
    }

    private static NSSItem item(String id) {
        return NSSItem.createItem(id(id));
    }

    private static NSSFluid fluid(String id) {
        return NSSFluid.createFluid(id(id));
    }

    private static List<Conversion> map(GameTestHelper test, IRecipeTypeMapper mapper, Recipe<?> recipe) {
        RecordingCollector collector = new RecordingCollector();
        Map<Set<NormalizedSimpleStack>, NormalizedSimpleStack> groups = new HashMap<>();
        mapper.handleRecipe(collector, recipe, test.getLevel().registryAccess(), members -> {
            NormalizedSimpleStack existing = groups.get(members);
            if (existing != null) return new Tuple<>(existing, false);
            NormalizedSimpleStack group = NSSFake.create("recipe_test_" + groups.size());
            groups.put(Set.copyOf(members), group);
            return new Tuple<>(group, true);
        });
        return collector.conversions;
    }

    private static void expect(GameTestHelper test, List<Conversion> conversions, int amount, NormalizedSimpleStack output,
                               Map<NormalizedSimpleStack, Integer> inputs) {
        Conversion expected = new Conversion(amount, output, inputs);
        test.assertTrue(conversions.contains(expected), "Expected " + expected + ", recorded " + conversions);
    }

    private static boolean uses(List<Conversion> conversions, Conversion output, NormalizedSimpleStack input, int amount) {
        return output.inputs().getOrDefault(input, 0) == amount || conversions.stream().anyMatch(option -> option.amount() == 1
                && option.inputs().equals(Map.of(input, 1)) && output.inputs().getOrDefault(option.output(), 0) == amount);
    }

    private record Conversion(int amount, NormalizedSimpleStack output, Map<NormalizedSimpleStack, Integer> inputs) {}

    private static class RecordingCollector implements IMappingCollector<NormalizedSimpleStack, Long> {
        private final List<Conversion> conversions = new ArrayList<>();

        @Override
        public void addConversion(int amount, NormalizedSimpleStack output, Map<NormalizedSimpleStack, Integer> inputs) {
            conversions.add(new Conversion(amount, output, Map.copyOf(inputs)));
        }

        @Override
        public void addConversion(int amount, NormalizedSimpleStack output, Iterable<NormalizedSimpleStack> inputs) {
            Map<NormalizedSimpleStack, Integer> counts = new HashMap<>();
            inputs.forEach(input -> counts.merge(input, 1, Integer::sum));
            addConversion(amount, output, counts);
        }

        @Override public void setValueBefore(NormalizedSimpleStack stack, Long value) { throw new UnsupportedOperationException(); }
        @Override public void setValueAfter(NormalizedSimpleStack stack, Long value) { throw new UnsupportedOperationException(); }
        @Override public void setValueFromConversion(int amount, NormalizedSimpleStack output, Map<NormalizedSimpleStack, Integer> inputs) { throw new UnsupportedOperationException(); }
        @Override public void setValueFromConversion(int amount, NormalizedSimpleStack output, Iterable<NormalizedSimpleStack> inputs) { throw new UnsupportedOperationException(); }
        @Override public void finishCollection() {}
    }
}
