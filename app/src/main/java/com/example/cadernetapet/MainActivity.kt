package com.example.cadernetapet

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

// Modelo de dados do registo do Pet
data class RegistroPet(
    val nomePet: String,
    val especie: String,
    val vacina: String,
    val dataAplicacao: String
)

// Classe responsável pela persistência com SharedPreferences
class PetStorage(context: Context) {
    private val prefs = context.getSharedPreferences("caderneta_pet_prefs", Context.MODE_PRIVATE)

    fun salvarRegistros(lista: List<RegistroPet>) {
        val jsonArray = JSONArray()
        lista.forEach { item ->
            val obj = JSONObject().apply {
                put("nomePet", item.nomePet)
                put("especie", item.especie)
                put("vacina", item.vacina)
                put("dataAplicacao", item.dataAplicacao)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("lista_pets", jsonArray.toString()).apply()
    }

    fun carregarRegistros(): List<RegistroPet> {
        val jsonString = prefs.getString("lista_pets", null) ?: return emptyList()
        val lista = mutableListOf<RegistroPet>()
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            lista.add(
                RegistroPet(
                    nomePet = obj.getString("nomePet"),
                    especie = obj.getString("especie"),
                    vacina = obj.getString("vacina"),
                    dataAplicacao = obj.getString("dataAplicacao")
                )
            )
        }
        return lista
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CadernetaPetApp()
                }
            }
        }
    }
}

@Composable
fun CadernetaPetApp() {
    val context = LocalContext.current
    val storage = remember { PetStorage(context) }

    // Carrega os dados guardados ao abrir a aplicação
    var listaRegistros by remember { mutableStateOf(storage.carregarRegistros()) }
    var telaAtual by remember { mutableStateOf("lista") }

    if (telaAtual == "lista") {
        TelaListaPets(
            registros = listaRegistros,
            onIrParaCadastro = { telaAtual = "cadastro" }
        )
    } else {
        TelaCadastroPet(
            onSalvar = { novoRegistro ->
                val novaLista = listaRegistros + novoRegistro
                listaRegistros = novaLista
                storage.salvarRegistros(novaLista) // Grava permanentemente
                telaAtual = "lista"
            },
            onVoltar = { telaAtual = "lista" }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaListaPets(
    registros: List<RegistroPet>,
    onIrParaCadastro: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Caderneta Pet - Vacinas", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onIrParaCadastro
            ) {
                Text("+ Novo Registro", fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Histórico de Vacinas e Cuidados (${registros.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (registros.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum registo guardado ainda.\nClique em '+ Novo Registro' para começar.",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(registros) { pet ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "${pet.nomePet} (${pet.especie})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Vacina/Cuidado: ${pet.vacina}")
                                Text(
                                    text = "Data de aplicação: ${pet.dataAplicacao}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaCadastroPet(
    onSalvar: (RegistroPet) -> Unit,
    onVoltar: () -> Unit
) {
    var nomePet by remember { mutableStateOf("") }
    var especie by remember { mutableStateOf("") }
    var vacina by remember { mutableStateOf("") }
    var dataAplicacao by remember { mutableStateOf("") }
    var mensagemErro by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Novo Registro de Vacina") },
                navigationIcon = {
                    TextButton(onClick = onVoltar) {
                        Text("← Voltar", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nomePet,
                onValueChange = { nomePet = it; mensagemErro = "" },
                label = { Text("Nome do Pet *") },
                placeholder = { Text("Ex: Thor") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = especie,
                onValueChange = { especie = it },
                label = { Text("Espécie / Raça") },
                placeholder = { Text("Ex: Cão - Labrador") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = vacina,
                onValueChange = { vacina = it; mensagemErro = "" },
                label = { Text("Vacina ou Medicamento *") },
                placeholder = { Text("Ex: Vacina V10 / Vermífugo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = dataAplicacao,
                onValueChange = { dataAplicacao = it; mensagemErro = "" },
                label = { Text("Data da Aplicação *") },
                placeholder = { Text("Ex: 27/11/2026") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (mensagemErro.isNotEmpty()) {
                Text(
                    text = mensagemErro,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (nomePet.isBlank() || vacina.isBlank() || dataAplicacao.isBlank()) {
                        mensagemErro = "Preencha os campos obrigatórios (*): Nome, Vacina e Data."
                    } else {
                        val especieFinal = especie.ifBlank { "Não informada" }
                        onSalvar(
                            RegistroPet(
                                nomePet = nomePet.trim(),
                                especie = especieFinal.trim(),
                                vacina = vacina.trim(),
                                dataAplicacao = dataAplicacao.trim()
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Salvar Registro")
            }
        }
    }
}