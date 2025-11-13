package com.example.asynchronouskotlincoroutine

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.example.asynchronouskotlincoroutine.databinding.ActivityMainBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding // استفاده از ViewBinding

    // شبیه‌سازی سرویس‌های شبکه/داده
    private val userService = UserService()
    private val settingsService = SettingsService()
    private val analyticsService = AnalyticsService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLoad.setOnClickListener {
            loadUserDataSequentially()
        }
    }

    private fun loadUserDataSequentially() {
        // نمایش وضعیت شروع
        updateStatus("در حال بارگذاری اطلاعات کاربر...")

        // اجرای ترتیبی عملیات‌ها در viewModelScope (یا lifecycleScope)
        lifecycleScope.launch {
            try {
                // 🔹 مرحله ۱: دریافت اطلاعات کاربر
                val user = userService.fetchUser()
                updateStatus("✅ کاربر دریافت شد: ${user.name}")

                delay(500) // فقط برای دیدن بهتر تغییرات — در واقعیت نیازی نیست

                // 🔹 مرحله ۲: دریافت تنظیمات
                val settings = settingsService.fetchSettings(user.id)
                updateStatus("✅ تنظیمات بارگذاری شد: تم = ${settings.theme}")

                delay(500)

                // 🔹 مرحله ۳: ثبت لاگ ورود (analytics)
                analyticsService.logSignIn(user.id)
                updateStatus("✅ ورود کاربر ثبت شد.")

                // 🔹 پایان موفق
                binding.textView.append("\n✅ همه مراحل با موفقیت انجام شد!")
            } catch (e: Exception) {
                updateStatus("❌ خطا: ${e.message}")
            }
        }
    }

    // ✅ به‌روزرسانی UI با اطمینان از اجرا در Main Thread
    private fun updateStatus(message: String) {
        // `lifecycleScope.launch` خودش در Main Dispatcher اجرا می‌شود (پیش‌فرض در اندروید)
        binding.textView.append("\n$message")
    }

    // --- شبیه‌سازی سرویس‌ها (در واقعیت از Retrofit یا Room استفاده می‌شود) ---
    class UserService {
        suspend fun fetchUser(): User {
            delay(800) // شبیه‌سازی تأخیر شبکه
            return User(1, "علی رضایی")
        }
    }

    class SettingsService {
        suspend fun fetchSettings(userId: Int): Settings {
            delay(600)
            return Settings("dark", "fa")
        }
    }

    class AnalyticsService {
        suspend fun logSignIn(userId: Int) {
            delay(300)
            // فقط شبیه‌سازی
        }
    }

    // --- مدل‌های داده ---
    data class User(val id: Int, val name: String)
    data class Settings(val theme: String, val language: String)
}