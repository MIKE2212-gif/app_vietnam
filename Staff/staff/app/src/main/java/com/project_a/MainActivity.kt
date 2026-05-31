package com.project_a

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

import com.project_a.Insertfile.InsertFoodList

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val inserter = InsertFoodList()
        inserter.insertAll()
    }
}