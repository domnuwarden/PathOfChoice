import os
from PIL import Image

brain_dir = r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a"

for f in os.listdir(brain_dir):
    if f.endswith(".png") and "abyssal" in f:
        path = os.path.join(brain_dir, f)
        img = Image.open(path)
        img_rgba = img.convert("RGBA")
        px = img_rgba.getpixel((0, 0))
        print(f"File: {f} | Top-left pixel: {px}")
