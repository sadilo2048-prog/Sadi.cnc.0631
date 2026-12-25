package app.mobilecad.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.mobilecad.freecad.EducationTip

@Composable
fun EducationCard(
    tip: EducationTip,
    onDismiss: () -> Unit,
    onContinue: () -> Unit,
    onDisable: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.widthIn(max = 480.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(tip.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            Column(Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()).padding(top = 8.dp)) {
                Text(tip.purpose)
                Spacer(Modifier.height(6.dp))
                Text("روش استفاده", fontWeight = FontWeight.SemiBold)
                Text(tip.howTo)
                Spacer(Modifier.height(6.dp))
                Text("نکته مهم", fontWeight = FontWeight.SemiBold)
                Text(tip.caveat)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDisable) { Text("خاموش کردن آموزش") }
                TextButton(onClick = onDismiss) { Text("بستن") }
                Button(onClick = onContinue) { Text("ادامه و اجرا") }
            }
        }
    }
}
