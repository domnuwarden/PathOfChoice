package com.example.pathofchoice.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pathofchoice.R
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.CharacterData
import com.example.pathofchoice.util.MusicManager

class LoadFileActivity : AppCompatActivity() {

    private lateinit var saveRepository: SaveRepository

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_main_menu", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }
    private lateinit var adapter: CharacterAdapter
    private lateinit var rvCharacters: RecyclerView
    private lateinit var tvNoSaves: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_load_file)

        saveRepository = SaveRepository(this)
        rvCharacters = findViewById(R.id.rvCharacters)
        tvNoSaves = findViewById(R.id.tvNoSaves)

        setupRecyclerView()
        loadCharacters()
        syncWithCloud()
    }

    private fun syncWithCloud() {
        saveRepository.fetchCharactersFromCloud {

            loadCharacters()
        }
    }

    private fun setupRecyclerView() {
        adapter = CharacterAdapter(
            onSelect = { character ->
                saveRepository.saveCharacter(character)
                Toast.makeText(this, getString(R.string.lf_loaded, character.name), Toast.LENGTH_SHORT).show()
                finish()
            },
            onDelete = { character ->
                showDeleteConfirmation(character)
            }
        )
        rvCharacters.layoutManager = LinearLayoutManager(this)
        rvCharacters.adapter = adapter
    }

    private fun loadCharacters() {
        val characters = saveRepository.getAllCharacters()
        if (characters.isEmpty()) {
            tvNoSaves.visibility = View.VISIBLE
            rvCharacters.visibility = View.GONE
        } else {
            tvNoSaves.visibility = View.GONE
            rvCharacters.visibility = View.VISIBLE
            adapter.submitList(characters)
        }
    }

    private fun showDeleteConfirmation(character: CharacterData) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_message)
            .setPositiveButton(R.string.delete) { _, _ ->
                saveRepository.deleteCharacter(character.id)
                loadCharacters()
                Toast.makeText(this, getString(R.string.lf_deleted, character.name), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    inner class CharacterAdapter(
        private val onSelect: (CharacterData) -> Unit,
        private val onDelete: (CharacterData) -> Unit
    ) : RecyclerView.Adapter<CharacterAdapter.ViewHolder>() {

        private var characters: List<CharacterData> = emptyList()

        fun submitList(newList: List<CharacterData>) {
            characters = newList

            @Suppress("NotifyDataSetChanged")
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_character, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val character = characters[position]
            holder.bind(character)
        }

        override fun getItemCount(): Int = characters.size

        inner class ViewHolder(view: View) : ViewHolderBase(view) {
            private val tvCharacterId: TextView = view.findViewById(R.id.tvCharacterId)
            private val tvLevel: TextView = view.findViewById(R.id.tvLevel)
            private val tvKarmaLevel: TextView = view.findViewById(R.id.tvKarmaLevel)
            private val tvStatsSummary: TextView = view.findViewById(R.id.tvStatsSummary)
            private val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)

            fun bind(character: CharacterData) {
                val context = itemView.context
                tvCharacterId.text = context.getString(R.string.character_display_format, character.name, character.gender)
                tvLevel.text = context.getString(R.string.level_format, character.level)

                val (levelName, colorRes) = when {
                    character.karma > 20 -> context.getString(R.string.karma_good) to R.color.karma_paragon
                    character.karma < -20 -> context.getString(R.string.karma_bad) to R.color.karma_renegade
                    else -> context.getString(R.string.karma_neutral) to R.color.karma_wanderer
                }

                tvKarmaLevel.text = levelName
                tvKarmaLevel.setTextColor(ContextCompat.getColor(context, colorRes))

                tvStatsSummary.text = context.getString(
                    R.string.stats_summary,
                    character.strength,
                    character.magic,
                    character.vitality,
                    character.agility
                )

                itemView.setOnClickListener { onSelect(character) }
                btnDelete.setOnClickListener { onDelete(character) }
            }
        }
    }

    open class ViewHolderBase(view: View) : RecyclerView.ViewHolder(view)
}
