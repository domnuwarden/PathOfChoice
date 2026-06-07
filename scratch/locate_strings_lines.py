paths = [
    ("English", r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\values\strings.xml"),
    ("Spanish", r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\values-es/strings.xml")
]

for lang, path in paths:
    print(f"--- {lang} ---")
    with open(path, "r", encoding="utf-8") as f:
        lines = f.readlines()
    for i, line in enumerate(lines):
        if "buff_paragon_desc" in line or "buff_renegade_desc" in line:
            print(f"Line {i+1}: {line.strip()}")
