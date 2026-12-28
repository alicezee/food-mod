#!/usr/bin/env python3
"""Generate placeholder 16x16 PNG textures and short OGG machine sounds."""
import os
import struct
import subprocess
import zlib
from pathlib import Path

ROOT = Path("/workspace/src/main/resources/assets/foodmod")
ITEM = ROOT / "textures/item"
BLOCK = ROOT / "textures/block"


def chunk(tag: bytes, data: bytes) -> bytes:
    return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)


def write_png(path: Path, pixels):
    raw = b""
    for y in range(16):
        raw += b"\x00"
        for x in range(16):
            raw += bytes(pixels[y][x])
    ihdr = struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def blank(color=(0, 0, 0, 0)):
    return [[color for _ in range(16)] for _ in range(16)]


def fill_rect(px, x0, y0, x1, y1, color):
    for y in range(y0, y1):
        for x in range(x0, x1):
            if 0 <= x < 16 and 0 <= y < 16:
                px[y][x] = color


def icon(bg, accent, shape="blob"):
    px = blank()
    fill_rect(px, 3, 3, 13, 13, bg)
    fill_rect(px, 4, 4, 12, 12, accent)
    if shape == "bottle":
        px = blank()
        fill_rect(px, 6, 2, 10, 5, (220, 230, 235, 255))
        fill_rect(px, 5, 5, 11, 14, accent)
        fill_rect(px, 6, 6, 10, 13, bg)
    elif shape == "leaf":
        px = blank()
        fill_rect(px, 4, 3, 12, 13, accent)
        fill_rect(px, 7, 2, 9, 14, bg)
    elif shape == "seed":
        px = blank()
        fill_rect(px, 6, 5, 10, 12, accent)
    elif shape == "machine":
        px = blank(bg)
        fill_rect(px, 2, 2, 14, 14, accent)
        fill_rect(px, 4, 4, 12, 8, bg)
    return px


ITEMS = {
    "flour": ((245, 236, 214, 255), (232, 214, 170, 255), "blob"),
    "butter": ((248, 220, 96, 255), (236, 196, 64, 255), "blob"),
    "cheese": ((242, 196, 64, 255), (220, 164, 40, 255), "blob"),
    "salt": ((240, 240, 245, 255), (210, 214, 220, 255), "blob"),
    "black_pepper": ((60, 50, 45, 255), (90, 70, 55, 255), "blob"),
    "cinnamon": ((150, 84, 42, 255), (120, 64, 32, 255), "blob"),
    "cinnamon_bark": ((130, 78, 40, 255), (100, 58, 28, 255), "blob"),
    "oil": ((230, 196, 64, 255), (210, 170, 40, 255), "bottle"),
    "rice": ((245, 245, 235, 255), (230, 230, 210, 255), "blob"),
    "rice_panicle": ((210, 190, 90, 255), (180, 160, 70, 255), "leaf"),
    "coffee_beans": ((92, 54, 32, 255), (70, 40, 24, 255), "seed"),
    "roasted_coffee_beans": ((62, 36, 22, 255), (40, 24, 16, 255), "seed"),
    "ground_coffee": ((78, 48, 30, 255), (54, 32, 20, 255), "blob"),
    "roasted_cocoa": ((96, 58, 36, 255), (72, 42, 26, 255), "seed"),
    "tea_leaves": ((70, 130, 70, 255), (46, 100, 50, 255), "leaf"),
    "dried_tea": ((90, 110, 50, 255), (70, 86, 36, 255), "leaf"),
    "matcha_powder": ((120, 170, 70, 255), (90, 140, 50, 255), "blob"),
    "dried_garlic": ((230, 220, 190, 255), (200, 190, 160, 255), "blob"),
    "garlic_powder": ((236, 228, 200, 255), (214, 204, 170, 255), "blob"),
    "chili_flakes": ((190, 40, 36, 255), (150, 28, 24, 255), "blob"),
    "peppercorn": ((50, 42, 38, 255), (80, 64, 52, 255), "seed"),
    "ice_cubes": ((190, 230, 245, 255), (150, 210, 235, 255), "blob"),
    "co2_cartridge": ((160, 168, 176, 255), (110, 118, 128, 255), "bottle"),
    "charcoal_filter_cartridge": ((70, 70, 74, 255), (40, 40, 44, 255), "blob"),
    "lemon": ((240, 220, 70, 255), (220, 196, 40, 255), "blob"),
    "vanilla_pod": ((90, 60, 36, 255), (70, 44, 26, 255), "leaf"),
    "jalapeno": ((70, 150, 50, 255), (46, 120, 36, 255), "blob"),
    "orange": ((240, 150, 40, 255), (220, 120, 24, 255), "blob"),
    "tomato": ((210, 50, 42, 255), (180, 32, 28, 255), "blob"),
    "lettuce": ((90, 170, 70, 255), (60, 140, 50, 255), "leaf"),
    "garlic": ((236, 230, 214, 255), (210, 200, 180, 255), "blob"),
    "onion": ((214, 170, 90, 255), (186, 140, 64, 255), "blob"),
    "soybeans": ((196, 186, 90, 255), (170, 160, 70, 255), "seed"),
    "strawberry": ((210, 40, 60, 255), (180, 24, 44, 255), "blob"),
    "mint": ((80, 170, 110, 255), (50, 140, 86, 255), "leaf"),
    "basil": ((60, 140, 60, 255), (40, 110, 44, 255), "leaf"),
    "oats": ((214, 190, 120, 255), (186, 160, 90, 255), "blob"),
    "jalapeno_seeds": ((90, 140, 50, 255), (70, 110, 36, 255), "seed"),
    "coffee_seeds": ((110, 70, 40, 255), (86, 52, 30, 255), "seed"),
    "tomato_seeds": ((200, 80, 60, 255), (170, 50, 40, 255), "seed"),
    "lettuce_seeds": ((120, 160, 70, 255), (90, 130, 50, 255), "seed"),
    "garlic_clove": ((230, 224, 206, 255), (200, 192, 170, 255), "seed"),
    "onion_seeds": ((180, 140, 70, 255), (150, 110, 50, 255), "seed"),
    "soybean_seeds": ((180, 170, 80, 255), (150, 140, 60, 255), "seed"),
    "oat_seeds": ((200, 176, 110, 255), (170, 146, 86, 255), "seed"),
    "rice_seeds": ((210, 200, 140, 255), (180, 170, 110, 255), "seed"),
    "basil_seeds": ((70, 130, 60, 255), (50, 100, 44, 255), "seed"),
    "peppercorn_bush": ((60, 90, 40, 255), (40, 70, 30, 255), "leaf"),
    "dirty_water_bottle": ((90, 130, 70, 255), (70, 110, 50, 255), "bottle"),
    "clean_water_bottle": ((90, 160, 220, 255), (60, 130, 200, 255), "bottle"),
    "carbonated_water": ((140, 200, 230, 255), (100, 170, 210, 255), "bottle"),
    "buttermilk_bottle": ((240, 236, 210, 255), (220, 214, 180, 255), "bottle"),
    "sea_water_bucket": ((50, 90, 140, 255), (40, 70, 120, 255), "bottle"),
    "dirty_water_bucket": ((80, 110, 60, 255), (60, 90, 46, 255), "bottle"),
    "clean_water_bucket": ((70, 140, 200, 255), (50, 110, 170, 255), "bottle"),
    "allergy_relief": ((180, 90, 200, 255), (140, 60, 170, 255), "bottle"),
    "allergen_potion": ((200, 70, 70, 255), (160, 40, 40, 255), "bottle"),
    "allergen_splash": ((200, 90, 70, 255), (160, 50, 40, 255), "bottle"),
    "allergen_lingering": ((180, 70, 110, 255), (140, 40, 80, 255), "bottle"),
    "lemon_sapling": ((70, 140, 50, 255), (50, 110, 36, 255), "leaf"),
    "orange_sapling": ((80, 140, 50, 255), (60, 110, 36, 255), "leaf"),
    "cinnamon_sapling": ((90, 120, 50, 255), (70, 90, 36, 255), "leaf"),
    "wild_pepper_bush": ((60, 120, 40, 255), (40, 90, 30, 255), "leaf"),
    "tea_bush": ((50, 120, 60, 255), (36, 90, 44, 255), "leaf"),
    "strawberry_bush": ((70, 130, 50, 255), (50, 100, 36, 255), "leaf"),
    "mint_plant": ((70, 160, 100, 255), (46, 130, 80, 255), "leaf"),
    "vanilla_orchid": ((220, 210, 160, 255), (190, 170, 90, 255), "leaf"),
}

BLOCKS = {
    "water_filter": ((150, 154, 160, 255), (110, 150, 180, 255)),
    "sand_gravel_column": ((170, 160, 130, 255), (140, 130, 100, 255)),
    "purifier_tank": ((140, 150, 160, 255), (90, 140, 180, 255)),
    "millstone": ((130, 130, 134, 255), (100, 100, 104, 255)),
    "coffee_grinder": ((120, 84, 50, 255), (90, 60, 36, 255)),
    "roaster": ((90, 90, 96, 255), (60, 60, 66, 255)),
    "salt_evaporator": ((180, 110, 70, 255), (150, 86, 50, 255)),
    "carbonator": ((150, 110, 70, 255), (90, 140, 170, 255)),
    "butter_churn": ((150, 110, 64, 255), (120, 84, 46, 255)),
    "cheese_press": ((140, 100, 60, 255), (110, 76, 44, 255)),
    "drying_rack": ((160, 120, 70, 255), (130, 96, 54, 255)),
    "ice_box": ((170, 190, 210, 255), (120, 150, 180, 255)),
    "lemon_log": ((170, 140, 70, 255), (140, 110, 50, 255)),
    "orange_log": ((160, 110, 50, 255), (130, 86, 36, 255)),
    "cinnamon_log": ((130, 78, 42, 255), (100, 58, 30, 255)),
    "lemon_leaves": ((90, 150, 50, 255), (70, 120, 36, 255)),
    "orange_leaves": ((80, 140, 46, 255), (60, 110, 34, 255)),
    "cinnamon_leaves": ((70, 120, 50, 255), (50, 96, 36, 255)),
    "lemon_sapling": ((80, 150, 50, 255), (60, 120, 36, 255)),
    "orange_sapling": ((86, 146, 48, 255), (64, 116, 34, 255)),
    "cinnamon_sapling": ((90, 120, 50, 255), (70, 96, 36, 255)),
    "mint_plant": ((70, 160, 100, 255), (46, 130, 80, 255)),
    "vanilla_orchid": ((220, 210, 160, 255), (190, 170, 90, 255)),
}

CROPS = [
    "jalapeno_crop", "coffee_crop", "tomato_crop", "lettuce_crop", "garlic_crop",
    "onion_crop", "soybean_crop", "oat_crop", "rice_crop", "basil_crop",
]
BUSHES = ["wild_pepper_bush", "peppercorn_bush", "tea_bush", "strawberry_bush"]


def main():
    for name, (bg, accent, shape) in ITEMS.items():
        write_png(ITEM / f"{name}.png", icon(bg, accent, shape))
    for name, (bg, accent) in BLOCKS.items():
        write_png(BLOCK / f"{name}.png", icon(bg, accent, "machine" if "log" not in name and "leaves" not in name and "sapling" not in name and "plant" not in name and "orchid" not in name else "leaf"))
    for crop in CROPS:
        for stage in range(4):
            green = 70 + stage * 20
            write_png(BLOCK / f"{crop}_stage{stage}.png", icon((40, green, 30, 255), (30, green + 20, 24, 255), "leaf"))
    for bush in BUSHES:
        for stage in range(4):
            write_png(BLOCK / f"{bush}_stage{stage}.png", icon((40, 90 + stage * 15, 30, 255), (180, 40 + stage * 20, 40, 255) if stage == 3 else (30, 80, 24, 255), "leaf"))

    sounds = ROOT / "sounds"
    sounds.mkdir(parents=True, exist_ok=True)
    for name, freq in [("machine_work", 220), ("machine_finish", 520), ("machine_insert", 340)]:
        wav = sounds / f"{name}.wav"
        ogg = sounds / f"{name}.ogg"
        subprocess.check_call(["ffmpeg", "-y", "-f", "lavfi", "-i", f"sine=frequency={freq}:duration=0.25", str(wav)], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        subprocess.check_call(["ffmpeg", "-y", "-i", str(wav), str(ogg)], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        wav.unlink()
    (ROOT / "sounds.json").write_text(
        """{
  "machine_work": {"sounds": ["foodmod:machine_work"]},
  "machine_finish": {"sounds": ["foodmod:machine_finish"]},
  "machine_insert": {"sounds": ["foodmod:machine_insert"]}
}
"""
    )
    print("generated assets")


if __name__ == "__main__":
    main()
