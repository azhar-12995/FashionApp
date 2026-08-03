package com.example.imageapitask

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.assertion.ViewAssertions
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.imageapitask.ui.MainActivity
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FileUploadApiTest {
    @Before
    fun setUp() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
        ActivityScenario.launch<MainActivity>(intent)
    }

    @Test
    fun testFileUpload() {
        Espresso.onView(ViewMatchers.withId(R.id.btnUpload)).perform(ViewActions.click())

        // Check if a success message or a UI element indicating the file upload completion is displayed
        Espresso.onView(ViewMatchers.withText("File Uploaded Successfully")).check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
    }
}