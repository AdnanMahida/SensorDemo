package com.ad.sensordemo.presentation.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ad.sensordemo.R
import com.ad.sensordemo.data.model.ProcessedReading
import com.ad.sensordemo.data.model.SensorId
import com.ad.sensordemo.databinding.ItemReadingBinding
import com.ad.sensordemo.utility.AppConstants
import com.ad.sensordemo.utility.helper.DateHelper
import java.util.Date

class SensorReadingAdapter :
    ListAdapter<ProcessedReading, SensorReadingAdapter.ViewHolder>(DiffCallback) {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReadingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemReadingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(reading: ProcessedReading) = with(binding) {
            val context = root.context

            val stripeColor = sensorColor(reading.sensorId)
            sensorStringView.setBackgroundColor(ContextCompat.getColor(context, stripeColor))

            //header
            sensorIdTV.text = reading.sensorId.label
            sensorIdTV.setTextColor(ContextCompat.getColor(context, stripeColor))

            //level
            val (levelBg, levelFg) = levelColors(reading.level)
            levelTV.text = reading.level
            levelTV.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, levelBg))
            levelTV.setTextColor(ContextCompat.getColor(context, levelFg))

            //metric
            valueTV.text = reading.rawValue.toString()
            ceilLabelTV.text = reading.ceil.toString()
            floorTV.text = reading.floor.toString()
            scoreTV.text = "${reading.score.toInt()}%"
            timestampTV.text = DateHelper.getSimpleDateFormat().format(Date(reading.timestamp))
        }

        private fun sensorColor(id: SensorId) = when (id) {
            SensorId.A1 -> R.color.sensorA1
            SensorId.A2 -> R.color.sensorA2
            SensorId.A3 -> R.color.sensorA3
        }

        private fun levelColors(level: String): Pair<Int, Int> = when (level) {
            AppConstants.LEVEL_HIGH -> Pair(R.color.levelHighBg, R.color.levelHighFg)
            AppConstants.LEVEL_MEDIUM -> Pair(R.color.levelMediumBg, R.color.levelMediumFg)
            else -> Pair(R.color.levelLowBg, R.color.levelLowFg)
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ProcessedReading>() {
        override fun areItemsTheSame(old: ProcessedReading, new: ProcessedReading) =
            old.sensorId == new.sensorId && old.timestamp == new.timestamp

        override fun areContentsTheSame(old: ProcessedReading, new: ProcessedReading) =
            old.hashCode() == new.hashCode()
    }
}
