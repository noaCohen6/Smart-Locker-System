package com.example.smartlockersystem.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.smartlockersystem.utils.CurrentUserStore



class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    val username = MutableLiveData<String>()
    val userNameFirst = MutableLiveData<String>()
    val userNameLast  = MutableLiveData<String>()

    init {
            val user = CurrentUserStore.loadUser(getApplication())
            username.value = "${user?.firstName} ${user?.lastName}"
            userNameFirst.value = user?.firstName
            userNameLast.value  = user?.lastName
    }

    fun refreshFromPrefs() {
        val user = CurrentUserStore.loadUser(getApplication())
        username.value = if (user != null) {
            "${user.firstName} ${user.lastName}"
        } else {
            ""
        }
    }
}