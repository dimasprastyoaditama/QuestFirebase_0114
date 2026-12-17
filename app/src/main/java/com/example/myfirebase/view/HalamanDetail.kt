package com.example.myfirebase.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.R
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiDetail
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repositorySiswa: RepositorySiswa,
    private val siswaId: Long
) : ViewModel() {
    var siswaState by mutableStateOf<Siswa?>(null)
        private set

    var isLoading by mutableStateOf(true)
        private set

    init {
        loadSiswa()
    }

    fun loadSiswa() {
        viewModelScope.launch {
            isLoading = true
            try {
                siswaState = repositorySiswa.getSatuSiswa(siswaId)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    suspend fun hapusSiswa() {
        repositorySiswa.hapusSatuSiswa(siswaId)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    siswaId: Long,
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    repositorySiswa: RepositorySiswa
) {
    val viewModel = remember { DetailViewModel(repositorySiswa, siswaId) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navigateToEditItem(siswaId.toInt()) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Siswa"
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (viewModel.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val siswa = viewModel.siswaState
                if (siswa != null) {
                    Column(
                        modifier = Modifier
                            .padding(dimensionResource(id = R.dimen.padding_large))
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
                            ) {
                                Text(text = "${stringResource(R.string.nama)}: ${siswa.nama}", style = MaterialTheme.typography.titleLarge)
                                Text(text = "${stringResource(R.string.alamat)}: ${siswa.alamat}", style = MaterialTheme.typography.titleMedium)
                                Text(text = "${stringResource(R.string.telpon)}: ${siswa.telpon}", style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        OutlinedButton(
                            onClick = { deleteConfirmationRequired = true },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Hapus")
                        }

                        if (deleteConfirmationRequired) {
                            AlertDialog(
                                onDismissRequest = { deleteConfirmationRequired = false },
                                title = { Text("Perhatian") },
                                text = { Text("Apakah Anda yakin ingin menghapus data siswa ini?") },
                                dismissButton = {
                                    TextButton(onClick = { deleteConfirmationRequired = false }) {
                                        Text("Tidak")
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        deleteConfirmationRequired = false
                                        coroutineScope.launch {
                                            viewModel.hapusSiswa()
                                            Toast.makeText(context, "Data siswa berhasil dihapus", Toast.LENGTH_SHORT).show()
                                            navigateBack()
                                        }
                                    }) {
                                        Text("Ya")
                                    }
                                }
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Data siswa tidak ditemukan.")
                    }
                }
            }
        }
    }
}