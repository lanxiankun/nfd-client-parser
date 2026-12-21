#!/usr/bin/env python3
"""Builds every app icon from docs/assets/nfd-client-logo.png (needs Pillow).

    python3 desktop/scripts/generate-icons.py

The logo's cloud mark (cloud, magnifier and download folder) sits above the
"网盘解析器" lettering; only the mark is used. Outputs, all committed:

  docs/assets/nfd-client-mark.png                  512 px transparent master
  desktop/src/main/resources/icons/nfd-client-*.png window icons and the sidebar logo
  desktop/packaging/nfd-client.{png,ico,icns}       jpackage --icon per OS
  android/app/src/main/res/mipmap-*/                launcher foreground + legacy icons
"""
import io
import math
import struct
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT / "docs/assets/nfd-client-logo.png"
# Rows 0..MARK_BOTTOM hold the mark; the lettering starts below a fully transparent gap.
MARK_BOTTOM = 440

LAVENDER_TOP = (255, 255, 255)
LAVENDER_BOTTOM = (236, 227, 255)


def load_mark():
    logo = Image.open(SOURCE).convert("RGBA")
    mark = logo.crop((0, 0, logo.width, MARK_BOTTOM))
    alpha = mark.getchannel("A").point(lambda a: 255 if a > 8 else 0)
    mark = mark.crop(alpha.getbbox())
    gap = logo.crop((0, MARK_BOTTOM - 4, logo.width, MARK_BOTTOM)).getchannel("A").getbbox()
    assert gap is None, "the lettering moved into the mark area"
    return mark


def reach(mark):
    """Distance from the mark's centre to its farthest visible pixel, in source pixels."""
    alpha = mark.getchannel("A").load()
    cx, cy = mark.width / 2, mark.height / 2
    far = 0.0
    for y in range(mark.height):
        for x in range(mark.width):
            if alpha[x, y] > 24:
                far = max(far, math.hypot(x + 0.5 - cx, y + 0.5 - cy))
    return far


def resized(image, scale):
    size = (max(1, round(image.width * scale)), max(1, round(image.height * scale)))
    # Resample premultiplied so the transparent edge does not pick up a dark fringe.
    return image.convert("RGBa").resize(size, Image.LANCZOS).convert("RGBA")


def place(mark, size, scale, background=None):
    canvas = background.copy() if background is not None else Image.new("RGBA", (size, size), (0, 0, 0, 0))
    scaled = resized(mark, scale)
    canvas.alpha_composite(scaled, ((size - scaled.width) // 2, (size - scaled.height) // 2))
    return canvas


def circle_safe(mark, size, radius_fraction):
    """Fits the mark inside a centred circle, so circular and squircle masks never clip it."""
    return place(mark, size, size * radius_fraction / reach(mark))


def box_fit(mark, size, margin):
    """Fills the square edge to edge minus margin; for tiny sizes where every pixel counts."""
    return place(mark, size, (size - 2 * margin) / max(mark.width, mark.height))


def desktop_icon(mark, size):
    return box_fit(mark, size, max(1, round(size * 0.04))) if size <= 32 else circle_safe(mark, size, 0.47)


def gradient_tile(size, shape):
    tile = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    fill = Image.new("RGBA", (size, size))
    draw = ImageDraw.Draw(fill)
    for y in range(size):
        t = y / max(1, size - 1)
        draw.line([(0, y), (size, y)], fill=tuple(round(a + (b - a) * t) for a, b in zip(LAVENDER_TOP, LAVENDER_BOTTOM)))
    # Draw the mask at 4x and shrink it for a smooth edge.
    mask = Image.new("L", (size * 4, size * 4), 0)
    if shape == "round":
        ImageDraw.Draw(mask).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
    else:
        ImageDraw.Draw(mask).rounded_rectangle((0, 0, size * 4 - 1, size * 4 - 1), radius=size * 4 * 0.22, fill=255)
    tile.paste(fill, (0, 0), mask.resize((size, size), Image.LANCZOS))
    return tile


def write_icns(path, images):
    """Apple icon file with PNG payloads (icp4..ic09), readable on every macOS jpackage supports."""
    types = {16: b"icp4", 32: b"icp5", 64: b"icp6", 128: b"ic07", 256: b"ic08", 512: b"ic09"}
    chunks = b""
    for size, ostype in types.items():
        data = io.BytesIO()
        images[size].save(data, "PNG", optimize=True)
        payload = data.getvalue()
        chunks += ostype + struct.pack(">I", len(payload) + 8) + payload
    path.write_bytes(b"icns" + struct.pack(">I", len(chunks) + 8) + chunks)


def save_png(image, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, "PNG", optimize=True)


def main():
    mark = load_mark()
    print(f"mark {mark.width}x{mark.height}, reach {reach(mark):.1f}px")

    save_png(circle_safe(mark, 512, 0.47), ROOT / "docs/assets/nfd-client-mark.png")

    sizes = [16, 20, 24, 32, 40, 48, 64, 128, 256, 512, 1024]
    icons = {size: desktop_icon(mark, size) for size in sizes}
    resources = ROOT / "desktop/src/main/resources/icons"
    for size in [16, 20, 24, 32, 40, 48, 64, 128, 256]:
        save_png(icons[size], resources / f"nfd-client-{size}.png")
    # Sidebar logo: no safety margin, the mark sits next to text rather than under a mask.
    save_png(box_fit(mark, 128, 2), resources / "nfd-client-mark-128.png")

    packaging = ROOT / "desktop/packaging"
    packaging.mkdir(parents=True, exist_ok=True)
    save_png(icons[512], packaging / "nfd-client.png")
    ico_sizes = [16, 20, 24, 32, 40, 48, 64, 128, 256]
    icons[256].save(packaging / "nfd-client.ico", format="ICO", sizes=[(s, s) for s in ico_sizes],
                    append_images=[icons[s] for s in ico_sizes if s != 256])
    write_icns(packaging / "nfd-client.icns", icons)

    # Adaptive icon: 108 dp layer, 72 dp visible, launcher masks stay outside a 66 dp circle.
    res = ROOT / "android/app/src/main/res"
    densities = {"mdpi": 1.0, "hdpi": 1.5, "xhdpi": 2.0, "xxhdpi": 3.0, "xxxhdpi": 4.0}
    for name, factor in densities.items():
        layer = round(108 * factor)
        save_png(circle_safe(mark, layer, 32 / 108), res / f"mipmap-{name}/ic_launcher_foreground.png")
        legacy = round(48 * factor)
        for shape, file in (("square", "ic_launcher.png"), ("round", "ic_launcher_round.png")):
            tile = gradient_tile(legacy, shape)
            scale = legacy * 0.43 / reach(mark)
            save_png(place(mark, legacy, scale, tile), res / f"mipmap-{name}/{file}")
    print("done")


if __name__ == "__main__":
    main()
