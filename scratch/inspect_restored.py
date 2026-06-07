import os
from PIL import Image

dest_path = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\drawable\enemy_abyssal_knight.png"
if os.path.exists(dest_path):
    img = Image.open(dest_path).convert("RGBA")
    pixels = img.load()
    
    transparent_pixels = 0
    opaque_pixels = 0
    for y in range(img.height):
        for x in range(img.width):
            if pixels[x, y][3] == 0:
                transparent_pixels += 1
            else:
                opaque_pixels += 1
                
    pct_trans = (transparent_pixels / (img.width * img.height)) * 100
    print(f"File: {os.path.basename(dest_path)} | Size: {img.size} | Transparent: {pct_trans:.1f}% | Opaque: {opaque_pixels}")
else:
    print("Restored image not found")
