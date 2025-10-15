package com.example.wellness.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.wellness.R
import com.example.wellness.data.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {

    private val viewModel: MoodViewModel by viewModels()
    
    private lateinit var tvCurrentDate: TextView
    private lateinit var tvMoodRating: TextView
    private lateinit var tvMoodDescription: TextView
    private lateinit var seekBarMood: SeekBar
    private lateinit var tvEnergyLevel: TextView
    private lateinit var seekBarEnergy: SeekBar
    private lateinit var tvStressLevel: TextView
    private lateinit var seekBarStress: SeekBar
    private lateinit var etMoodNote: com.google.android.material.textfield.TextInputEditText
    private lateinit var chipWork: TextView
    private lateinit var chipExercise: TextView
    private lateinit var chipSocial: TextView
    private lateinit var chipRest: TextView
    private lateinit var btnSaveMood: Button
    private lateinit var listMoodHistory: ListView
    
    private lateinit var moodAdapter: MoodAdapter
    private val selectedTags = mutableSetOf<String>()
    
    private val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood, container, false)
        
        initializeViews(view)
        setupDate()
        setupMoodSlider()
        setupEnergySlider()
        setupStressSlider()
        setupTags()
        setupSaveButton()
        setupMoodHistory()
        
        observeViewModel()
        
        return view
    }

    private fun initializeViews(view: View) {
        tvCurrentDate = view.findViewById(R.id.tvCurrentDate)
        tvMoodRating = view.findViewById(R.id.tvMoodRating)
        tvMoodDescription = view.findViewById(R.id.tvMoodDescription)
        seekBarMood = view.findViewById(R.id.seekBarMood)
        tvEnergyLevel = view.findViewById(R.id.tvEnergyLevel)
        seekBarEnergy = view.findViewById(R.id.seekBarEnergy)
        tvStressLevel = view.findViewById(R.id.tvStressLevel)
        seekBarStress = view.findViewById(R.id.seekBarStress)
        etMoodNote = view.findViewById(R.id.etMoodNote)
        chipWork = view.findViewById(R.id.chipWork)
        chipExercise = view.findViewById(R.id.chipExercise)
        chipSocial = view.findViewById(R.id.chipSocial)
        chipRest = view.findViewById(R.id.chipRest)
        btnSaveMood = view.findViewById(R.id.btnSaveMood)
        listMoodHistory = view.findViewById(R.id.listMoodHistory)
    }

    private fun setupDate() {
        tvCurrentDate.text = dateFormat.format(Date())
    }

    private fun setupMoodSlider() {
        seekBarMood.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val moodRating = progress + 1 // Convert 0-4 to 1-5
                val tempMoodEntry = MoodEntry(moodRating = moodRating)
                tvMoodRating.text = tempMoodEntry.getMoodEmoji()
                tvMoodDescription.text = tempMoodEntry.getMoodDescription()
            }
            
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupEnergySlider() {
        seekBarEnergy.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val energyLevel = progress + 1
                val tempMoodEntry = MoodEntry(moodRating = 3, energyLevel = energyLevel)
                tvEnergyLevel.text = tempMoodEntry.getEnergyDescription()
            }
            
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupStressSlider() {
        seekBarStress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val stressLevel = progress + 1
                val tempMoodEntry = MoodEntry(moodRating = 3, stressLevel = stressLevel)
                tvStressLevel.text = tempMoodEntry.getStressDescription()
            }
            
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupTags() {
        val tagChips = listOf(chipWork, chipExercise, chipSocial, chipRest)
        val tagNames = listOf("Work", "Exercise", "Social", "Rest")
        
        tagChips.forEachIndexed { index, chip ->
            chip.setOnClickListener {
                val tagName = tagNames[index]
                if (selectedTags.contains(tagName)) {
                    selectedTags.remove(tagName)
                    chip.setBackgroundResource(R.drawable.chip_unselected)
                    chip.setTextColor(resources.getColor(R.color.text_primary, null))
                } else {
                    selectedTags.add(tagName)
                    chip.setBackgroundResource(R.drawable.chip_selected)
                    chip.setTextColor(resources.getColor(R.color.white, null))
                }
            }
        }
    }

    private fun setupSaveButton() {
        btnSaveMood.setOnClickListener {
            val moodEntry = MoodEntry(
                moodRating = seekBarMood.progress + 1,
                note = etMoodNote.text.toString().trim(),
                tags = selectedTags.toList(),
                energyLevel = seekBarEnergy.progress + 1,
                stressLevel = seekBarStress.progress + 1
            )
            
            viewModel.addMoodEntry(moodEntry)
            Toast.makeText(requireContext(), "Mood saved successfully!", Toast.LENGTH_SHORT).show()
            
            // Clear form
            etMoodNote.text?.clear()
            selectedTags.clear()
            updateTagChips()
        }
    }

    private fun setupMoodHistory() {
        moodAdapter = MoodAdapter(
            requireContext(), 
            mutableListOf(),
            onDeleteEntry = { entry ->
                viewModel.deleteMoodEntry(entry)
            }
        )
        listMoodHistory.adapter = moodAdapter
    }

    private fun observeViewModel() {
        viewModel.moodEntriesLiveData.observe(viewLifecycleOwner, Observer { entries ->
            moodAdapter = MoodAdapter(
                requireContext(), 
                entries.toMutableList(),
                onDeleteEntry = { entry ->
                    viewModel.deleteMoodEntry(entry)
                }
            )
            listMoodHistory.adapter = moodAdapter
        })
        
        viewModel.currentMoodLiveData.observe(viewLifecycleOwner, Observer { currentMood ->
            if (currentMood != null) {
                // Load today's mood if it exists
                seekBarMood.progress = currentMood.moodRating - 1
                seekBarEnergy.progress = currentMood.energyLevel - 1
                seekBarStress.progress = currentMood.stressLevel - 1
                etMoodNote.setText(currentMood.note)
                
                selectedTags.clear()
                selectedTags.addAll(currentMood.tags)
                updateTagChips()
                
                btnSaveMood.text = "Update Today's Mood"
            } else {
                btnSaveMood.text = "Save Today's Mood"
            }
        })
    }

    private fun updateTagChips() {
        val tagChips = listOf(chipWork, chipExercise, chipSocial, chipRest)
        val tagNames = listOf("Work", "Exercise", "Social", "Rest")
        
        tagChips.forEachIndexed { index, chip ->
            val tagName = tagNames[index]
            if (selectedTags.contains(tagName)) {
                chip.setBackgroundResource(R.drawable.chip_selected)
                chip.setTextColor(resources.getColor(android.R.color.white, null))
            } else {
                chip.setBackgroundResource(R.drawable.chip_unselected)
                chip.setTextColor(resources.getColor(android.R.color.black, null))
            }
        }
    }
}