import os
from PIL import Image, ImageDraw

brain_dir = r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a"

def dry_run_process(filename, bg_color_check):
    path = os.path.join(brain_dir, filename)
    if not os.path.exists(path):
        print(f"File {filename} not found")
        return
        
    img = Image.open(path).convert("RGBA")
    width, height = img.size
    
    # Floodfill from the corners
    corners = [(0, 0), (width - 1, 0), (0, height - 1), (width - 1, height - 1)]
    for corner in corners:
        color = img.getpixel(corner)
        if color[3] > 0:
            if bg_color_check(color):
                ImageDraw.floodfill(img, corner, (0, 0, 0, 0), thresh=45)
                
    # Check bbox
    bbox = img.getbbox()
    if bbox:
        left, top, right, bottom = bbox
        w = right - left
        h = bottom - top
        
        # Calculate transparent pixel %
        transparent_pixels = 0
        pixels = img.load()
        for y in range(height):
            for x in range(width):
                if pixels[x, y][3] == 0:
                    transparent_pixels += 1
        pct = (transparent_pixels / (width * height)) * 100
        print(f"File: {filename} | Cropped dimensions: {w}x{h} | Transparent: {pct:.1f}%")
    else:
        print(f"File: {filename} | No bounding box found (fully transparent)")

print("Dry-running backup 2 (June 5, white background, raw knight):")
dry_run_process("enemy_abyssal_knight_raw_1780669294311.png", lambda c: c[0] > 230 and c[1] > 230 and c[2] > 230)

print("\nDry-running boss overlord (June 5, white background, raw overlord):")
dry_run_process("abyssal_overlord_raw_1780669387817.png", lambda c: c[0] > 230 and c[1] > 230 and c[2] > 230)
