package com.redirectapps.tvkill

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.preference.PreferenceManager

class CustomAdapter(context: Context, brands: Array<Brand>) :
    ArrayAdapter<Brand>(context, R.layout.list_item, brands) {

    private val muteEnabled = PreferenceManager.getDefaultSharedPreferences(context)
        .getBoolean("show_mute", false)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val listItem = LayoutInflater.from(context).inflate(R.layout.list_item, parent, false)
        val brand = getItem(position) ?: return listItem
        listItem.findViewById<TextView>(R.id.designation).text = brand.designation
        listItem.findViewById<Button>(R.id.individualOff).setOnClickListener {
            if (MainActivity.isRepetitiveModeRunning()) MainActivity.repetitiveModeActiveDialog(context)
            else {
                val dialog = MainActivity.getProgressDialog(context, true)
                Thread { brand.kill(context); dialog.dismiss() }.start()
            }
        }
        if (muteEnabled) {
            val muteBtn = listItem.findViewById<Button>(R.id.individualMute)
            muteBtn.visibility = View.VISIBLE
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f)
            muteBtn.layoutParams = params
            listItem.findViewById<Button>(R.id.individualOff).layoutParams = params
            muteBtn.setText(R.string.mute)
            muteBtn.setOnClickListener {
                if (MainActivity.isRepetitiveModeRunning()) MainActivity.repetitiveModeActiveDialog(context)
                else {
                    val dialog = MainActivity.getProgressDialog(context, true)
                    Thread { brand.mute(context); dialog.dismiss() }.start()
                }
            }
        }
        return listItem
    }
}
