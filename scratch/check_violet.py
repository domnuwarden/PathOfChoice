import os
from PIL import Image

brain_dir = r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a"
orig_backup_path = os.path.join(brain_dir, "enemy_abyssal_knight_1779276212269.png")

if os.path.exists(orig_backup_path):
    img = Image.open(orig_backup_path).convert("RGBA")
    pixels = img.load()
    width, height = img.size
    
    # Check for violet aura pixels (R=160, G=0, B=255)
    violet_pixels = 0
    total_non_transparent = 0
    for y in range(height):
        for x in range(width):
            r, g, b, a = pixels[x, y]
            if a > 0:
                total_non_transparent += 1
                # Check for violet color typical of the elite glow (with some tolerance)
                if abs(r - 160) < 20 and g < 20 and abs(b - 255) < 20:
                    violet_pixels += 1
                    
    print(f"Total non-transparent pixels: {total_non_transparent}")
    print(f"Violet aura-like pixels: {violet_pixels} ({violet_pixels / total_non_transparent * 100:.2f}%)")
else:
    print("Backup not found")
