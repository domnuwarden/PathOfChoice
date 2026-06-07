import os
from PIL import Image

# Search for the world map background image in the drawable directory
drawable_dir = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\drawable"
map_img_path = None

for f in os.listdir(drawable_dir):
    if f.startswith("bg_world_map"):
        map_img_path = os.path.join(drawable_dir, f)
        break

if not map_img_path:
    print("World map image not found")
else:
    print(f"Found map image at: {map_img_path}")
    img = Image.open(map_img_path)
    width, height = img.size
    print(f"Dimensions: {width}x{height}")
    
    # Define the four quadrants
    # 1. Top-Left (x: 0 to w/2, y: 0 to h/2)
    # 2. Top-Right (x: w/2 to w, y: 0 to h/2)
    # 3. Bottom-Left (x: 0 to w/2, y: h/2 to h)
    # 4. Bottom-Right (x: w/2 to w, y: h/2 to h)
    
    quadrants = {
        "Top-Left (Woods?)": (0, 0, width//2, height//2),
        "Top-Right (Desert/Caves?)": (width//2, 0, width, height//2),
        "Bottom-Left (Desert/Caves?)": (0, height//2, width//2, height),
        "Bottom-Right (Citadel?)": (width//2, height//2, width, height)
    }
    
    for name, box in quadrants.items():
        crop_img = img.crop(box)
        # Get average color
        # Resize to 1x1 to average all pixels
        avg_color = crop_img.resize((1, 1)).getpixel((0, 0))
        print(f"{name} average RGB: {avg_color[:3]}")
