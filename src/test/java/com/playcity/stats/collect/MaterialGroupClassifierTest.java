package com.playcity.stats.collect;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class MaterialGroupClassifierTest {
    @Test
    void classifiesSpecificFamiliesBeforeGenericNames() {
        assertEquals("sandstone", MaterialGroupClassifier.classify(Material.RED_SANDSTONE));
        assertEquals("end", MaterialGroupClassifier.classify(Material.END_STONE_BRICKS));
        assertEquals("nether", MaterialGroupClassifier.classify(Material.RED_NETHER_BRICKS));
        assertEquals("container", MaterialGroupClassifier.classify(Material.ENDER_CHEST));
        assertEquals("redstone", MaterialGroupClassifier.classify(Material.SPRUCE_BUTTON));
    }

    @Test
    void oreMatchingDoesNotUseAnUnboundedSubstring() {
        assertEquals("ore", MaterialGroupClassifier.classify(Material.DEEPSLATE_DIAMOND_ORE));
        assertEquals("other", MaterialGroupClassifier.classify(Material.SPORE_BLOSSOM));
    }

    @Test
    void classifiesNew26_3BlocksWithoutChangingStoredGroupKeys() {
        assumeTrue(System.getProperty("paperApiVersion", "").startsWith("26.3"));

        assertGroup("POPLAR_LOG", "log");
        assertGroup("STRIPPED_POPLAR_WOOD", "log");
        assertGroup("POPLAR_PLANKS", "planks");
        assertGroup("POPLAR_DOOR", "door");
        assertGroup("POPLAR_BUTTON", "redstone");
        assertGroup("WHITE_WOOL_SLAB", "wool");
        assertGroup("WHITE_WOOL_STAIRS", "wool");
        assertGroup("WHITE_CONCRETE_SLAB", "concrete");
        assertGroup("WHITE_CONCRETE_STAIRS", "concrete");
        assertGroup("RED_CUSHION", "other");
        assertGroup("SHELF_MUSHROOM", "other");
        assertGroup("RED_SHRUB", "other");
        assertGroup("STRAW_BED", "other");
    }

    private static void assertGroup(String name, String expected) {
        Material material = Material.getMaterial(name);
        assertNotNull(material, name);
        assertEquals(expected, MaterialGroupClassifier.classify(material), name);
    }
}
