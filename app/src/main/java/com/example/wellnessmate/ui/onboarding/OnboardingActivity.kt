package com.example.wellnessmate.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.wellnessmate.R
import com.example.wellnessmate.databinding.ActivityOnboardingBinding
import com.example.wellnessmate.ui.login.LoginActivity
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val onboardingItems = listOf(
            OnboardingItem("Welcome to Wellness Mate", "Your journey to a healthier life starts here!", R.drawable.onboarding_one),
            OnboardingItem("Discover Features", "Track your progress and stay motivated!", R.drawable.onboarding_two),
            OnboardingItem("Get Started", "Ready to begin? Let's go!", R.drawable.onboarding_three)
        )

        val adapter = OnboardingAdapter(this, onboardingItems)
        binding.viewPager2.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager2) { _, _ -> }.attach()

        // Manage button visibility based on page
        binding.viewPager2.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == onboardingItems.size - 1) {
                    binding.btnNext.visibility = View.GONE
                    binding.btnGetStarted.visibility = View.VISIBLE
                } else {
                    binding.btnNext.visibility = View.VISIBLE
                    binding.btnGetStarted.visibility = View.GONE
                }
            }
        })

        binding.btnNext.setOnClickListener {
            if (binding.viewPager2.currentItem + 1 < adapter.itemCount) {
                binding.viewPager2.currentItem = binding.viewPager2.currentItem + 1
            }
        }

        binding.btnGetStarted.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}