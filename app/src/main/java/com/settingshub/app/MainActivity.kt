package com.settingshub.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: EntryAdapter
    private lateinit var search: EditText
    private var all: List<Entry> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        search = findViewById(R.id.search)
        adapter = EntryAdapter(
            onTile = { launch(it.intents) },
            onAppSettings = { launch(listOf(Catalog.appDetails(it))) },
            onAppOpen = { pkg ->
                val i = packageManager.getLaunchIntentForPackage(pkg)
                if (i != null) launch(listOf(i)) else toast("לא ניתן לפתוח את האפליקציה")
            }
        )

        val lm = GridLayoutManager(this, 2)
        lm.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                if (adapter.getItemViewType(position) == EntryAdapter.T_TILE) 1 else 2
        }
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = lm
            adapter = this@MainActivity.adapter
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = applyFilter()
        })
    }

    override fun onResume() {
        super.onResume()
        all = Catalog.build(this)
        applyFilter()
    }

    private fun applyFilter() {
        val q = search.text.toString().trim().lowercase()
        if (q.isEmpty()) {
            adapter.submit(all)
            return
        }
        val out = mutableListOf<Entry>()
        var pending: Entry.Header? = null
        for (e in all) {
            when (e) {
                is Entry.Header -> pending = e
                is Entry.Tile -> if (e.title.lowercase().contains(q) || e.sub.lowercase().contains(q)) {
                    pending?.let { out += it; pending = null }
                    out += e
                }
                is Entry.App -> if (e.label.lowercase().contains(q) || e.pkg.contains(q)) {
                    pending?.let { out += it; pending = null }
                    out += e
                }
            }
        }
        adapter.submit(out)
    }

    private fun launch(intents: List<Intent>) {
        for (i in intents) {
            try {
                startActivity(i)
                return
            } catch (_: Exception) {
            }
        }
        toast("האפשרות הזו לא נתמכת במכשיר שלך")
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
