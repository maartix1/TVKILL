/**
 * Ported to modern Kotlin + AndroidX + Material
 * Original Copyright (C) 2015-2018 Sebastian Kappes
 * GPLv3
 */
package com.redirectapps.tvkill

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.hardware.ConsumerIrManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.redirectapps.tvkill.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    companion object {
        var repetitiveModeBrand: Int = 0
        var progressDialog: ProgressDialog? = null

        fun isRepetitiveModeRunning(): Boolean {
            val status = TransmitService.status.value
            return status != null && status.request.forever
        }

        fun kill(context: Context, button: Char) {
            if (isRepetitiveModeRunning()) {
                repetitiveModeActiveDialog(context)
                return
            }
            val dialog = getProgressDialog(context, false)
            progressDialog = dialog
            try { dialog.show() } catch (_: Exception) { }
            Thread {
                when (button) {
                    'o' -> TransmitService.executeRequest(TransmitServiceSendRequest(TransmitServiceAction.Off, false, null), context)
                    'm' -> TransmitService.executeRequest(TransmitServiceSendRequest(TransmitServiceAction.Mute, false, null), context)
                }
            }.start()
        }

        fun getProgressDialog(context: Context, singlePattern: Boolean): ProgressDialog {
            if (singlePattern) return ProgressDialog.show(
                context,
                context.getString(R.string.pd_transmission_in_progress),
                context.getString(R.string.pd_please_wait),
                true,
                false
            )
            return ProgressDialog(context).apply {
                setProgressStyle(ProgressDialog.STYLE_HORIZONTAL)
                max = BrandContainer.allBrands.size
                setTitle(context.getString(R.string.pd_transmission_in_progress))
                setMessage(context.getString(R.string.pd_please_wait))
                setCancelable(true)
                setOnCancelListener { TransmitService.executeRequest(TransmitServiceCancelRequest, context) }
            }
        }

        fun repetitiveModeActiveDialog(context: Context) {
            AlertDialog.Builder(context)
                .setCancelable(true)
                .setTitle(R.string.mode_running)
                .setMessage(R.string.dialog_running_body)
                .setPositiveButton(R.string.dialog_running_stop_mode) { _, _ ->
                    TransmitService.executeRequest(TransmitServiceCancelRequest, context)
                }
                .setNegativeButton(R.string.cancel) { d, _ -> d.dismiss() }
                .show()
        }
    }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED
        setupTabs()
        val ir = getSystemService(CONSUMER_IR_SERVICE) as? ConsumerIrManager
        if (ir?.hasIrEmitter() == true) {
            Toast.makeText(this, R.string.toast_found, Toast.LENGTH_SHORT).show()
        } else {
            AlertDialog.Builder(this)
                .setCancelable(false)
                .setTitle(R.string.blaster_dialog_title)
                .setMessage(R.string.blaster_dialog_body)
                .setPositiveButton(R.string.ok) { _, _ -> finish() }
                .setNeutralButton(R.string.learn_more) { _, _ ->
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.blaster_dialog_more_blaster_url))))
                    finish()
                }
                .show()
        }
        if (savedInstanceState == null) showFragment(UniversalModeFragment(), "1")
    }

    private fun setupTabs() {
        binding.tabLayout.apply {
            addTab(newTab().setText(R.string.menu_specific_devices).setTag(IndividualRemoteFragment()))
            addTab(newTab().setText(R.string.menu_universal_mode).setTag(UniversalModeFragment()), true)
            addTab(newTab().setText(R.string.menu_repetitive_mode).setTag(RepetitiveModeFragment()))
            tabGravity = TabLayout.GRAVITY_FILL
            tabMode = TabLayout.MODE_FIXED
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    (tab.tag as? Fragment)?.let { showFragment(it, tab.position.toString()) }
                }
                override fun onTabUnselected(tab: TabLayout.Tab) {}
                override fun onTabReselected(tab: TabLayout.Tab) {}
            })
        }
    }

    private fun showFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment, tag).commit()
    }

    fun off(v: View) = kill(this, 'o')
    fun mute(v: View) = kill(this, 'm')
    fun openSettings(v: View) { startActivity(Intent(this, PreferencesActivity::class.java)) }

    fun showHelp(v: View) {
        val tag = supportFragmentManager.findFragmentById(R.id.fragment_container)?.tag
        val (title, msg) = when (tag) {
            "0" -> R.string.menu_specific_devices to R.string.help_individual_mode
            "1" -> R.string.menu_universal_mode to R.string.help_universal_mode
            "2" -> R.string.menu_repetitive_mode to R.string.help_repetitive_mode
            else -> R.string.app_name to R.string.help_universal_mode
        }
        AlertDialog.Builder(this).setTitle(title).setMessage(msg)
            .setPositiveButton(R.string.got_it) { d, _ -> d.dismiss() }.show()
    }

    override fun onDestroy() {
        TransmitService.executeRequest(TransmitServiceCancelRequest, this)
        super.onDestroy()
    }
}
