package com.example.pathofchoice.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pathofchoice.R
import com.example.pathofchoice.data.ItemRegistry
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.CharacterData
import com.example.pathofchoice.models.Item
import com.example.pathofchoice.util.MusicManager

class ChestActivity : AppCompatActivity() {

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
    private lateinit var rvPlayerInventory: RecyclerView
    private lateinit var rvChestInventory: RecyclerView
    private lateinit var playerAdapter: ChestItemAdapter
    private lateinit var chestAdapter: ChestItemAdapter

    private var currentPlayer: CharacterData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chest)

        saveRepository = SaveRepository(this)
        rvPlayerInventory = findViewById(R.id.rvPlayerInventory)
        rvChestInventory = findViewById(R.id.rvChestInventory)

        loadPlayerData()
        setupRecyclerViews()
    }

    private fun loadPlayerData() {
        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        currentPlayer = allChars.find { it.id == lastCharId }
    }

    private fun setupRecyclerViews() {
        currentPlayer?.let { player ->
            val equippedIds = listOfNotNull(
                player.equippedWeapon, player.equippedHelmet,
                player.equippedChestplate, player.equippedPants, player.equippedBoots
            )
            val mutableInv = player.inventory.toMutableList()
            equippedIds.forEach { eqId ->
                mutableInv.remove(eqId)
            }
            val playerItems = mutableInv.mapNotNull { id -> ItemRegistry.getItemById(this, id) }
            val chestItems = player.chestInventory.mapNotNull { id -> ItemRegistry.getItemById(this, id) }

            playerAdapter = ChestItemAdapter(playerItems, getString(R.string.move_to_chest)) { item ->
                moveItemToChest(item)
            }
            rvPlayerInventory.layoutManager = LinearLayoutManager(this)
            rvPlayerInventory.adapter = playerAdapter

            chestAdapter = ChestItemAdapter(chestItems, getString(R.string.move_to_inventory)) { item ->
                moveItemToInventory(item)
            }
            rvChestInventory.layoutManager = LinearLayoutManager(this)
            rvChestInventory.adapter = chestAdapter
        }
    }

    private fun moveItemToChest(item: Item) {
        currentPlayer?.let { player ->
            val newInventory = player.inventory.toMutableList()
            val newChest = player.chestInventory.toMutableList()

            if (newInventory.remove(item.id)) {
                newChest.add(item.id)
                val updatedPlayer = player.copy(inventory = newInventory, chestInventory = newChest)
                saveRepository.saveCharacter(updatedPlayer)
                currentPlayer = updatedPlayer
                refreshLists()
            }
        }
    }

    private fun moveItemToInventory(item: Item) {
        currentPlayer?.let { player ->
            val newInventory = player.inventory.toMutableList()
            val newChest = player.chestInventory.toMutableList()

            if (newChest.remove(item.id)) {
                newInventory.add(item.id)
                val updatedPlayer = player.copy(inventory = newInventory, chestInventory = newChest)
                saveRepository.saveCharacter(updatedPlayer)
                currentPlayer = updatedPlayer
                refreshLists()
            }
        }
    }

    private fun refreshLists() {
        currentPlayer?.let { player ->
            val equippedIds = listOfNotNull(
                player.equippedWeapon, player.equippedHelmet,
                player.equippedChestplate, player.equippedPants, player.equippedBoots
            )
            val mutableInv = player.inventory.toMutableList()
            equippedIds.forEach { eqId ->
                mutableInv.remove(eqId)
            }
            val playerItems = mutableInv.mapNotNull { id -> ItemRegistry.getItemById(this, id) }
            val chestItems = player.chestInventory.mapNotNull { id -> ItemRegistry.getItemById(this, id) }

            playerAdapter.updateItems(playerItems)
            chestAdapter.updateItems(chestItems)
        }
    }

    inner class ChestItemAdapter(
        private var items: List<Item>,
        private val buttonText: String,
        private val onAction: (Item) -> Unit,
    ) : RecyclerView.Adapter<ChestItemAdapter.ViewHolder>() {

        fun updateItems(newItems: List<Item>) {
            items = newItems
            @Suppress("NotifyDataSetChanged")
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chest, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            private val tvName: TextView = view.findViewById(R.id.tvItemName)
            private val btnAction: Button = view.findViewById(R.id.btnAction)
            private val ivItemIcon: ImageView = view.findViewById(R.id.ivItemIcon)

            fun bind(item: Item) {
                tvName.text = item.name
                ivItemIcon.setImageResource(ItemRegistry.getItemIcon(item))
                btnAction.text = buttonText
                btnAction.setOnClickListener { onAction(item) }
            }
        }
    }
}
