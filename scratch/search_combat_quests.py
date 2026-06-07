with open(r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\java\com\example\pathofchoice\ui\CombatActivity.kt", "r", encoding="utf-8") as f:
    lines = f.readlines()

output_path = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\scratch\combat_quests.txt"

with open(output_path, "w", encoding="utf-8") as out:
    for i, line in enumerate(lines):
        lower = line.lower()
        if any(k in lower for k in ["quest", "complete", "progress", "slay", "victory"]):
            out.write(f"Line {i+1}: {line}")

print("Search completed. Output written to scratch/combat_quests.txt")
