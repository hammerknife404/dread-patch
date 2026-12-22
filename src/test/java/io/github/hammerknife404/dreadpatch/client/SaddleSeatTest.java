package io.github.hammerknife404.dreadpatch.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The seat is measured off Ice and Fire's dragon models ({@code BodyUpper}'s box); a change there would leave riders
 * floating or sunk. Ice and Fire's jar is on the test classpath; a {@code .tbl} is a zip holding {@code model.json}.
 */
class SaddleSeatTest {
    /**
     * Every Ice and Fire dragon's model (0.49.0: a player rider sits on any of them): fire, ice and
     * lightning share the same {@code BodyUpper} box.
     */
    @ParameterizedTest
    @ValueSource(strings = {"firedragon", "icedragon", "lightningdragon"})
    void riderSitsOnTopOfTheDragonsUpperBody(String dragon) throws Exception {
        JsonObject body = find(model(dragon).getAsJsonArray("cubes"), "BodyUpper");
        assertNotNull(body, "BodyUpper");
        JsonArray offset = body.getAsJsonArray("offset");
        JsonArray size = body.getAsJsonArray("dimensions");
        float front = offset.get(2).getAsFloat() / 16.0F;
        float back = front + size.get(2).getAsFloat() / 16.0F;
        assertEquals(offset.get(1).getAsFloat() / 16.0F, SaddleSeat.Y, 1.0E-4F, "on its top (y runs down)");
        assertEquals(offset.get(0).getAsFloat() + size.get(0).getAsFloat() / 2.0F, SaddleSeat.X * 16.0F, 1.0E-4F, "over its middle");
        assertTrue(SaddleSeat.Z > front && SaddleSeat.Z < back, "over it, front to back");
    }

    private static JsonObject model(String dragon) throws Exception {
        String path = "/assets/iceandfire/models/tabula/" + dragon + "/" + dragon + "_ground.tbl";
        try (InputStream in = SaddleSeatTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "Ice and Fire's " + path + " on the classpath");
            ZipInputStream zip = new ZipInputStream(in);
            for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                if (entry.getName().equals("model.json")) {
                    return JsonParser.parseReader(new InputStreamReader(zip, StandardCharsets.UTF_8)).getAsJsonObject();
                }
            }
            throw new AssertionError("no model.json in " + path);
        }
    }

    private static JsonObject find(JsonArray cubes, String name) {
        for (JsonElement element : cubes) {
            JsonObject cube = element.getAsJsonObject();
            if (name.equals(cube.get("name").getAsString())) {
                return cube;
            }
            JsonObject child = find(cube.getAsJsonArray("children"), name);
            if (child != null) {
                return child;
            }
        }
        return null;
    }
}
