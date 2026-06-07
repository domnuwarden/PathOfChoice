import os
from PIL import Image, ImageDraw

def restore_knight():
    raw_path = r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a\enemy_abyssal_knight_raw_1780669294311.png"
    dest_path = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\drawable\enemy_abyssal_knight.png"
    
    if not os.path.exists(raw_path):
        print("Raw image not found")
        return
        
    print(f"Loading raw image: {raw_path}")
    img = Image.open(raw_path).convert("RGBA")
    width, height = img.size
    
    # Floodfill from the corners to clear the outer white background
    corners = [(0, 0), (width - 1, 0), (0, height - 1), (width - 1, height - 1)]
    for corner in corners:
        color = img.getpixel(corner)
        if color[3] > 0: # If not already transparent
            # Verify if it's a white/light-gray color
            if color[0] > 230 and color[1] > 230 and color[2] > 230:
                ImageDraw.floodfill(img, corner, (0, 0, 0, 0), thresh=45)
                
    # Auto-crop the transparent margins
    bbox = img.getbbox()
    if bbox:
        left, top, right, bottom = bbox
        padding = 8
        left = max(0, left - padding)
        top = max(0, top - padding)
        right = min(width, right + padding)
        bottom = min(height, bottom + padding)
        
        cropped = img.crop((left, top, right, bottom))
        cropped.save(dest_path, "PNG", optimize=True)
        print(f"-> Cropped to {bbox} and saved original knight to drawable.")
    else:
        img.save(dest_path, "PNG", optimize=True)
        print("-> Saved directly to drawable (no crop).")

if __name__ == "__main__":
    restore_knight()
    
    # Now regenerate the elite version using make_elites.py logic
    import sys
    sys.path.append(r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a\scratch")
    try:
        from make_elites import add_glow
        drawable_dir = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\drawable"
        input_path = os.path.join(drawable_dir, "enemy_abyssal_knight.png")
        output_path = os.path.join(drawable_dir, "enemy_abyssal_knight_elite.png")
        color = (160, 0, 255, 255) # Sinister Abyssal Violet
        add_glow(input_path, output_path, color)
        print("Successfully regenerated enemy_abyssal_knight_elite.png!")
    except Exception as e:
        print("Failed to regenerate elite version", e)
