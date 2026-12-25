#!/usr/bin/env python3
import json, os, sys
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets", "waifucraft")
W, H = 64, 192

MAIN_UV = [0, 0]
ACC_UV = [0, 32]
SEC_UV = [0, 64]
HAIR_UV = [0, 96]
SKIN_UV = [0, 128]

CHARS = [
    dict(id="morgana", name="Morgana", skin="#f3c9bf", hair="#171019", hair2="#2a1e33",
         main="#171019", acc="#6b3fa0", sec="#241a2b", eye="#b98cf0", egg=("#2a1b36", "#6b3fa0"), hat=True),
    dict(id="sakura", name="Sakura", skin="#f6cfc6", hair="#3a2420", hair2="#4d3129",
         main="#f7f4f6", acc="#e78cb4", sec="#f2d5e1", eye="#d2648f", egg=("#f2d5e1", "#e78cb4"), hat=False),
    dict(id="noire", name="Noire", skin="#f2c6bc", hair="#131318", hair2="#24242c",
         main="#14141a", acc="#e9e9e9", sec="#2a2a32", eye="#7fb4e8", egg=("#14141a", "#e9e9e9"), hat=False),
    dict(id="vesper", name="Vesper", skin="#f2c6bc", hair="#4a2a6b", hair2="#5d3782",
         main="#14141a", acc="#9a6bd6", sec="#2c1a3d", eye="#a878e0", egg=("#2c1a3d", "#9a6bd6"), hat=False),
    dict(id="aurelia", name="Aurelia", skin="#f3c9bf", hair="#3b2a22", hair2="#4e382d",
         main="#14141a", acc="#c9a227", sec="#241c17", eye="#c9a227", egg=("#241c17", "#c9a227"), hat=False),
    dict(id="momo", name="Momo", skin="#f8d3ca", hair="#f0a6c0", hair2="#f7c3d6",
         main="#f7f4f6", acc="#ee9abb", sec="#f6c6d8", eye="#e2739a", egg=("#f6c6d8", "#ee9abb"), hat=False),
    dict(id="seraphina", name="Seraphina", skin="#f2c6bc", hair="#dcd8e8", hair2="#eeebf5",
         main="#14141a", acc="#e9e9e9", sec="#2a2a32", eye="#a878e0", egg=("#d9d5e4", "#1a1a20"), hat=False),
    dict(id="carmine", name="Carmine", skin="#f2c6bc", hair="#16161a", hair2="#26262c",
         main="#14141a", acc="#b01f2e", sec="#2a1016", eye="#d94a56", egg=("#16161a", "#b01f2e"), hat=False),
    dict(id="nova", name="Nova", skin="#f2c6bc", hair="#b026d6", hair2="#c95cf0",
         main="#1a1020", acc="#b026d6", sec="#2a0b33", eye="#7fb4e8", egg=("#2a0b33", "#b026d6"), hat=False),
]

# bones que as animacoes referenciam e que precisam existir em todo geo
ANIM_BONES = {
    "hips", "waist", "chest", "head", "legL", "legR", "calfL", "calfR",
    "armL", "armR", "forearmL", "forearmR", "breastL", "breastR",
    "hair_back", "hair_sideL", "hair_sideR",
}

# bones que o WaifuRenderer esconde/mostra por estado
STATE_BONES = {"outfit_skirt", "outfit_top", "outfit_sockL", "outfit_sockR",
               "outfit_armL", "outfit_armR", "bikini_top", "bikini_bottom", "nude_pussy"}

REQUIRED = []  # preenchido durante a geracao


def C(o, s, uv):
    return {"origin": o, "size": s, "uv": uv}


def B(name, pivot, cubes=None, children=None):
    d = {"name": name, "pivot": pivot}
    if cubes:
        d["cubes"] = cubes
    if children:
        d["children"] = children
    return d


def build_geo(c):
    legs = []
    for side, sgn in (("L", -1), ("R", 1)):
        px = -3 if sgn < 0 else 3
        ox = -5.5 if sgn < 0 else 0.5
        legs.append(B("leg" + side, [px, 14, 0], [C([ox, 7, -3.5], [5, 7, 7], SKIN_UV)], [
            B("calf" + side, [px, 7.5, 0], [
                C([ox + 0.25, 1.5, -3], [4.5, 6, 6], SKIN_UV),
                C([ox + 0.25, 0, -4], [4.5, 1.5, 7], SKIN_UV),
            ], [
                B("outfit_sock" + side, [px, 7, 0], [
                    C([ox + 0.1, 1.8, -3.2], [4.7, 5, 6.4], MAIN_UV),
                    C([ox + 0.1, 6.2, -3.2], [4.7, 1, 6.4], ACC_UV),
                ]),
            ]),
        ]))

    arms = []
    for side, sgn in (("L", -1), ("R", 1)):
        px = -5.5 if sgn < 0 else 5.5
        ox = -8.5 if sgn < 0 else 5.5
        arms.append(B("arm" + side, [px, 24, 0], [C([ox, 16, -2.5], [3, 8, 5], SKIN_UV)], [
            B("forearm" + side, [px, 16, 0], [
                C([ox + 0.25, 9, -2], [2.5, 7, 4], SKIN_UV),
                C([ox + 0.25, 7, -2], [2.5, 2, 4], SKIN_UV),
            ], [
                B("outfit_arm" + side, [px, 16, 0], [
                    C([ox + 0.1, 9.5, -2.2], [2.9, 6, 4.4], MAIN_UV),
                    C([ox + 0.1, 14.5, -2.2], [2.9, 1, 4.4], ACC_UV),
                ]),
            ]),
        ]))

    hair = [
        B("hair_top", [0, 25, 0], [C([-4.6, 30.5, -4.6], [9.2, 2.5, 9.2], HAIR_UV)]),
        B("hair_front", [0, 25, 0], [C([-4.6, 27, 3.4], [9.2, 5, 1.4], HAIR_UV)]),
        B("hair_sideL", [-4, 25, 0], [C([-5.6, 12, -3.5], [1.6, 18, 7], HAIR_UV)]),
        B("hair_sideR", [4, 25, 0], [C([4.0, 12, -3.5], [1.6, 18, 7], HAIR_UV)]),
        B("hair_back", [0, 25, 0], [C([-4.6, 10, -6.6], [9.2, 20, 1.8], HAIR_UV)]),
    ]

    acc = []
    if c["hat"]:
        acc += [
            B("acc_hat", [0, 32, 0], [
                C([-7, 31.2, -7], [14, 0.9, 14], MAIN_UV),
                C([-4, 31.8, -4], [8, 3, 8], MAIN_UV),
                C([-3, 31.9, -3], [6, 0.7, 6], ACC_UV),
                C([-2.6, 34.2, -2.6], [5.2, 1.6, 5.2], MAIN_UV),
                C([-1.8, 35.4, -1.8], [3.6, 1.2, 3.6], MAIN_UV),
                C([2.2, 31.4, 5.4], [2.4, 2.4, 2.4], ACC_UV),
            ]),
        ]
    else:
        acc.append(B("acc_bow", [3.5, 30, 3], [
            C([2.2, 29.4, 3.4], [2.6, 2.6, 1.2], ACC_UV),
            C([1.2, 30.2, 3.6], [1.2, 1.2, 0.9], ACC_UV),
            C([4.6, 30.2, 3.6], [1.2, 1.2, 0.9], ACC_UV),
        ]))
        acc.append(B("acc_clip", [-4, 29, 3], [C([-4.6, 28.4, 3.6], [1.4, 1.4, 0.9], ACC_UV)]))

    acc.append(B("acc_choker", [0, 25.4, 0], [C([-1.8, 25.2, -1.8], [3.6, 0.8, 3.6], ACC_UV)]))
    acc.append(B("acc_belt", [0, 17, 0], [C([-6.1, 16.4, -4.1], [12.2, 1, 8.2], ACC_UV)]))

    hips = B("hips", [0, 16, 0], [
        C([-6, 13, -4], [12, 5, 8], SKIN_UV),
        C([-5, 13, -7], [10, 5, 3], SKIN_UV),
    ], [
        B("nude_pussy", [0, 14, 0], [C([-2, 13.5, 3.6], [4, 2.2, 1], [30, 130])]),
        B("bikini_bottom", [0, 15, 0], [
            C([-5.5, 13.4, 3.4], [11, 2.6, 1], ACC_UV),
            C([-5.6, 15.6, -4.4], [11.2, 0.9, 8.8], ACC_UV),
        ]),
        B("outfit_skirt", [0, 15, 0], [
            C([-7, 10.5, -4.5], [14, 4.5, 9], MAIN_UV),
            C([-7, 10.5, -4.5], [14, 1, 9], ACC_UV),
        ]),
    ] + legs)

    chest = B("chest", [0, 21, 0], [
        C([-5.5, 21, -4], [11, 4, 8], SKIN_UV),
    ], [
        B("breastL", [-2.5, 22, 3], [C([-4.5, 20.5, 4], [4, 3.5, 3], SKIN_UV)]),
        B("breastR", [2.5, 22, 3], [C([0.5, 20.5, 4], [4, 3.5, 3], SKIN_UV)]),
        B("bikini_top", [0, 22, 0], [C([-5.6, 20.6, 4.1], [11.2, 3.4, 1], ACC_UV)]),
        B("outfit_top", [0, 22, 0], [
            C([-6, 20.4, -4.6], [12, 4.4, 9.6], MAIN_UV),
            C([-6, 20.4, -4.6], [12, 1, 9.6], ACC_UV),
        ]),
    ] + arms)

    head = B("head", [0, 25, 0], [C([-4, 24, -4], [8, 8, 8], [32, 88])], hair + acc)

    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": "geometry.waifu_" + c["id"],
                "texture_width": W,
                "texture_height": H,
                "visible_bounds_width": 3,
                "visible_bounds_height": 4,
                "visible_bounds_offset": [0, 1.5, 0],
            },
            "bones": [B("root", [0, 0, 0], None, [
                hips,
                B("waist", [0, 18, 0], [C([-4, 18, -3.5], [8, 3, 7], SKIN_UV)], [chest]),
                B("neck", [0, 24.5, 0], [C([-1.5, 24.5, -1.5], [3, 1.5, 3], SKIN_UV)], [head]),
            ])],
        }],
    }


ANIMS = {
    "format_version": "1.8.0",
    "animations": {
        "animation.waifu.idle": {
            "loop": True,
            "animation_length": 4.0,
            "bones": {
                "hips": {"rotation": {"0.0": [0, 0, -1.6], "2.0": [0, 0, 1.6], "4.0": [0, 0, -1.6]},
                         "position": {"0.0": [0, 0, 0], "2.0": [0, 0.25, 0], "4.0": [0, 0, 0]}},
                "waist": {"rotation": {"0.0": [0, 0, 1.2], "2.0": [0, 0, -1.2], "4.0": [0, 0, 1.2]}},
                "chest": {"rotation": {"0.0": [1.5, 0, 0], "2.0": [0, 0, 0], "4.0": [1.5, 0, 0]}},
                "head": {"rotation": {"0.0": [0, -4, 1], "2.0": [1, 4, -1], "4.0": [0, -4, 1]}},
                "armL": {"rotation": {"0.0": [0, 0, -3], "2.0": [0, 0, -6], "4.0": [0, 0, -3]}},
                "armR": {"rotation": {"0.0": [0, 0, 6], "2.0": [0, 0, 3], "4.0": [0, 0, 6]}},
                "breastL": {"position": {"0.0": [0, 0, 0], "2.0": [0, 0.12, 0], "4.0": [0, 0, 0]}},
                "breastR": {"position": {"0.0": [0, 0.12, 0], "2.0": [0, 0, 0], "4.0": [0, 0.12, 0]}},
            },
        },
        "animation.waifu.walk": {
            "loop": True,
            "animation_length": 1.0,
            "bones": {
                "hips": {"rotation": {"0.0": [0, 9, -4], "0.5": [0, -9, 4], "1.0": [0, 9, -4]},
                         "position": {"0.0": [0, 0.4, 0], "0.25": [0, 0, 0], "0.5": [0, 0.4, 0],
                                      "0.75": [0, 0, 0], "1.0": [0, 0.4, 0]}},
                "waist": {"rotation": {"0.0": [0, -5, 2], "0.5": [0, 5, -2], "1.0": [0, -5, 2]}},
                "chest": {"rotation": {"0.0": [3, -4, 0], "0.5": [3, 4, 0], "1.0": [3, -4, 0]},
                          "position": {"0.0": [0, 0.2, 0], "0.5": [0, 0, 0], "1.0": [0, 0.2, 0]}},
                "head": {"rotation": {"0.0": [0, 5, -2], "0.5": [0, -5, 2], "1.0": [0, 5, -2]}},
                "legL": {"rotation": {"0.0": [-26, 0, 0], "0.5": [22, 0, 0], "1.0": [-26, 0, 0]}},
                "legR": {"rotation": {"0.0": [22, 0, 0], "0.5": [-26, 0, 0], "1.0": [22, 0, 0]}},
                "calfL": {"rotation": {"0.0": [16, 0, 0], "0.5": [4, 0, 0], "1.0": [16, 0, 0]}},
                "calfR": {"rotation": {"0.0": [4, 0, 0], "0.5": [16, 0, 0], "1.0": [4, 0, 0]}},
                "armL": {"rotation": {"0.0": [18, 0, -5], "0.5": [-18, 0, -8], "1.0": [18, 0, -5]}},
                "armR": {"rotation": {"0.0": [-18, 0, 8], "0.5": [18, 0, 5], "1.0": [-18, 0, 8]}},
                "forearmL": {"rotation": {"0.0": [-12, 0, 0], "0.5": [-4, 0, 0], "1.0": [-12, 0, 0]}},
                "forearmR": {"rotation": {"0.0": [-4, 0, 0], "0.5": [-12, 0, 0], "1.0": [-4, 0, 0]}},
                "breastL": {"position": {"0.0": [0, 0, 0], "0.25": [0, -0.35, 0], "0.5": [0, 0, 0],
                                         "0.75": [0, -0.35, 0], "1.0": [0, 0, 0]}},
                "breastR": {"position": {"0.0": [0, -0.35, 0], "0.25": [0, 0, 0], "0.5": [0, -0.35, 0],
                                         "0.75": [0, 0, 0], "1.0": [0, -0.35, 0]}},
                "hair_back": {"rotation": {"0.0": [4, 0, -3], "0.5": [4, 0, 3], "1.0": [4, 0, -3]}},
                "hair_sideL": {"rotation": {"0.0": [0, 0, 3], "0.5": [0, 0, -3], "1.0": [0, 0, 3]}},
                "hair_sideR": {"rotation": {"0.0": [0, 0, -3], "0.5": [0, 0, 3], "1.0": [0, 0, -3]}},
            },
        },
    },
}


def shade(hex_color, factor):
    h = hex_color.lstrip("#")
    r, g, b = int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16)
    r = max(0, min(255, int(r * factor)))
    g = max(0, min(255, int(g * factor)))
    b = max(0, min(255, int(b * factor)))
    return (r, g, b, 255)


def make_texture(c):
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    d.rectangle([0, 0, W, 32], fill=c["main"])
    d.rectangle([0, 32, W, 64], fill=c["acc"])
    d.rectangle([0, 64, W, 96], fill=c["sec"])

    for x in range(0, 40, 4):
        d.line([(x, 96), (x, 128)], fill=shade(c["hair"], 1.25))

    d.rectangle([0, 128, W, H], fill=c["skin"])

    for y in range(64, 96, 4):
        d.line([(0, y), (W, y)], fill=shade(c["sec"], 1.2))

    # rosto na face frontal do cubo da cabeca (uv 0,128 -> frente em 8,136)
    fx, fy = 8, 136
    d.rectangle([fx, fy, fx + 7, fy + 7], fill=c["skin"])
    eye = c["eye"]
    for ex in (fx + 1, fx + 5):
        d.rectangle([ex, fy + 2, ex + 1, fy + 3], fill="#14141a")
        d.point((ex, fy + 3), fill=eye)
        d.point((ex + 1, fy + 3), fill=eye)
    d.line([(fx + 2, fy + 4), (fx + 3, fy + 5)], fill="#d99a94")
    d.line([(fx + 4, fy + 5), (fx + 5, fy + 4)], fill="#d99a94")
    d.point((fx + 3, fy + 6), fill="#a85a5a")
    d.point((fx + 4, fy + 6), fill="#a85a5a")
    d.point((fx + 1, fy + 5), fill=shade(c["skin"], 0.93))
    d.point((fx + 6, fy + 5), fill=shade(c["skin"], 0.93))

    px, py = 20, 160
    d.rectangle([px + 1, py + 1, px + 4, py + 2], fill=shade(c["skin"], 0.88))
    d.line([(px + 2, py + 1), (px + 2, py + 2)], fill="#8d5a55")

    return img


def make_bottle(color):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([6, 1, 9, 3], fill=(190, 190, 200, 255))
    d.rectangle([5, 3, 10, 6], fill=(230, 230, 235, 255))
    d.rectangle([4, 6, 11, 14], fill=color)
    d.rectangle([4, 6, 11, 7], fill=(255, 255, 255, 120))
    return img


def make_penis_tex():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 7], fill=(226, 168, 158, 255))
    d.rectangle([0, 8, 15, 15], fill=(214, 152, 142, 255))
    d.rectangle([0, 0, 15, 1], fill=(198, 130, 124, 255))
    return img


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")
    REQUIRED.append(path)


def write_png(path, img):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path, optimize=True)
    REQUIRED.append(path)


def geo_bone_names(geo):
    nomes = set()

    def anda(bones):
        for b in bones:
            nomes.add(b["name"])
            anda(b.get("children", []))

    for g in geo["minecraft:geometry"]:
        anda(g["bones"])
    return nomes


def validar():
    erros = []

    for path in REQUIRED:
        if not os.path.isfile(path):
            erros.append(f"nao gerado: {path}")
            continue
        if os.path.getsize(path) == 0:
            erros.append(f"arquivo vazio: {path}")
            continue
        if path.endswith(".json"):
            try:
                with open(path, encoding="utf-8") as f:
                    json.load(f)
            except json.JSONDecodeError as e:
                erros.append(f"json invalido em {path}: {e}")

    for c in CHARS:
        geo_path = os.path.join(ASSETS, "geo", "entity", c["id"] + ".geo.json")
        tex_path = os.path.join(ASSETS, "textures", "entity", c["id"] + ".png")

        if os.path.isfile(geo_path):
            with open(geo_path, encoding="utf-8") as f:
                bones = geo_bone_names(json.load(f))
            faltando = (ANIM_BONES | STATE_BONES) - bones
            if faltando:
                erros.append(f"{c['id']}: bones ausentes {sorted(faltando)}")

        if os.path.isfile(tex_path):
            with Image.open(tex_path) as img:
                if img.size != (W, H):
                    erros.append(f"{c['id']}: textura {img.size}, esperado {(W, H)}")
                if img.convert("RGBA").getbbox() is None:
                    erros.append(f"{c['id']}: textura totalmente transparente")

    for path in REQUIRED:
        if not path.startswith(ASSETS):
            erros.append(f"asset fora de {ASSETS}: {path}")

    return erros


def main():
    os.makedirs(ASSETS, exist_ok=True)
    REQUIRED.clear()

    write_json(os.path.join(ASSETS, "animations", "entity", "waifu.animation.json"), ANIMS)

    for c in CHARS:
        write_json(os.path.join(ASSETS, "geo", "entity", c["id"] + ".geo.json"), build_geo(c))
        write_png(os.path.join(ASSETS, "textures", "entity", c["id"] + ".png"), make_texture(c))
        write_json(os.path.join(ASSETS, "models", "item", "egg_" + c["id"] + ".json"),
                   {"parent": "item/template_spawn_egg"})

    write_png(os.path.join(ASSETS, "textures", "entity", "penis.png"), make_penis_tex())
    write_png(os.path.join(ASSETS, "textures", "item", "penis_plus.png"), make_bottle((214, 96, 120, 255)))
    write_png(os.path.join(ASSETS, "textures", "item", "penis_plus_plus.png"), make_bottle((150, 70, 200, 255)))

    for item in ("penis_plus", "penis_plus_plus"):
        write_json(os.path.join(ASSETS, "models", "item", item + ".json"),
                   {"parent": "item/generated", "textures": {"layer0": "waifucraft:item/" + item}})

    en, pt = {}, {}
    en["itemGroup.waifucraft.main"] = "WaifuCraft"
    pt["itemGroup.waifucraft.main"] = "WaifuCraft"
    en["item.waifucraft.penis_plus"] = "Growth Potion"
    en["item.waifucraft.penis_plus_plus"] = "Growth Potion ++"
    pt["item.waifucraft.penis_plus"] = "Poção de Crescimento"
    pt["item.waifucraft.penis_plus_plus"] = "Poção de Crescimento ++"

    for c in CHARS:
        key = "entity.waifucraft." + c["id"]
        en[key] = c["name"]
        pt[key] = c["name"]
        ek = "item.waifucraft.egg_" + c["id"]
        en[ek] = c["name"] + " Spawn Egg"
        pt[ek] = "Ovo de " + c["name"]

    write_json(os.path.join(ASSETS, "lang", "en_us.json"), en)
    write_json(os.path.join(ASSETS, "lang", "pt_br.json"), pt)

    erros = validar()
    if erros:
        print(f"\n{len(erros)} problema(s):")
        for e in erros:
            print("  -", e)
        sys.exit(1)

    print(f"assets gerados e validados: {len(REQUIRED)} arquivos em {ASSETS}")


if __name__ == "__main__":
    main()
