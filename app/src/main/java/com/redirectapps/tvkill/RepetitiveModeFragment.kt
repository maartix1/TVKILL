package com.redirectapps.tvkill

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.fragment.app.Fragment

class RepetitiveModeFragment : Fragment(), AdapterView.OnItemSelectedListener {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.repetitive_mode, container, false)
        val spinner = view.findViewById<Spinner>(R.id.repetitiveBrandChooser)
        val options = mutableListOf(getString(R.string.allBrands))
        BrandContainer.allBrands.forEach { options.add(it.designation.uppercase()) }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = this
        return view
    }

    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        MainActivity.repetitiveModeBrand = position
    }
    override fun onNothingSelected(parent: AdapterView<*>?) {}
}
