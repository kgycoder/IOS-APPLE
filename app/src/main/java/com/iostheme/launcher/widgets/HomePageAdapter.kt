package com.iostheme.launcher.widgets

import android.content.Context
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.iostheme.launcher.R
import com.iostheme.launcher.utils.AppInfo
import com.iostheme.launcher.utils.IOSAnimator

class HomePageAdapter(
    private val context: Context,
    private var pages: List<List<AppInfo>>,
    private val onAppClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<HomePageAdapter.PageViewHolder>() {

    private var editMode = false

    inner class PageViewHolder(val recycler: RecyclerView) : RecyclerView.ViewHolder(recycler)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val rv = RecyclerView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            layoutManager = GridLayoutManager(context, 4)
            overScrollMode = RecyclerView.OVER_SCROLL_NEVER
        }
        return PageViewHolder(rv)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val pageApps = pages[position]
        holder.recycler.adapter = AppIconAdapter(context, pageApps, editMode, onAppClick)
    }

    override fun getItemCount() = pages.size

    fun setEditMode(enabled: Boolean) {
        editMode = enabled
        notifyDataSetChanged()
    }

    fun isEditMode() = editMode

    fun updatePages(newPages: List<List<AppInfo>>) {
        pages = newPages
        notifyDataSetChanged()
    }
}

class AppIconAdapter(
    private val context: Context,
    private val apps: List<AppInfo>,
    private val editMode: Boolean,
    private val onAppClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppIconAdapter.IconViewHolder>() {

    inner class IconViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: android.widget.ImageView = view.findViewById(R.id.ivAppIcon)
        val tvLabel: TextView = view.findViewById(R.id.tvAppLabel)
        val root: View = view
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IconViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_app_icon, parent, false)
        return IconViewHolder(view)
    }

    override fun onBindViewHolder(holder: IconViewHolder, position: Int) {
        val app = apps[position]
        holder.ivIcon.setImageDrawable(app.icon)
        holder.tvLabel.text = app.label
        holder.root.setOnClickListener { onAppClick(app) }
        IOSAnimator.applyIconPressAnimation(holder.root)
        if (editMode) IOSAnimator.startWiggle(holder.root)
        else IOSAnimator.stopWiggle(holder.root)
    }

    override fun getItemCount() = apps.size
}
