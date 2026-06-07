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
import com.google.android.material.tabs.TabLayout
import com.example.pathofchoice.util.MusicManager
import com.example.pathofchoice.util.QuestDialogHelper
import com.example.pathofchoice.models.DialogueLine
import com.example.pathofchoice.util.DialogueManager

class ShopActivity : AppCompatActivity() {

    private lateinit var saveRepository: SaveRepository

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_shop", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }
    private lateinit var tvPlayerGold: TextView
    private lateinit var rvShopItems: RecyclerView
    private lateinit var tabLayoutShop: TabLayout
    private lateinit var adapter: ShopAdapter
    private var currentPlayer: CharacterData? = null

    private var allItems: List<Item> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop)

        saveRepository = SaveRepository(this)
        tvPlayerGold = findViewById(R.id.tvPlayerGold)
        rvShopItems = findViewById(R.id.rvShopItems)
        tabLayoutShop = findViewById(R.id.tabLayoutShop)

        allItems = ItemRegistry.getItems(this)

        loadPlayerData()
        setupRecyclerView()
        setupTabs()

        filterItems(0)

        if (!hasShownShopGreeting) {
            hasShownShopGreeting = true
            triggerShopDialogue()
        }
    }

    companion object {
        private var hasShownShopGreeting = false
    }

    private fun setShopControlsEnabled(enabled: Boolean) {
        tabLayoutShop.isEnabled = enabled
        rvShopItems.alpha = if (enabled) 1.0f else 0.5f

        for (i in 0 until tabLayoutShop.tabCount) {
            val tabView = tabLayoutShop.getTabAt(i)?.view
            tabView?.isEnabled = enabled
            tabView?.isClickable = enabled
        }
    }

    private fun triggerShopDialogue() {
        setShopControlsEnabled(false)
        val dialogueView = findViewById<View>(R.id.layoutDialogue)

        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        val player = allChars.find { it.id == lastCharId }
        val playerName = player?.name ?: "Hero"

        val lines = listOf(
            DialogueLine("Merchant", "Welcome to my shop, $playerName! Looking to upgrade your gear?", R.drawable.ic_item_strength),
            DialogueLine("Merchant", "I have items, weapons, and armor. Tap the tabs to browse. Let me know if you need anything!", R.drawable.ic_item_strength)
        )

        val dialogueManager = DialogueManager(dialogueView) {
            setShopControlsEnabled(true)
        }
        dialogueManager.startDialogue(lines)
    }

    private fun loadPlayerData() {
        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        currentPlayer = allChars.find { it.id == lastCharId }

        if (currentPlayer == null) {
            Toast.makeText(this, getString(R.string.no_character_message), Toast.LENGTH_SHORT).show()
        }
        tvPlayerGold.text = getString(R.string.gold_format, currentPlayer?.gold ?: 100)
    }

    private fun setupRecyclerView() {
        adapter = ShopAdapter(emptyList()) { item ->
            handlePurchase(item)
        }
        rvShopItems.layoutManager = LinearLayoutManager(this)
        rvShopItems.adapter = adapter
    }

    private fun setupTabs() {
        tabLayoutShop.addOnTabSelectedListener(
            object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    filterItems(tab?.position ?: 0)
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            }
        )
    }

    private fun filterItems(position: Int) {
        val player = currentPlayer
        val playerLevel = player?.level ?: 1
        val playerClass = player?.characterClass ?: "warrior"

        val targetMinLevel = allItems.map { it.minLevel }
            .filter { it <= playerLevel }
            .maxOrNull() ?: 1

        val filtered = when (position) {
            0 -> allItems.filter {
                (it.type in listOf(ItemType.HEALING, ItemType.MANA, ItemType.POWER_UP, ItemType.OTHER)) &&
                it.minLevel == targetMinLevel
            }
            1 -> allItems.filter {
                it.type in listOf(ItemType.HELMET, ItemType.CHESTPLATE, ItemType.PANTS, ItemType.BOOTS) &&
                it.requiredClass.equals(playerClass, ignoreCase = true) &&
                it.minLevel == targetMinLevel
            }
            2 -> allItems.filter {
                it.type == ItemType.WEAPON &&
                it.requiredClass.equals(playerClass, ignoreCase = true) &&
                it.minLevel == targetMinLevel
            }
            else -> emptyList()
        }
        adapter.updateItems(filtered)
    }

    private fun handlePurchase(item: Item) {
        currentPlayer?.let { player ->
            if (player.gold >= item.price) {
                val updatedInventory = player.inventory.toMutableList()
                updatedInventory.add(item.id)
                val updatedPlayer = player.copy(
                    gold = player.gold - item.price,
                    inventory = updatedInventory
                )
                saveRepository.saveCharacter(updatedPlayer)
                val checkedPlayer = QuestDialogHelper.checkAndCompleteGearUpQuest(updatedPlayer, saveRepository, this)
                currentPlayer = checkedPlayer
                tvPlayerGold.text = getString(R.string.gold_format, checkedPlayer.gold)
                Toast.makeText(this, getString(R.string.shop_bought_msg, item.name), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.shop_no_gold), Toast.LENGTH_SHORT).show()
            }
        }
    }

    inner class ShopAdapter(
        private var items: List<Item>,
        private val onBuy: (Item) -> Unit
    ) : RecyclerView.Adapter<ShopAdapter.ViewHolder>() {

        fun updateItems(newItems: List<Item>) {
            items = newItems
            @Suppress("NotifyDataSetChanged")
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_shop, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.bind(item)
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            private val tvItemName: TextView = view.findViewById(R.id.tvItemName)
            private val tvItemDescription: TextView = view.findViewById(R.id.tvItemDescription)
            private val btnBuy: Button = view.findViewById(R.id.btnBuy)
            private val ivItemIcon: ImageView = view.findViewById(R.id.ivItemIcon)

            fun bind(item: Item) {
                tvItemName.text = item.name
                tvItemDescription.text = item.description
                ivItemIcon.setImageResource(ItemRegistry.getItemIcon(item))
                btnBuy.text = itemView.context.getString(R.string.gold_price_format, item.price)
                btnBuy.setOnClickListener { onBuy(item) }
            }
        }
    }
}
