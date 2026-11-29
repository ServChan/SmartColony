package org.lts.smartcolony.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ResourcesTest {
    @Test
    void blueprintsParseAndCanBeCrafted() {
        Stock rich = new Stock();
        rich.add(Ids.mc("oak_log"), 400);
        rich.add(Ids.mc("cobblestone"), 400);
        rich.add(Ids.mc("glass"), 30);
        rich.add(Ids.mc("white_wool"), 72);
        rich.add(Ids.mc("coal"), 20);
        rich.add(Ids.mc("iron_ingot"), 64);
        rich.add(Ids.mc("wheat"), 128);
        rich.add(Ids.mc("flint"), 4);
        rich.add(Ids.mc("dirt"), 400);
        rich.add(Ids.mc("honeycomb"), 12);
        for (String id : Blueprints.IDS) {
            Blueprint blueprint = Blueprints.get(id);
            Map<String, Integer> materials = new java.util.TreeMap<>(blueprint.materials("oak"));
            assertFalse(materials.isEmpty(), id);
            Map<String, String> swaps = MaterialSwaps.propose(materials, Map.of(), true, (item, count) -> CraftPlanner.plan(rich, item, count).isPresent());
            for (Map.Entry<String, String> swap : swaps.entrySet()) {
                int count = materials.remove(swap.getKey());
                Blueprint.Material replacement = Blueprint.material(MaterialSwaps.resolve(swap.getValue(), "oak"));
                if (replacement != null) {
                    materials.merge(replacement.item(), replacement.count() * count, Integer::sum);
                }
            }
            assertTrue(CraftPlanner.plan(rich, materials).isPresent(), id + " needs " + materials);
            assertTrue(blueprint.doorX() >= 0 && blueprint.doorX() < blueprint.sizeX(), id);
        }
        assertEquals(2, Blueprints.get("house_family").beds());
        assertEquals(6, Blueprints.get("storage_shed").containers().size());
    }

    @Test
    void gridPathAvoidsCliffsAndBlocks() {
        int[][] heights = new int[10][10];
        boolean[][] blocked = new boolean[10][10];
        for (int z = 0; z < 9; z++) {
            blocked[5][z] = true;
        }
        heights[3][9] = 70;
        GridPath.Terrain terrain = new GridPath.Terrain() {
            @Override
            public int height(int x, int z) {
                return x < 0 || z < 0 || x >= 10 || z >= 10 ? 1000 : heights[x][z];
            }

            @Override
            public boolean blocked(int x, int z) {
                return x < 0 || z < 0 || x >= 10 || z >= 10 || blocked[x][z];
            }

            @Override
            public boolean preferred(int x, int z) {
                return false;
            }
        };
        List<int[]> path = GridPath.find(terrain, 0, 0, 9, 0, 5000);
        assertFalse(path.isEmpty());
        assertEquals(0, path.getFirst()[0]);
        assertEquals(9, path.getLast()[0]);
        for (int[] cell : path) {
            assertFalse(blocked[cell[0]][cell[1]]);
            assertFalse(cell[0] == 3 && cell[1] == 9);
        }
        blocked[5][9] = true;
        assertTrue(GridPath.find(terrain, 0, 0, 9, 0, 5000).isEmpty());
    }
}
