package io.github.tuxlux40.unitrigger.pickers

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import io.github.tuxlux40.unitrigger.R
import io.github.tuxlux40.unitrigger.applyInsets
import io.github.tuxlux40.unitrigger.databinding.ActivityRecyclerviewBinding
import io.github.tuxlux40.unitrigger.databinding.ListItemBinding

abstract class BasePickerActivity : AppCompatActivity() {

    lateinit var adapter: ActivityInfoAdapter
    protected lateinit var binding: ActivityRecyclerviewBinding
    var headerItem: ActivityInfo? = null

    abstract fun onItemClick(item: ActivityInfo)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityRecyclerviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        applyInsets(binding.root)

        adapter = ActivityInfoAdapter(this) { onItemClick(it) }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    fun setLoading(enabled: Boolean) {
        binding.progressBar.visibility = if (enabled) View.VISIBLE else View.INVISIBLE
    }

    fun setHeader(item: ActivityInfo) {
        headerItem = item
        binding.headerTitle.visibility = View.VISIBLE
        binding.header.root.visibility = View.VISIBLE
        val header: ListItemBinding = binding.header
        header.label.text = item.loadLabel(packageManager)
        header.subtitle.text = getString(R.string.default_activity)
        header.image.setImageDrawable(item.loadIcon(packageManager))
        header.root.setOnClickListener { onItemClick(item) }
    }

    fun setListItems(items: Array<ActivityInfo>) {
        adapter.items = items
        adapter.notifyDataSetChanged()
        binding.emptyText.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }
}
