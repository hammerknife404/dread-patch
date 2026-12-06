#!/usr/bin/env python3
"""Give a local copy of Complementary (Unbound or Reimagined, r5.8.x) a Dreadlands of its own.

Complementary draws any dimension it doesn't know as the overworld, with its own warm gold sunlight: the
Dreadlands' dimmed, pale cyan sun (client/DreadlandsSky) is lost under it. This script copies the pack's
overworld programs into a folder Iris uses only for `dreadpatch:dreadlands` (dimension.properties), with
DREADLANDS defined there, and adds code under `#ifdef DREADLANDS` that:

  - turns the sunlight and moonlight pale cyan (0.62, 0.93, 1.0) and dims them (--sun, --ambient),
  - leans the sky and its fog toward the same cyan (--sky-tint) and dims the sky a little (--sky),
  - draws the sun and moon discs in it, dimmed as the vanilla textures are (--sun-disc, --moon-disc),
  - thickens the pack's distance haze (--haze).

Everywhere else (the overworld, the Nether, the End) the pack is byte for byte what it was: the new
code is only compiled in the Dreadlands' folder.

Storm, Rime Chasma and Whiteout fog are drawn by the mod itself while a shader pack is on
(client/ShaderFog), so this script leaves fog distance alone.

LICENSE: Complementary's license doesn't allow sharing a changed copy, nor putting one in a modpack.
This is for your own install: run it on your own copy, keep the result to yourself. Nothing of
Complementary's is in this script beyond the few short lines it looks for.

Usage:
  python3 tools/shaders/patch_complementary.py PATH/TO/ComplementaryUnbound_r5.8.1.zip [-o OUT.zip] [--sun 0.45 ...]

Writes "<name> + Dreadlands.zip" beside the input unless -o says otherwise; the input is never changed.
Pick the new pack in Iris's shader pack screen.
"""

import argparse
import re
import sys
import zipfile
from pathlib import PurePosixPath

FOLDER = "world_dreadlands"
DIMENSION = "dreadpatch:dreadlands"

HELPER = """#ifndef INCLUDE_DREADLANDS
    #define INCLUDE_DREADLANDS
    // Added by Dread Patch's tools/shaders/patch_complementary.py: the Dreadlands' dread sun.
    #ifdef DREADLANDS
        #define DREAD_SUN_LIGHT {sun}
        #define DREAD_AMBIENT {ambient}
        #define DREAD_SKY {sky}
        #define DREAD_SKY_TINT {sky_tint}
        #define DREAD_SUN_DISC {sun_disc}
        #define DREAD_MOON_DISC {moon_disc}
        #define DREAD_HAZE {haze}
        // Pale cyan, as her dread fire is cyan (DreadlandsSky.SUN_TINT).
        const vec3 dreadSunTint = vec3(0.62, 0.93, 1.0);

        float DreadLuma(vec3 c) {{
            return dot(c, vec3(0.2126, 0.7152, 0.0722));
        }}

        // c, as bright as it was, amount of the way to the dread sun's colour.
        vec3 DreadTint(vec3 c, float amount) {{
            return mix(c, dreadSunTint * (DreadLuma(c) / DreadLuma(dreadSunTint)), amount);
        }}
    #endif
#endif
"""

INCLUDE = '#include "/lib/dreadlands.glsl"\n'

# (file under shaders/, the text looked for, what it becomes, how many times it must be found).
# Each keeps the pack's own line in an #else, so outside the Dreadlands nothing changes.
PATCHES = [
    ("lib/colors/lightAndAmbientColors.glsl",
     "        vec3 lightColor   = mix(clearLightColor, rainLightColor, rainFactor);\n"
     "        vec3 ambientColor = mix(clearAmbientColor, rainAmbientColor, rainFactor);\n",
     "        #ifdef DREADLANDS\n"
     "            vec3 lightColor   = DreadTint(mix(clearLightColor, rainLightColor, rainFactor), 1.0) * DREAD_SUN_LIGHT;\n"
     "            vec3 ambientColor = DreadTint(mix(clearAmbientColor, rainAmbientColor, rainFactor), 0.6) * DREAD_AMBIENT;\n"
     "        #else\n"
     "        vec3 lightColor   = mix(clearLightColor, rainLightColor, rainFactor);\n"
     "        vec3 ambientColor = mix(clearAmbientColor, rainAmbientColor, rainFactor);\n"
     "        #endif\n",
     1),
    ("lib/atmospherics/sky.glsl",
     "        return finalSky;\n",
     "        #ifdef DREADLANDS\n"
     "            finalSky = DreadTint(finalSky, DREAD_SKY_TINT) * DREAD_SKY;\n"
     "        #endif\n"
     "        return finalSky;\n",
     2),
    ("lib/atmospherics/fog/mainFog.glsl",
     "        fog *= altitudeFactor;\n",
     "        fog *= altitudeFactor;\n"
     "        #ifdef DREADLANDS\n"
     "            fog = min(fog * DREAD_HAZE, 1.0);\n"
     "        #endif\n",
     1),
    ("lib/atmospherics/fog/mainFog.glsl",
     "                vec3 fogColorM = GetAtmFogColor(altitudeFactorRaw, VdotS);\n",
     "                vec3 fogColorM = GetAtmFogColor(altitudeFactorRaw, VdotS);\n"
     "                #ifdef DREADLANDS\n"
     "                    fogColorM = DreadTint(fogColorM, DREAD_SKY_TINT) * DREAD_SKY;\n"
     "                #endif\n",
     1),
    # The drawn sun and moon (SUN_MOON_STYLE 2 and 3, Unbound's).
    ("program/gbuffers_skybasic.glsl",
     "                    color.rgb = mix(color.rgb, vec3(0.9, 0.5, 0.3) * 25.0, sunMoonMixer);\n",
     "                    #ifdef DREADLANDS\n"
     "                        color.rgb = mix(color.rgb, DreadTint(vec3(0.9, 0.5, 0.3), 1.0) * 25.0 * DREAD_SUN_DISC, sunMoonMixer);\n"
     "                    #else\n"
     "                    color.rgb = mix(color.rgb, vec3(0.9, 0.5, 0.3) * 25.0, sunMoonMixer);\n"
     "                    #endif\n",
     1),
    ("program/gbuffers_skybasic.glsl",
     "                    color.rgb = mix(color.rgb, moonColor, sunMoonMixer);\n",
     "                    #ifdef DREADLANDS\n"
     "                        moonColor = DreadTint(moonColor, 1.0) * DREAD_MOON_DISC;\n"
     "                    #endif\n"
     "                    color.rgb = mix(color.rgb, moonColor, sunMoonMixer);\n",
     1),
    # The textured sun and moon (SUN_MOON_STYLE 1, Reimagined's). Our own dimmed textures are drawn there.
    ("program/gbuffers_skytextured.glsl",
     "                color.rgb *= mix(vec3(1.1, 0.55, 0.0), vec3(0.35), rainFactor * 0.75) * 4.5;\n",
     "                #ifdef DREADLANDS\n"
     "                    color.rgb *= DreadTint(mix(vec3(1.1, 0.55, 0.0), vec3(0.35), rainFactor * 0.75), 1.0) * 4.5 * DREAD_SUN_DISC;\n"
     "                #else\n"
     "                color.rgb *= mix(vec3(1.1, 0.55, 0.0), vec3(0.35), rainFactor * 0.75) * 4.5;\n"
     "                #endif\n",
     1),
    ("program/gbuffers_skytextured.glsl",
     "                color.rgb *= smoothstep1(min1(length(color.rgb))) * 1.3;\n",
     "                color.rgb *= smoothstep1(min1(length(color.rgb))) * 1.3;\n"
     "                #ifdef DREADLANDS\n"
     "                    color.rgb = DreadTint(color.rgb, 1.0) * DREAD_MOON_DISC;\n"
     "                #endif\n",
     1),
]

# Where the helper is included in each patched file: after this line (once), at global scope.
INCLUDE_AFTER = {
    "lib/colors/lightAndAmbientColors.glsl": "    #define INCLUDE_LIGHT_AND_AMBIENT_COLORS\n",
    "program/gbuffers_skybasic.glsl": '#include "/lib/common.glsl"\n',
    "program/gbuffers_skytextured.glsl": '#include "/lib/common.glsl"\n',
}
# Files with no include guard of their own to hang it from: at the very top.
INCLUDE_AT_TOP = ["lib/atmospherics/sky.glsl", "lib/atmospherics/fog/mainFog.glsl"]

SHADER_SOURCE = (".fsh", ".vsh", ".gsh", ".csh", ".tcs", ".tes", ".glsl")


def fail(message):
    sys.exit("patch_complementary: " + message)


def replace_once(text, old, new, name):
    if text.count(old) != 1:
        fail(f"{name}: expected one '{old.strip()}', found {text.count(old)} (a different Complementary version?)")
    return text.replace(old, new)


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("pack", help="Complementary Unbound or Reimagined zip (r5.8.x)")
    parser.add_argument("-o", "--out", help="output zip (default: '<name> + Dreadlands.zip' beside the input)")
    parser.add_argument("--sun", type=float, default=0.45, help="direct sun and moon light, of the pack's own (0.45)")
    parser.add_argument("--ambient", type=float, default=0.75, help="sky-lit ambient light, of the pack's own (0.75)")
    parser.add_argument("--sky", type=float, default=0.85, help="sky and haze brightness, of the pack's own (0.85)")
    parser.add_argument("--sky-tint", type=float, default=0.35, help="how far the sky and haze lean to the dread sun's cyan (0.35)")
    parser.add_argument("--sun-disc", type=float, default=0.80, help="the sun's brightness (0.80, DreadlandsSky.SUN_BRIGHTNESS)")
    parser.add_argument("--moon-disc", type=float, default=0.55, help="the moon's brightness (0.55, DreadlandsSky.MOON_BRIGHTNESS)")
    parser.add_argument("--haze", type=float, default=1.6, help="distance haze, times the pack's own (1.6)")
    args = parser.parse_args()

    source = PurePosixPath(args.pack)
    out = args.out or str(source.with_name(source.stem + " + Dreadlands.zip"))
    if out == args.pack:
        fail("the output would overwrite the input")

    with zipfile.ZipFile(args.pack) as pack:
        names = pack.namelist()
        dims = [n for n in names if n.endswith("shaders/dimension.properties")]
        if len(dims) != 1:
            fail("no shaders/dimension.properties in the zip: is it a Complementary shader pack?")
        root = dims[0][: -len("dimension.properties")]  # ".../shaders/"
        files = {n: pack.read(n) for n in names if not n.endswith("/")}
        infos = {i.filename: i for i in pack.infolist()}

    if any(n.startswith(root + FOLDER + "/") for n in files):
        fail(f"the pack already has {FOLDER}/: it's been patched already")
    overworld = [n for n in files if n.startswith(root + "world0/")]
    if not overworld:
        fail("no world0/ folder in the pack")

    # The pack's files have Windows line endings: read them as plain newlines, write them back as they were.
    crlf = {}

    def text(name):
        raw = files[root + name].decode("utf-8")
        crlf.setdefault(name, "\r\n" in raw)
        return raw.replace("\r\n", "\n")

    def put(name, value):
        files[root + name] = (value.replace("\n", "\r\n") if crlf.get(name) else value).encode("utf-8")

    # Iris checks a dimension's own id before '*'.
    dimension = text("dimension.properties")
    put("dimension.properties", dimension.rstrip("\n") + f"\n\ndimension.{FOLDER}={DIMENSION}\n")

    # Settings that switch a program off per world, for the new world too.
    properties = text("shaders.properties")
    properties = re.sub(r"^(\s*)program\.world0/(.*)$", lambda m: f"{m.group(0)}\n{m.group(1)}program.{FOLDER}/{m.group(2)}",
                        properties, flags=re.M)
    put("shaders.properties", properties)

    # The overworld's programs, DREADLANDS defined beside OVERWORLD.
    for name in overworld:
        data = files[name]
        if name.endswith(SHADER_SOURCE):
            source_text = data.decode("utf-8")
            source_text = re.sub(r"^#define OVERWORLD(\r?\n)", r"#define OVERWORLD\1#define DREADLANDS\1", source_text, count=1, flags=re.M)
            data = source_text.encode("utf-8")
        files[root + FOLDER + "/" + name[len(root + "world0/"):]] = data
    defined = sum(1 for n in files if n.startswith(root + FOLDER + "/") and b"#define DREADLANDS" in files[n])
    if defined == 0:
        fail("no '#define OVERWORLD' in world0's programs (a different Complementary version?)")

    args_values = {k: f"{v:.4f}" for k, v in vars(args).items() if isinstance(v, float)}
    put("lib/dreadlands.glsl", HELPER.format(**args_values))

    patched = {}
    for name, old, new, count in PATCHES:
        body = patched.get(name, text(name))
        if body.count(old) != count:
            fail(f"{name}: expected '{old.strip()}' {count} time(s), found {body.count(old)} (a different Complementary version?)")
        patched[name] = body.replace(old, new)
    for name, anchor in INCLUDE_AFTER.items():
        patched[name] = replace_once(patched[name], anchor, anchor + INCLUDE, name)
    for name in INCLUDE_AT_TOP:
        patched[name] = INCLUDE + patched[name]
    for name, body in patched.items():
        put(name, body)

    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as result:
        for name, data in files.items():
            info = zipfile.ZipInfo(name, date_time=infos[name].date_time if name in infos else (2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            result.writestr(info, data)
    print(f"Wrote {out}: {defined} Dreadlands programs, {len(PATCHES)} patches. Pick it in Iris's shader pack screen.")


if __name__ == "__main__":
    main()
