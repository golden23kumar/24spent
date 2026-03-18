package com.example.money

import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import com.example.money.work.UpiPermission
import com.example.money.work.UpiRefreshScheduler
import com.example.money.widget.UpiWidgetUpdater

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (UpiPermission.hasSmsPermission(this)) {
            openList()
            return
        }

        setContentView(R.layout.activity_main_permission)
        findViewById<Button>(R.id.btnGrant).setOnClickListener {
            requestSmsPermission()
        }
    }

    private fun requestSmsPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                android.Manifest.permission.READ_SMS,
                android.Manifest.permission.RECEIVE_SMS,
            ),
            REQ_SMS,
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQ_SMS) return

        val granted = UpiPermission.hasSmsPermission(this)
        if (granted) {
            UpiRefreshScheduler.ensurePeriodicScheduled(this)
            UpiRefreshScheduler.enqueueImmediate(this)
            UpiWidgetUpdater.updateAll(this)
            openList()
        } else {
            UpiWidgetUpdater.updateAll(this)
        }
    }

    private fun openList() {
        startActivity(android.content.Intent(this, TransactionListActivity::class.java))
        finish()
    }

    companion object {
        private const val REQ_SMS = 1001
    }
}