package com.example.pathofchoice.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pathofchoice.R
import com.example.pathofchoice.data.ItemRegistry
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.CharacterData
import com.example.pathofchoice.models.Item
import com.example.pathofchoice.models.ItemType
import com.example.pathofchoice.util.MusicManager
import com.example.pathofchoice.util.QuestDialogHelper

class WardrobeActivity : AppCompatActivity() {

    private lateinit var saveRepository: SaveRepository

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_dorm", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }
    private lateinit var rvAvailableGear: RecyclerView
    private lateinit var adapter: WardrobeItemAdapter

    private lateinit var layoutSlotWeapon: View
    private lateinit var layoutSlotHelmet: View
    private lateinit var layoutSlotChest: View
    private lateinit var layoutSlotPants: View
    private lateinit var layoutSlotBoots: View

    private lateinit var tvIconWeapon: TextView
    private lateinit var tvIconHelmet: TextView
    private lateinit var tvIconChest: TextView
    private lateinit var tvIconPants: TextView
    private lateinit var tvIconBoots: TextView

    private lateinit var ivIconWeapon: ImageView
    private lateinit var ivIconHelmet: ImageView
    private lateinit var ivIconChest: ImageView
    private lateinit var ivIconPants: ImageView
    private lateinit var ivIconBoots: ImageView

    private lateinit var tvSlotWeaponText: TextView
    private lateinit var tvSlotHelmetText: TextView
    private lateinit var tvSlotChestText: TextView
    private lateinit var tvSlotPantsText: TextView
    private lateinit var tvSlotBootsText: TextView

    private lateinit var btnUnequipWeapon: Button
    private lateinit var btnUnequipHelmet: Button
    private lateinit var btnUnequipChest: Button
    private lateinit var btnUnequipPants: Button
    private lateinit var btnUnequipBoots: Button

    private lateinit var tvInventoryTitle: TextView
    private lateinit var tvNoGearWarning: TextView

    private var currentPlayer: CharacterData? = null
    private var selectedSlotType: ItemType = ItemType.WEAPON

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wardrobe)

        saveRepository = SaveRepository(this)
        rvAvailableGear = findViewById(R.id.rvAvailableGear)
        rvAvailableGear.layoutManager = LinearLayoutManager(this)

        layoutSlotWeapon = findViewById(R.id.layoutSlotWeapon)
        layoutSlotHelmet = findViewById(R.id.layoutSlotHelmet)
        layoutSlotChest = findViewById(R.id.layoutSlotChest)
        layoutSlotPants = findViewById(R.id.layoutSlotPants)
        layoutSlotBoots = findViewById(R.id.layoutSlotBoots)

        tvIconWeapon = findViewById(R.id.tvIconWeapon)
        tvIconHelmet = findViewById(R.id.tvIconHelmet)
        tvIconChest = findViewById(R.id.tvIconChest)
        tvIconPants = findViewById(R.id.tvIconPants)
        tvIconBoots = findViewById(R.id.tvIconBoots)

        ivIconWeapon = findViewById(R.id.ivIconWeapon)
        ivIconHelmet = findViewById(R.id.ivIconHelmet)
        ivIconChest = findViewById(R.id.ivIconChest)
        ivIconPants = findViewById(R.id.ivIconPants)
        ivIconBoots = findViewById(R.id.ivIconBoots)

        tvSlotWeaponText = findViewById(R.id.tvSlotWeaponText)
        tvSlotHelmetText = findViewById(R.id.tvSlotHelmetText)
        tvSlotChestText = findViewById(R.id.tvSlotChestText)
        tvSlotPantsText = findViewById(R.id.tvSlotPantsText)
        tvSlotBootsText = findViewById(R.id.tvSlotBootsText)

        btnUnequipWeapon = findViewById(R.id.btnUnequipWeapon)
        btnUnequipHelmet = findViewById(R.id.btnUnequipHelmet)
        btnUnequipChest = findViewById(R.id.btnUnequipChest)
        btnUnequipPants = findViewById(R.id.btnUnequipPants)
        btnUnequipBoots = findViewById(R.id.btnUnequipBoots)

        tvInventoryTitle = findViewById(R.id.tvInventoryTitle)
        tvNoGearWarning = findViewById(R.id.tvNoGearWarning)

        loadPlayerData()
        updateSlotsUI()

        layoutSlotWeapon.setOnClickListener { selectSlot(ItemType.WEAPON) }
        layoutSlotHelmet.setOnClickListener { selectSlot(ItemType.HELMET) }
        layoutSlotChest.setOnClickListener { selectSlot(ItemType.CHESTPLATE) }
        layoutSlotPants.setOnClickListener { selectSlot(ItemType.PANTS) }
        layoutSlotBoots.setOnClickListener { selectSlot(ItemType.BOOTS) }

        btnUnequipWeapon.setOnClickListener { unequipItem(ItemType.WEAPON) }
        btnUnequipHelmet.setOnClickListener { unequipItem(ItemType.HELMET) }
        btnUnequipChest.setOnClickListener { unequipItem(ItemType.CHESTPLATE) }
        btnUnequipPants.setOnClickListener { unequipItem(ItemType.PANTS) }
        btnUnequipBoots.setOnClickListener { unequipItem(ItemType.BOOTS) }

        selectSlot(ItemType.WEAPON)
    }

    private fun loadPlayerData() {
        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        currentPlayer = allChars.find { it.id == lastCharId }
    }

    private fun selectSlot(type: ItemType) {
        selectedSlotType = type

        layoutSlotWeapon.isSelected = (type == ItemType.WEAPON)
        layoutSlotHelmet.isSelected = (type == ItemType.HELMET)
        layoutSlotChest.isSelected = (type == ItemType.CHESTPLATE)
        layoutSlotPants.isSelected = (type == ItemType.PANTS)
        layoutSlotBoots.isSelected = (type == ItemType.BOOTS)

        val titleRes = when (type) {
            ItemType.WEAPON -> getString(R.string.wardrobe_weapons)
            ItemType.HELMET -> getString(R.string.wardrobe_helmets)
            ItemType.CHESTPLATE -> getString(R.string.wardrobe_chestplates)
            ItemType.PANTS -> getString(R.string.wardrobe_pants)
            ItemType.BOOTS -> getString(R.string.wardrobe_boots)
            else -> getString(R.string.wardrobe_all_gear)
        }
        tvInventoryTitle.text = titleRes

        updateInventoryList()
    }

    private fun updateInventoryList() {
        currentPlayer?.let { player ->

            val gearItems = player.inventory.mapNotNull { id ->
                ItemRegistry.getItemById(this, id)
            }.filter {
                it.type == selectedSlotType && (it.requiredClass == null || it.requiredClass.equals(player.characterClass, ignoreCase = true))
            }.filter {
                val isEquipped = when (it.type) {
                    ItemType.WEAPON -> player.equippedWeapon == it.id
                    ItemType.HELMET -> player.equippedHelmet == it.id
                    ItemType.CHESTPLATE -> player.equippedChestplate == it.id
                    ItemType.PANTS -> player.equippedPants == it.id
                    ItemType.BOOTS -> player.equippedBoots == it.id
                    else -> false
                }
                !isEquipped
            }

            if (gearItems.isEmpty()) {
                tvNoGearWarning.visibility = View.VISIBLE
                rvAvailableGear.visibility = View.GONE
            } else {
                tvNoGearWarning.visibility = View.GONE
                rvAvailableGear.visibility = View.VISIBLE
            }

            adapter = WardrobeItemAdapter(gearItems) { item ->
                equipItem(item)
            }
            rvAvailableGear.adapter = adapter
        }
    }

    private fun updateSlotsUI() {
        currentPlayer?.let { player ->

            val weaponItem = player.equippedWeapon?.let { ItemRegistry.getItemById(this, it) }
            tvSlotWeaponText.text = weaponItem?.name ?: getString(R.string.none_equipped)
            btnUnequipWeapon.visibility = if (weaponItem != null) View.VISIBLE else View.GONE
            if (weaponItem != null) {
                ivIconWeapon.setImageResource(ItemRegistry.getItemIcon(weaponItem))
                ivIconWeapon.visibility = View.VISIBLE
                tvIconWeapon.visibility = View.INVISIBLE
            } else {
                ivIconWeapon.visibility = View.GONE
                tvIconWeapon.visibility = View.VISIBLE
            }

            val helmetItem = player.equippedHelmet?.let { ItemRegistry.getItemById(this, it) }
            tvSlotHelmetText.text = helmetItem?.name ?: getString(R.string.none_equipped)
            btnUnequipHelmet.visibility = if (helmetItem != null) View.VISIBLE else View.GONE
            if (helmetItem != null) {
                ivIconHelmet.setImageResource(ItemRegistry.getItemIcon(helmetItem))
                ivIconHelmet.visibility = View.VISIBLE
                tvIconHelmet.visibility = View.INVISIBLE
            } else {
                ivIconHelmet.visibility = View.GONE
                tvIconHelmet.visibility = View.VISIBLE
            }

            val chestItem = player.equippedChestplate?.let { ItemRegistry.getItemById(this, it) }
            tvSlotChestText.text = chestItem?.name ?: getString(R.string.none_equipped)
            btnUnequipChest.visibility = if (chestItem != null) View.VISIBLE else View.GONE
            if (chestItem != null) {
                ivIconChest.setImageResource(ItemRegistry.getItemIcon(chestItem))
                ivIconChest.visibility = View.VISIBLE
                tvIconChest.visibility = View.INVISIBLE
            } else {
                ivIconChest.visibility = View.GONE
                tvIconChest.visibility = View.VISIBLE
            }

            val pantsItem = player.equippedPants?.let { ItemRegistry.getItemById(this, it) }
            tvSlotPantsText.text = pantsItem?.name ?: getString(R.string.none_equipped)
            btnUnequipPants.visibility = if (pantsItem != null) View.VISIBLE else View.GONE
            if (pantsItem != null) {
                ivIconPants.setImageResource(ItemRegistry.getItemIcon(pantsItem))
                ivIconPants.visibility = View.VISIBLE
                tvIconPants.visibility = View.INVISIBLE
            } else {
                ivIconPants.visibility = View.GONE
                tvIconPants.visibility = View.VISIBLE
            }

            val bootsItem = player.equippedBoots?.let { ItemRegistry.getItemById(this, it) }
            tvSlotBootsText.text = bootsItem?.name ?: getString(R.string.none_equipped)
            btnUnequipBoots.visibility = if (bootsItem != null) View.VISIBLE else View.GONE
            if (bootsItem != null) {
                ivIconBoots.setImageResource(ItemRegistry.getItemIcon(bootsItem))
                ivIconBoots.visibility = View.VISIBLE
                tvIconBoots.visibility = View.INVISIBLE
            } else {
                ivIconBoots.visibility = View.GONE
                tvIconBoots.visibility = View.VISIBLE
            }
        }
    }

    private fun equipItem(item: Item) {
        currentPlayer?.let { player ->
            val updatedPlayer = when (item.type) {
                ItemType.WEAPON -> player.copy(equippedWeapon = item.id)
                ItemType.HELMET -> player.copy(equippedHelmet = item.id)
                ItemType.CHESTPLATE -> player.copy(equippedChestplate = item.id)
                ItemType.PANTS -> player.copy(equippedPants = item.id)
                ItemType.BOOTS -> player.copy(equippedBoots = item.id)
                else -> player
            }
            saveRepository.saveCharacter(updatedPlayer)
            val checkedPlayer = QuestDialogHelper.checkAndCompleteGearUpQuest(updatedPlayer, saveRepository, this)
            currentPlayer = checkedPlayer
            updateSlotsUI()
            updateInventoryList()
            Toast.makeText(this, getString(R.string.wardrobe_equipped_msg, item.name), Toast.LENGTH_SHORT).show()
        }
    }

    private fun unequipItem(type: ItemType) {
        currentPlayer?.let { player ->
            val updatedPlayer = when (type) {
                ItemType.WEAPON -> player.copy(equippedWeapon = null)
                ItemType.HELMET -> player.copy(equippedHelmet = null)
                ItemType.CHESTPLATE -> player.copy(equippedChestplate = null)
                ItemType.PANTS -> player.copy(equippedPants = null)
                ItemType.BOOTS -> player.copy(equippedBoots = null)
                else -> player
            }
            saveRepository.saveCharacter(updatedPlayer)
            val checkedPlayer = QuestDialogHelper.checkAndCompleteGearUpQuest(updatedPlayer, saveRepository, this)
            currentPlayer = checkedPlayer
            updateSlotsUI()
            updateInventoryList()
            Toast.makeText(this, R.string.wardrobe_unequipped_msg, Toast.LENGTH_SHORT).show()
        }
    }

    inner class WardrobeItemAdapter(
        private val items: List<Item>,
        private val onEquip: (Item) -> Unit,
    ) : RecyclerView.Adapter<WardrobeItemAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_wardrobe_gear, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            private val tvName: TextView = view.findViewById(R.id.tvItemName)
            private val tvStats: TextView = view.findViewById(R.id.tvItemStats)
            private val tvDesc: TextView = view.findViewById(R.id.tvItemDesc)
            private val btnAction: Button = view.findViewById(R.id.btnAction)
            private val ivItemIcon: ImageView = view.findViewById(R.id.ivItemIcon)

            fun bind(item: Item) {
                tvName.text = item.name
                tvDesc.text = item.description
                ivItemIcon.setImageResource(ItemRegistry.getItemIcon(item))

                val bonuses = mutableListOf<String>()
                if (item.strBonus > 0) bonuses.add("+${item.strBonus} ${getString(R.string.stats_str)}")
                if (item.magBonus > 0) bonuses.add("+${item.magBonus} ${getString(R.string.stats_mag)}")
                if (item.vitBonus > 0) bonuses.add("+${item.vitBonus} ${getString(R.string.stats_vit)}")
                if (item.agiBonus > 0) bonuses.add("+${item.agiBonus} ${getString(R.string.stats_agi)}")

                val bonusText = if (bonuses.isNotEmpty()) bonuses.joinToString(", ") else getString(R.string.wardrobe_no_bonuses)

                val classResId = when(item.requiredClass) {
                    "warrior" -> R.string.warrior
                    "mage" -> R.string.mage
                    "rogue" -> R.string.rogue
                    else -> 0
                }
                val classText = if (classResId != 0) getString(R.string.class_only_format, getString(classResId)) else ""

                tvStats.text = getString(R.string.character_display_format, bonusText, classText)

                btnAction.text = getString(R.string.equip)
                btnAction.setOnClickListener { onEquip(item) }
            }
        }
    }
}
