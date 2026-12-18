package com.nyx.injector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg      = Color(0xFF07060B)
private val Card    = Color(0xFF120F1A)
private val Purple  = Color(0xFF5A2C91)
private val Accent  = Color(0xFF9B5DE5)
private val TextHi  = Color(0xFFFFFFFF)
private val TextLo  = Color(0xFF8A8A9A)

class MainActivity : ComponentActivity() {

    private val proxy = ProxyServer(8080)
    private var adbState by mutableStateOf("HUBUNGKAN")
    private var log by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ShizukuManager.init { ok ->
            adbState = if (ok) "CONECTADO" else "HUBUNGKAN"
            log = "shizuku: ${if (ok) "ok" else "negado"}"
        }
        setContent {
            MaterialTheme {
                Surface(color = Bg) {
                    Screen(
                        adbState = adbState,
                        log = log,
                        onConnect = {
                            adbState = "VERIFICANDO..."
                            Thread {
                                val ok = ShizukuManager.ping() && ShizukuManager.granted
                                adbState = if (ok) "CONECTADO" else "HUBUNGKAN"
                                log = if (ok) "adb conectado via shizuku" else "adb falhou"
                            }.start()
                        },
                        onInject = {
                            Thread {
                                val res = ShizukuManager.shell("echo ok")
                                log = "inject: $res"
                            }.start()
                        },
                        onActiveProxy = {
                            proxy.start { log = it }
                            log = "proxy ativo"
                        },
                        onDisable = {
                            proxy.stop()
                            log = "proxy desligado"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun Screen(
    adbState: String,
    log: String,
    onConnect: () -> Unit,
    onInject: () -> Unit,
    onActiveProxy: () -> Unit,
    onDisable: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("PAINEL DA WAIFUS", color = TextHi, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("CONTROL CENTER • V10", color = TextLo, fontSize = 11.sp)

        Spacer(Modifier.height(20.dp))

        Text("PUSAT CONTROL", color = TextHi, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text("Sambungkan, injeksi file, lalu buka proxy.", color = TextLo, fontSize = 13.sp)

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Card),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("MENU PROXY", color = TextHi, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))

                PurpleButton("INJECT PROXY", onInject)
                Spacer(Modifier.height(10.dp))
                PurpleButton("ACTIVE PROXY", onActiveProxy)

                Spacer(Modifier.height(12.dp))
                Text("Tutup game sebelum menginjeksi file.", color = TextLo, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Card),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("KONEKSI ADB", color = TextHi, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("MEMERIKSA KONEKSI ADB... maksimal 10 detik.", color = TextLo, fontSize = 11.sp)
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = onConnect,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(adbState, color = TextHi, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        PurpleButton("NONAKTIFKAN", onDisable)

        Spacer(Modifier.height(10.dp))

        PurpleButton("JOIN TELEGRAM") {}

        if (log.isNotBlank()) {
            Spacer(Modifier.height(18.dp))
            Text(log, color = Accent, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PurpleButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Purple),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(text, color = TextHi, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
