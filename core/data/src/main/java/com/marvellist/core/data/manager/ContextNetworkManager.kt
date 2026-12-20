package com.marvellist.core.data.manager

import android.content.Context
import android.net.ConnectivityManager
import com.marvellist.core.domain.manager.NetworkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ContextNetworkManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) : NetworkManager {

    override fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = cm.activeNetworkInfo
        return activeNetwork != null && activeNetwork.isConnected
    }
}
