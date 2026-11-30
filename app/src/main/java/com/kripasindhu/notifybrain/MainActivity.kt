package com.kripasindhu.notifybrain
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
@HiltViewModel class BrainViewModel @Inject constructor(private val repo: NoticeRepository): ViewModel() {
 val notices = repo.notices.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
 fun delete(id: String) { viewModelScope.launch { repo.delete(id) } }
 fun clear() { viewModelScope.launch { repo.clear() } }
}
@AndroidEntryPoint class MainActivity : ComponentActivity() {
 private val vm: BrainViewModel by viewModels()
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MaterialTheme { BrainScreen(vm) { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } } } }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun BrainScreen(vm: BrainViewModel, grant: () -> Unit) {
 val notices by vm.notices.collectAsStateWithLifecycle()
 var tab by rememberSaveable { mutableIntStateOf(0) }
 var query by rememberSaveable { mutableStateOf("") }
 var category by rememberSaveable { mutableStateOf("All") }
 var confirm by remember { mutableStateOf(false) }
 val categories = listOf("All", "Urgent", "Important", "Promotions", "Other")
 val filtered = notices.filter { (category == "All" || it.category == category) && "${it.title} ${it.message} ${it.app}".contains(query, true) }
 Scaffold(topBar = { TopAppBar(title = { Text("NotifyBrain") }, actions = { TextButton(onClick = { confirm = true }) { Text("Clear history") } }) }, bottomBar = { NavigationBar { listOf("Dashboard", "Smart Inbox").forEachIndexed { index, name -> NavigationBarItem(selected = tab == index, onClick = { tab = index }, icon = { Text(if(index == 0) "▦" else "≡") }, label = { Text(name) }) } } }) { padding ->
 LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
 item { Text("Notification access is optional. Captured text stays on this device."); TextButton(onClick = grant) { Text("Manage notification access") } }
 if (tab == 0) {
 item { Text("Your notification overview", style = MaterialTheme.typography.headlineSmall); Text("${notices.size} saved notifications") }
 items(categories.drop(1)) { c -> ElevatedCard(onClick = { category = c; query = ""; tab = 1 }, modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text(c); Text(notices.count { it.category == c }.toString(), style = MaterialTheme.typography.headlineMedium) } } }
 item { Text("Needs attention", style = MaterialTheme.typography.titleLarge) }
 items(notices.filter { it.category in listOf("Urgent", "Important") }.take(5), key = { it.id }) { NoticeCard(it, vm::delete) }
 } else {
 item { OutlinedTextField(query, { query = it }, label = { Text("Search notifications") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
 item { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(categories) { c -> FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) }) } } }
 if (filtered.isEmpty()) item { Text("No matching notifications") }
 items(filtered, key = { it.id }) { NoticeCard(it, vm::delete) }
 }
 }
 }
 if(confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Clear saved notifications?") }, text = { Text("This removes local history, not system notifications.") }, confirmButton = { TextButton(onClick = { vm.clear(); confirm = false }) { Text("Clear") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}
@Composable fun NoticeCard(n: Notice, delete: (String) -> Unit) { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { Text(n.category, color = MaterialTheme.colorScheme.primary); Text(n.title.ifBlank { n.app }, style = MaterialTheme.typography.titleMedium); Text(n.message); Text("${n.app} · ${DateFormat.getDateTimeInstance().format(Date(n.time))}", style = MaterialTheme.typography.bodySmall); TextButton(onClick = { delete(n.id) }) { Text("Delete from history") } } } }