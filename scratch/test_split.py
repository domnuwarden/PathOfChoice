serialized = "char_1780776411106|Artorias|Male|rogue|100|2891|0|25|true|8030|rog_hood_2,rog_tunic_2,rog_leggings_2,rog_boots_2,rog_daggers_2||200|200|200|200|rog_daggers_2|rog_hood_2|rog_tunic_2|rog_leggings_2|rog_boots_2|quest_tutorial,quest_woods_slay_all|quest_desert_slay_all|quest_gear_up|"
parts = serialized.split("|")

print(f"Total parts: {len(parts)}")
for i, part in enumerate(parts):
    print(f"Index {i}: {part}")
