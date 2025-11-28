package com.example.demo.presentation.screen

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.demo.presentation.ContactViewModel
import com.example.demo.presentation.UIState
import com.example.demo.presentation.component.ContactRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(modifier: Modifier) {

    val vm: ContactViewModel = hiltViewModel()
    val res = vm.contacts.value
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted->
        if(isGranted){
            vm.getContacts()
        }else{
            Toast.makeText(context, "Permission is not allowed", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if(ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            vm.getContacts()
        } else {
            permissionLauncher.launch(
                Manifest.permission.READ_CONTACTS
            )
        }
    }

    val query  = rememberSaveable() { mutableStateOf("") }

    when(res){
        is UIState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                CircularProgressIndicator()
            }
        }
        is UIState.Success -> {
            Column(
                modifier = modifier.fillMaxSize()
            ) {
                SearchBar(
                    inputField = {
                        SearchBarDefaults.InputField(
                            query = query.value,
                            onQueryChange = {
                                query.value = it
                                vm.onQuerySubmit(query = query.value)
                            },
                            onSearch = {

                            },
                            expanded = true,
                            onExpandedChange = {},
                            placeholder = {
                                Text(text = "Search Contact...")
                            },
                        )
                    },
                    expanded = false,
                    onExpandedChange = {},
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {

                }
                LazyColumn{
                    itemsIndexed(res.data) { ind, item->
                        ContactRow(item = item)
                        if(ind == res.data.size-1 && query.value.isBlank()){
                            LaunchedEffect(Unit) {
                                vm.getContacts()
                            }
                        }
                    }
                }

            }

        }
        is UIState.Error -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                Text(text = res.msg)
            }
        }
    }
}