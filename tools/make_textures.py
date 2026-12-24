"""Regenerates the placeholder textures. Needs Pillow."""
import random
from PIL import Image, ImageDraw

base = "src/main/resources/assets/armorevolution/textures/"

def block(name, fill, extra):
    random.seed(name)
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            n = random.randint(-8, 8)
            im.putpixel((x, y), tuple(max(0, min(255, c + n)) for c in fill) + (255,))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 15, 15], outline=(35, 35, 42, 255))
    extra(d)
    im.save(base + "blocks/" + name + ".png")

def top(d):
    d.rectangle([3, 3, 12, 12], outline=(60, 60, 70, 255), fill=(120, 122, 130, 255))
    d.polygon([(8, 4), (11, 8), (8, 11), (5, 8)], fill=(80, 220, 215, 255))

def side(d):
    d.rectangle([0, 0, 15, 3], fill=(130, 132, 140, 255), outline=(35, 35, 42, 255))
    d.polygon([(5, 6), (10, 6), (10, 10), (8, 12), (7, 12), (5, 10)], fill=(80, 220, 215, 255))

block("armory_top", (90, 92, 100), top)
block("armory_side", (62, 52, 74), side)
block("armory_bottom", (28, 20, 44), lambda d: None)

gui = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
d = ImageDraw.Draw(gui)
d.rectangle([0, 0, 255, 233], fill=(198, 198, 198, 255), outline=(0, 0, 0, 255))
d.line([(1, 1), (254, 1)], fill=(255, 255, 255, 255))
d.line([(1, 1), (1, 232)], fill=(255, 255, 255, 255))
d.line([(254, 2), (254, 232)], fill=(85, 85, 85, 255))
d.line([(2, 232), (254, 232)], fill=(85, 85, 85, 255))

def slot(x, y, size=18):
    x, y = x - 1, y - 1
    d.rectangle([x, y, x + size - 1, y + size - 1], fill=(139, 139, 139, 255))
    d.line([(x, y), (x + size - 1, y)], fill=(55, 55, 55, 255))
    d.line([(x, y), (x, y + size - 1)], fill=(55, 55, 55, 255))
    d.line([(x + 1, y + size - 1), (x + size - 1, y + size - 1)], fill=(255, 255, 255, 255))
    d.line([(x + size - 1, y + 1), (x + size - 1, y + size - 1)], fill=(255, 255, 255, 255))

slot(17, 20)
slot(17, 46)
for i in range(9):
    slot(60 + i % 3 * 18, 17 + i // 3 * 18)
slot(215, 31, 26)  # output frame around the slot at (219, 35)
for row in range(3):
    for col in range(9):
        slot(48 + col * 18, 153 + row * 18)
for col in range(9):
    slot(48 + col * 18, 211)
gui.save(base + "gui/armory.png")
