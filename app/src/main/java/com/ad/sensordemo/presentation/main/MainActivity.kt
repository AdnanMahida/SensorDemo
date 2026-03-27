package com.ad.sensordemo.presentation.main

import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.ad.sensordemo.R
import com.ad.sensordemo.core.BaseActivity
import com.ad.sensordemo.databinding.ActivityMainBinding
import com.ad.sensordemo.presentation.adapter.SensorReadingAdapter
import com.ad.sensordemo.presentation.viewmodel.MainViewModel
import timber.log.Timber


class MainActivity : BaseActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    private val adapter = SensorReadingAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initUI()
    }

    private fun initUI() {
        binding.apply {
            readingRV.layoutManager = LinearLayoutManager(this@MainActivity).apply {
                reverseLayout = false
                stackFromEnd = false
            }
            readingRV.adapter = adapter
            readingRV.setHasFixedSize(false) // improve scoll
            readingRV.itemAnimator?.changeDuration = 0 // remove animation

            toolbar.setOnMenuItemClickListener {
                if (it.itemId == R.id.item_clear) {
                    clearBtn.performClick()
                }
                true
            }

            //click
            startStopBtn.setOnClickListener {
                val state = viewModel.uiStateLiveData.value
                if (state?.isRunning == true) {
                    viewModel.stopSensorsReading()
                } else viewModel.startSensorReading()
            }

            clearBtn.setOnClickListener {
                viewModel.clearReading()
            }
        }
    }

    override fun attachObserver() {
        super.attachObserver()

        viewModel.uiStateLiveData.observe(this) { uiState ->
            Timber.d("UI state $uiState")
            if (!isNetworkConnected && uiState.isRunning) {
                viewModel.stopSensorsReading()
                return@observe
            }

            if (uiState.isRunning) {
                binding.startStopBtn.text = getString(R.string.btn_stop)
                binding.startStopBtn.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.colorError)
                )
                binding.statusDotTV.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.colorRunning)
                    )
            } else {
                binding.startStopBtn.text = getString(R.string.btn_start)
                binding.startStopBtn.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.colorPrimary)
                )
                binding.statusDotTV.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.colorStopped)
                    )
            }

            // status and reading
            binding.statusTV.text = uiState.statusMessage
            binding.readingCountTV.text = "${uiState.readings.size} readings"

            // api responpses count
            binding.apiSuccessTV.text = "API Success (${uiState.apiSuccess})"
            binding.apiFailureTV.text = "API Failed (${uiState.apiError})"
            binding.apiResponseTV.text = "Last API call failure message: ${uiState.apiFailureMsg}"

            // visiblity based on value
            binding.readingRV.isVisible = !uiState.readings.isEmpty()
            binding.emptyTV.isVisible = uiState.readings.isEmpty()

            // submit new data due to DiffUtil computes the diff on a background thread
            adapter.submitList(uiState.readings)

            // if need to scroll top directly
            binding.readingRV.post {
                binding.readingRV.scrollToPosition(0)
            }
        }
    }
}