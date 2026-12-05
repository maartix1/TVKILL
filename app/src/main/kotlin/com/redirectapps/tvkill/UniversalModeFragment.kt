package com.redirectapps.tvkill

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager

class UniversalModeFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.universal, container, false)
        updateMuteButton(view)
        return view
    }
    override fun onResume() {
        super.onResume()
        view?.let { updateMuteButton(it) }
    }
    private fun updateMuteButton(v: View) {
        val show = PreferenceManager.getDefaultSharedPreferences(requireContext()).getBoolean("show_mute", false)
        v.findViewById<View>(R.id.mute).visibility = if (show) View.VISIBLE else View.GONE
    }
}
