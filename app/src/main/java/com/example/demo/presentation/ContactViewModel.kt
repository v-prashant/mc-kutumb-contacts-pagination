package com.example.demo.presentation

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.data.ContactItem
import com.example.demo.data.ContactRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val repo: ContactRepo
): ViewModel() {

    private val _contacts = mutableStateOf<UIState<List<ContactItem>>>(UIState.Success(emptyList()))
    val contacts: State<UIState<List<ContactItem>>> = _contacts
    private val allContacts = ArrayList<ContactItem>()

    private var pageNo = 1
    private var isLoading = false

    fun getContacts() {
        Log.d("Contacts", "1")
        if(isLoading) return
        isLoading = true
        Log.d("Contacts", "2")
        if(pageNo == 1){
            _contacts.value = UIState.Loading
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("Contacts", "3")
                val res = repo.getContacts(pageNo = pageNo)
                allContacts.addAll(res)
                _contacts.value = UIState.Success(allContacts.toList())
                pageNo++
                isLoading = false
            } catch (ex: Exception) {
                _contacts.value = UIState.Error("Unexpected error")
                Log.d("Contacts", ex.stackTraceToString())
                isLoading = false
            }
        }
    }

    fun onQuerySubmit(query: String) {
        Log.d("Contacts", query)
        if(query.isBlank()) {
            Log.d("Contacts", "is blank")
            _contacts.value = UIState.Success(allContacts.toList())
            return
        }

        val filteredList = allContacts.filter { contacts->
            contacts.name.startsWith(query, ignoreCase = true)
        }.sortedBy { item->
            item.name.lowercase()
        }

        _contacts.value = UIState.Success(filteredList)
    }

}