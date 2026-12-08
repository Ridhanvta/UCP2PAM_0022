package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernakKU

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val app = aplikasiTernakKU()
            AuthViewModel(
                repository = app.container.ternakRepository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = aplikasiTernakKU()
            DaftarHewanViewModel(
                repository = app.container.ternakRepository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = aplikasiTernakKU()
            DetailHewanViewModel(
                repository = app.container.ternakRepository
            )
        }
        initializer {
            val app = aplikasiTernakKU()
            FormHewanViewModel(
                repository = app.container.ternakRepository
            )
        }
    }
}

fun CreationExtras.aplikasiTernakKU(): AplikasiTernakKU =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernakKU)