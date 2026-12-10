package com.example.week2.test

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme

class TemplateSearchActivity : AppCompatActivity() {
    private val vm : TemplateSearchViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                TemplateSearch(
                    vm = vm,
                    queryAction = {
                        vm.search(it)
                    },
                    importAction = {importTemplate(it)},
                    toDetail = {
                        toDetail(it)
                    }
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
    }
    fun toDetail(tid: Long){
        val fragment: DetailFragment = if(tid == 0L){
            DetailFragment()
        }else{
            DetailFragment.edit(tid)
        }
        supportFragmentManager.beginTransaction()
            .add(android.R.id.content,fragment)
            .commit()
    }
    private fun importTemplate(task: Task){
        val intent = Intent()
        intent.putExtra("title",task.title)
        intent.putExtra("description",task.description)
        setResult(RESULT_OK,intent)
        finish()
    }
}
