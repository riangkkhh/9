package com.settingshub.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EntryAdapter(
    private val onTile: (Entry.Tile) -> Unit,
    private val onAppSettings: (String) -> Unit,
    private val onAppOpen: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var items: List<Entry> = emptyList()
        private set

    fun submit(list: List<Entry>) {
        items = list
        notifyDataSetChanged()
    }

    companion object {
        const val T_HEADER = 0
        const val T_TILE = 1
        const val T_APP = 2
    }

    override fun getItemViewType(position: Int) = when (items[position]) {
        is Entry.Header -> T_HEADER
        is Entry.Tile -> T_TILE
        is Entry.App -> T_APP
    }

    override fun getItemCount() = items.size

    class HeaderVH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.title)
    }

    class TileVH(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.icon)
        val title: TextView = v.findViewById(R.id.title)
        val sub: TextView = v.findViewById(R.id.sub)
    }

    class AppVH(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.appIcon)
        val name: TextView = v.findViewById(R.id.appName)
        val open: ImageButton = v.findViewById(R.id.btnOpen)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return when (viewType) {
            T_HEADER -> HeaderVH(inf.inflate(R.layout.item_header, parent, false))
            T_TILE -> TileVH(inf.inflate(R.layout.item_tile, parent, false))
            else -> AppVH(inf.inflate(R.layout.item_app, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val e = items[position]) {
            is Entry.Header -> (holder as HeaderVH).title.text = e.title
            is Entry.Tile -> {
                val h = holder as TileVH
                h.icon.setImageResource(e.icon)
                h.title.text = e.title
                h.sub.text = e.sub
                h.itemView.setOnClickListener { onTile(e) }
            }
            is Entry.App -> {
                val h = holder as AppVH
                h.name.text = e.label
                try {
                    h.icon.setImageDrawable(h.itemView.context.packageManager.getApplicationIcon(e.pkg))
                } catch (_: Exception) {
                    h.icon.setImageResource(R.drawable.ic_apps)
                }
                h.itemView.setOnClickListener { onAppSettings(e.pkg) }
                h.open.setOnClickListener { onAppOpen(e.pkg) }
            }
        }
    }
}
