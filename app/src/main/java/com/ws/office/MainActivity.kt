package com.ws.office

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OfficeHome { uri -> openFile(uri) } }
    }
    private fun openFile(uri: Uri) {
        val mime = contentResolver.getType(uri) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try { startActivity(Intent.createChooser(intent, "فتح باستخدام")) }
        catch (_: Exception) { }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeHome(onOpen: (Uri) -> Unit) {
    var selected by remember { mutableStateOf("الكل") }
    var recent by remember { mutableStateOf(listOf<Pair<String, Uri>>()) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val name = it.lastPathSegment?.substringAfterLast('/') ?: "ملف جديد"
            recent = listOf(name to it) + recent.filterNot { item -> item.second == it }
            onOpen(it)
        }
    }
    val categories = listOf("الكل", "PDF", "Word", "Excel", "PowerPoint", "صور")
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF3157D5), secondary = Color(0xFF16A6A0), background = Color(0xFFF5F6FA))) {
        Scaffold(containerColor = Color(0xFFF5F6FA), topBar = {
            TopAppBar(title = {
                Column {
                    Text("W*S Office", fontWeight = FontWeight.ExtraBold, fontSize = 23.sp, color = Color(0xFF17234A))
                    Text("قارئ ملفاتك في مكان واحد", fontSize = 12.sp, color = Color.Gray)
                }
            }, actions = { IconButton(onClick = { picker.launch(arrayOf("*/*")) }) { Icon(Icons.Default.Search, "بحث") } })
        }, floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { picker.launch(arrayOf("*/*")) }, containerColor = Color(0xFF3157D5), contentColor = Color.White, icon = { Icon(Icons.Default.Add, null) }, text = { Text("فتح ملف") })
        }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF263F9E)), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp)) {
                            Text("كل مستنداتك، بسهولة", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text("افتح ملفات PDF وOffice والصور والملفات النصية من هاتفك.", color = Color(0xFFDCE4FF), fontSize = 13.sp)
                            Spacer(Modifier.height(18.dp))
                            Button(onClick = { picker.launch(arrayOf("*/*")) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF263F9E))) {
                                Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("استعراض الملفات")
                            }
                        }
                    }
                }
                item { Text("التصنيفات", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF17234A)) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        categories.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                row.forEach { category ->
                                    Surface(
                                        modifier = Modifier.weight(1f).clickable { selected = category; picker.launch(arrayOf("*/*")) },
                                        shape = RoundedCornerShape(14.dp), color = if (selected == category) Color(0xFFE2E9FF) else Color.White
                                    ) { Box(Modifier.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                                        Text(category, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF263F9E))
                                    } }
                                }
                                repeat(3-row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                item { Text("الملفات الأخيرة", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF17234A)) }
                if (recent.isEmpty()) item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Description, null, tint = Color(0xFF8B98B8), modifier = Modifier.size(38.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("لا توجد ملفات مفتوحة بعد", color = Color.Gray)
                            Text("اضغط «فتح ملف» للبدء", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                } else items(recent) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onOpen(item.second) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.InsertDriveFile, null, tint = Color(0xFF3157D5))
                            Spacer(Modifier.width(12.dp)); Text(item.first, modifier = Modifier.weight(1f), maxLines = 1)
                            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                        }
                    }
                }
                item { Spacer(Modifier.height(70.dp)) }
            }
        }
    }
}
