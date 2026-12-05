package com.redirectapps.tvkill

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.ListFragment

class IndividualRemoteFragment : ListFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.individualremote, container, false)
        listAdapter = CustomAdapter(requireContext(), BrandContainer.allBrands)
        return view
    }
}
