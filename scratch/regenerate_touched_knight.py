import os
import sys

# Append the brain scratch folder to sys.path so we can import add_glow from make_elites
sys.path.append(r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a\scratch")

try:
    from make_elites import add_glow
    drawable_dir = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\drawable"
    
    input_path = os.path.join(drawable_dir, "enemy_abyssal_knight.png")
    output_path = os.path.join(drawable_dir, "enemy_abyssal_knight_elite.png")
    color = (160, 0, 255, 255) # Sinister Abyssal Violet
    
    if os.path.exists(input_path):
        print(f"Applying violet glow to touched sprite: {input_path}")
        add_glow(input_path, output_path, color)
        print("Successfully regenerated elite version from your touched base image!")
    else:
        print(f"Error: {input_path} not found.")
except Exception as e:
    print("Failed to run glow generator", e)
