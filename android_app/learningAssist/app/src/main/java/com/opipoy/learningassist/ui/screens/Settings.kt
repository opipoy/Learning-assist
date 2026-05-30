import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.opipoy.learningassist.logic.settings.BoolSetting
import com.opipoy.learningassist.logic.settings.SettingsManager


@Composable
fun SwitchSettings(icon: ImageVector, title:String, description: String, setting: BoolSetting) {
    val isEnabled by setting.getFlow().collectAsStateWithLifecycle(initialValue = false)
    ListItem(
        headlineContent = {
            Column() {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(text = description, color = MaterialTheme.colorScheme.tertiary, fontSize = 13.sp)
            }
        },
        leadingContent = {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(35.dp))
        },
        trailingContent = {Switch(isEnabled, {setting.set(!isEnabled)})}
    )
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val manager: SettingsManager = SettingsManager(context = context.applicationContext)
    val darkMode = BoolSetting("dark mode", true, manager)
    val reminders = BoolSetting("reminders", true, manager)
    val notifications = BoolSetting("notifications", true, manager)
    Column(modifier = modifier) {
        SwitchSettings( Icons.Default.Contrast, "Dark mode", "Ewwww nooo why would you change it to light mode :'((", setting = darkMode)
        HorizontalDivider(modifier= Modifier.padding( 8.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
        SwitchSettings( Icons.Default.AccessTime, "Reminders", "enable reminders before each event", setting = reminders)
        HorizontalDivider(modifier= Modifier.padding( 8.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
        SwitchSettings( Icons.Default.Notifications, "Notifications", "be notified when an event is happening", setting = notifications)
    }
}