package com.example.pathofchoice.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import com.example.pathofchoice.models.CharacterData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class SaveRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("PathOfChoicePrefs", Context.MODE_PRIVATE)
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun saveCharacter(character: CharacterData) {
        saveCharacterLocally(character)
        syncToCloud(character)
    }

    private fun saveCharacterLocally(character: CharacterData) {
        val characters = getAllCharactersRaw().toMutableSet()

        characters.removeAll { it.startsWith("${character.id}|") }

        val inventoryString = character.inventory.joinToString(",")
        val chestString = character.chestInventory.joinToString(",")
        val completedQuestsString = character.completedQuests.joinToString(",")
        val activeQuestProgressString = character.activeQuestProgress.joinToString(",")

        val dataList = listOf(
            character.id, character.name, character.gender, character.characterClass,
            character.level, character.xp, character.statPoints, character.karma,
            character.startingChoiceMade, character.gold, inventoryString, chestString,
            character.strength, character.magic, character.vitality, character.agility,
            character.equippedWeapon ?: "", character.equippedHelmet ?: "",
            character.equippedChestplate ?: "", character.equippedPants ?: "",
            character.equippedBoots ?: "",
            completedQuestsString,
            character.activeQuestId ?: "",
            character.activeSideQuestId ?: "",
            activeQuestProgressString
        )

        val serialized = dataList.joinToString("|")
        characters.add(serialized)

        prefs.edit {
            putStringSet("all_characters", characters)
            putString("last_character_id", character.id)
        }
    }

    private fun getAllCharactersRaw(): Set<String> {
        return prefs.getStringSet("all_characters", emptySet()) ?: emptySet()
    }

    fun getLastCharacterId(): String? {
        return prefs.getString("last_character_id", null)
    }

    fun getAllCharacters(): List<CharacterData> {
        return getAllCharactersRaw().mapNotNull { serialized ->
            val parts = serialized.split("|")
            when {
                parts.size >= 25 -> CharacterData(
                    id = parts[0],
                    name = parts[1],
                    gender = parts[2],
                    characterClass = parts[3],
                    level = parts[4].toIntOrNull() ?: 1,
                    xp = parts[5].toIntOrNull() ?: 0,
                    statPoints = parts[6].toIntOrNull() ?: 0,
                    karma = parts[7].toIntOrNull() ?: 0,
                    startingChoiceMade = parts[8].toBoolean(),
                    gold = parts[9].toIntOrNull() ?: 0,
                    inventory = if (parts[10].isEmpty()) emptyList() else parts[10].split(","),
                    chestInventory = if (parts[11].isEmpty()) emptyList() else parts[11].split(","),
                    strength = parts[12].toIntOrNull() ?: 10,
                    magic = parts[13].toIntOrNull() ?: 10,
                    vitality = parts[14].toIntOrNull() ?: 10,
                    agility = parts[15].toIntOrNull() ?: 10,
                    equippedWeapon = parts[16].ifEmpty { null },
                    equippedHelmet = parts[17].ifEmpty { null },
                    equippedChestplate = parts[18].ifEmpty { null },
                    equippedPants = parts[19].ifEmpty { null },
                    equippedBoots = parts[20].ifEmpty { null },
                    completedQuests = if (parts[21].isEmpty()) emptyList() else parts[21].split(","),
                    activeQuestId = parts[22].ifEmpty { null },
                    activeSideQuestId = parts[23].ifEmpty { null },
                    activeQuestProgress = if (parts[24].isEmpty()) emptyList() else parts[24].split(",")
                )
                parts.size >= 21 -> CharacterData(
                    id = parts[0],
                    name = parts[1],
                    gender = parts[2],
                    characterClass = parts[3],
                    level = parts[4].toIntOrNull() ?: 1,
                    xp = parts[5].toIntOrNull() ?: 0,
                    statPoints = parts[6].toIntOrNull() ?: 0,
                    karma = parts[7].toIntOrNull() ?: 0,
                    startingChoiceMade = parts[8].toBoolean(),
                    gold = parts[9].toIntOrNull() ?: 0,
                    inventory = if (parts[10].isEmpty()) emptyList() else parts[10].split(","),
                    chestInventory = if (parts[11].isEmpty()) emptyList() else parts[11].split(","),
                    strength = parts[12].toIntOrNull() ?: 10,
                    magic = parts[13].toIntOrNull() ?: 10,
                    vitality = parts[14].toIntOrNull() ?: 10,
                    agility = parts[15].toIntOrNull() ?: 10,
                    equippedWeapon = parts[16].ifEmpty { null },
                    equippedHelmet = parts[17].ifEmpty { null },
                    equippedChestplate = parts[18].ifEmpty { null },
                    equippedPants = parts[19].ifEmpty { null },
                    equippedBoots = parts[20].ifEmpty { null },
                )
                parts.size >= 16 -> CharacterData(

                    id = parts[0],
                    name = parts[1],
                    gender = parts[2],
                    characterClass = parts[3],
                    level = parts[4].toIntOrNull() ?: 1,
                    xp = parts[5].toIntOrNull() ?: 0,
                    statPoints = parts[6].toIntOrNull() ?: 0,
                    karma = parts[7].toIntOrNull() ?: 0,
                    startingChoiceMade = parts[8].toBoolean(),
                    gold = parts[9].toIntOrNull() ?: 0,
                    inventory = if (parts[10].isEmpty()) emptyList() else parts[10].split(","),
                    chestInventory = if (parts[11].isEmpty()) emptyList() else parts[11].split(","),
                    strength = parts[12].toIntOrNull() ?: 10,
                    magic = parts[13].toIntOrNull() ?: 10,
                    vitality = parts[14].toIntOrNull() ?: 10,
                    agility = parts[15].toIntOrNull() ?: 10
                )
                else -> null
            }
        }
    }

    fun updateKarma(characterId: String, additionalKarma: Int, markChoiceMade: Boolean = false) {
        val characters = getAllCharacters()
        val character = characters.find { it.id == characterId }
        if (character != null) {
            val updatedChar = character.copy(
                karma = character.karma + additionalKarma,
                startingChoiceMade = if (markChoiceMade) true else character.startingChoiceMade
            )
            saveCharacter(updatedChar)
        }
    }

    fun deleteCharacter(characterId: String) {
        val characters = getAllCharactersRaw().toMutableSet()
        val toRemove = characters.find { it.startsWith("$characterId|") }

        if (toRemove != null) {
            characters.remove(toRemove)
            prefs.edit {
                putStringSet("all_characters", characters)
                if (prefs.getString("last_character_id", null) == characterId) {
                    remove("last_character_id")
                }
            }
        }

        auth.currentUser?.let { user ->
            db.collection("users").document(user.uid)
                .collection("characters").document(characterId)
                .delete()
        }
    }

    fun isTutorialCompleted(characterId: String? = null): Boolean {
        val key = if (characterId != null) "tutorial_completed_$characterId" else "tutorial_completed"
        return prefs.getBoolean(key, false)
    }

    fun setTutorialCompleted(characterId: String? = null, completed: Boolean) {
        val key = if (characterId != null) "tutorial_completed_$characterId" else "tutorial_completed"
        prefs.edit { putBoolean(key, completed) }
    }

    fun consumeItem(characterId: String, itemId: String) {
        val characters = getAllCharacters()
        val character = characters.find { it.id == characterId }
        character?.let {
            val newInventory = it.inventory.toMutableList()
            newInventory.remove(itemId)
            val updatedChar = it.copy(inventory = newInventory)
            saveCharacter(updatedChar)
        }
    }

    private fun syncToCloud(character: CharacterData) {
        val user = auth.currentUser
        if (user != null) {
            db.collection("users").document(user.uid)
                .collection("characters").document(character.id)
                .set(character, SetOptions.merge())
                .addOnFailureListener { e ->
                    Log.e("SaveRepository", "Cloud save failed", e)
                }
        }
    }

    fun fetchCharactersFromCloud(onComplete: (List<CharacterData>) -> Unit) {
        val user = auth.currentUser ?: return onComplete(emptyList())

        db.collection("users").document(user.uid)
            .collection("characters")
            .get()
            .addOnSuccessListener { result ->
                var cloudChars = result.toObjects(CharacterData::class.java)

                if (user.email == "demo@pathofchoice.com" && (cloudChars.none { it.id == "demo_char_id" } || cloudChars.any { it.id == "demo_char_id" && it.level != 12 })) {
                    val demoChar = CharacterData(
                        id = "demo_char_id",
                        name = "DemoHero",
                        gender = "male",
                        characterClass = "warrior",
                        level = 12,
                        xp = 0,
                        statPoints = 15,
                        karma = 15,
                        startingChoiceMade = true,
                        gold = 1200,
                        inventory = listOf("hp_potion_1", "hp_potion_1", "hp_potion_1", "war_helmet_2", "war_sword_2"),
                        chestInventory = listOf("war_sword_1", "war_helmet_1"),
                        strength = 25,
                        magic = 10,
                        vitality = 25,
                        agility = 12,
                        equippedWeapon = "war_sword_2",
                        equippedHelmet = "war_helmet_2",
                        equippedChestplate = "war_chest_1",
                        equippedPants = "war_pants_1",
                        equippedBoots = "war_boots_1",
                        completedQuests = listOf("quest_tutorial"),
                        activeQuestId = "quest_woods_slay_all",
                        activeSideQuestId = null,
                        activeQuestProgress = emptyList()
                    )
                    saveCharacter(demoChar)
                    cloudChars = cloudChars.filter { it.id != "demo_char_id" } + demoChar
                }

                cloudChars.forEach { saveCharacterLocally(it) }
                onComplete(cloudChars)
            }
            .addOnFailureListener { e ->
                Log.e("SaveRepository", "Cloud fetch failed", e)
                onComplete(emptyList())
            }
    }
}
