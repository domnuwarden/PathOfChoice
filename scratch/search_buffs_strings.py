import xml.etree.ElementTree as ET

paths = [
    ("English", r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\values\strings.xml"),
    ("Spanish", r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\values-es/strings.xml")
]

for lang, path in paths:
    print(f"--- {lang} ---")
    try:
        tree = ET.parse(path)
        root = tree.getroot()
        for child in root:
            name = child.attrib.get("name", "")
            if name in ["buff_paragon_desc", "buff_renegade_desc", "buff_paragon_name", "buff_renegade_name"]:
                print(f"Key: {name} | Value: {child.text}")
    except Exception as e:
        print("Error", e)
