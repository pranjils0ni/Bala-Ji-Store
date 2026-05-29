package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.models.HelpRequest
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.Customer
import com.example.data.models.Transaction
import com.example.data.models.AppNotification
import com.example.ui.StoreViewModel
import com.example.ui.CustomerDebtInfo
import com.example.ui.DashboardMetrics
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.CreditRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.PendingYellow
import com.example.ui.theme.MainSaffron
import com.example.ui.theme.DarkSaffron
import com.example.ui.theme.SandAccent
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DilipSwamyDigitalAssistantCard(
    viewModel: StoreViewModel,
    debtorsList: List<CustomerDebtInfo>
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableStateOf("REMIT") } // "REMIT", "INTEREST", "TARGET"
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MainSaffron.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ContactSupport,
                        contentDescription = "Assistant Logo",
                        tint = DarkSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "दिलीप स्वामी डिजिटल सहायक",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkSaffron
                    )
                    Text(
                        text = "बालाजी स्मार्ट स्टोर एडवाइजर • उधारी वसूली बूस्टर",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub Tab Layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf(
                    Triple("REMIT", Icons.Default.Send, "तगादा सेंडर"),
                    Triple("INTEREST", Icons.Default.TrendingUp, "ब्याज मीटर"),
                    Triple("TARGET", Icons.Default.Assessment, "मासिक लक्ष्य")
                )

                tabs.forEach { (tabId, icon, label) ->
                    val isSelected = activeSubTab == tabId
                    OutlinedButton(
                        onClick = { activeSubTab = tabId },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) MainSaffron.copy(alpha = 0.08f) else Color.Transparent,
                            contentColor = if (isSelected) DarkSaffron else Color.Gray
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MainSaffron else Color.LightGray.copy(alpha = 0.5f)
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sub Tab Content
            when (activeSubTab) {
                "REMIT" -> RemitAssistantSection(viewModel = viewModel, debtorsList = debtorsList, context = context)
                "INTEREST" -> InterestCalculatorSection(debtorsList = debtorsList, context = context)
                "TARGET" -> TargetRecoverySection(metrics = metrics)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemitAssistantSection(viewModel: StoreViewModel, debtorsList: List<CustomerDebtInfo>, context: android.content.Context) {
    if (debtorsList.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(Color.Gray.copy(alpha = 0.05f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("कोई सक्रिय उधार ग्राहक उपलब्ध नहीं है!", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(12.dp))
        }
        return
    }

    var selectedIndex by remember { mutableStateOf(0) }
    var templateIndex by remember { mutableStateOf(0) }
    var expandedCustDropdown by remember { mutableStateOf(false) }
    var reminderType by remember { mutableStateOf("WHATSAPP") } // "WHATSAPP", "SYSTEM"

    val selectedDebt = debtorsList.getOrNull(selectedIndex) ?: debtorsList[0]
    val custName = selectedDebt.customer.name
    val outstanding = selectedDebt.outstanding
    val billNum = selectedDebt.customer.getFormattedBillNumber()

    val templates = listOf(
        "विनम्र संदेश" to "नमस्ते $custName जी, श्री बालाजी स्टोर से सादर निवेदन है कि आपका बकाया उधारी ₹${String.format("%.2f", outstanding)} है (बिल नं: $billNum)। कृपया समय पर भुगतान करने में सहयोग करें। धन्यवाद! - दिलीप चौधरी",
        "त्योहार/साधारण रिमाइंडर" to "श्री बालाजी स्टोर से सादर नमस्कार $custName जी। आशा है सब ठीक है। कृपया ध्यान दें कि आपके खाता संख्या #$billNum पर ₹${String.format("%.2f", outstanding)} लंबित उधारी शेष है। कृपया भुगतान कर बहीखाता स्पष्ट रखें। - प्रो. दिलीप कुमार",
        "अंतिम तगादा" to "चेतावनी रिमाइंडर: $custName जी (बिल नं: $billNum), आपके श्री बालाजी स्टोर खाते पर कुल ₹${String.format("%.2f", outstanding)} की लंबित उधारी पिछले कई दिनों से पेंडिंग चल रही है। असुविधा से बचने के लिए तुरंत भुगतान करें। - बालाजी स्टोर"
    )

    val currentText = templates.getOrNull(templateIndex)?.second ?: templates[0].second

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("१. ग्राहक चुनें:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expandedCustDropdown = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$custName (बिल नं: $billNum) - बकाया: ₹$outstanding", fontSize = 12.sp, color = DarkSaffron, fontWeight = FontWeight.Bold)
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown icon")
                }
            }
            DropdownMenu(
                expanded = expandedCustDropdown,
                onDismissRequest = { expandedCustDropdown = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                debtorsList.forEachIndexed { idx, item ->
                    DropdownMenuItem(
                        text = {
                            Text("${item.customer.name} (बिल नं: ${item.customer.getFormattedBillNumber()}) - बकाया: ₹${item.outstanding}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        },
                        onClick = {
                            selectedIndex = idx
                            expandedCustDropdown = false
                        }
                    )
                }
            }
        }

        Text("२. सन्देश का प्रकार (टेंपलेट) चुनें:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            templates.forEachIndexed { idx, (label, _) ->
                val isSel = templateIndex == idx
                OutlinedButton(
                    onClick = { templateIndex = idx },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSel) MainSaffron.copy(alpha = 0.08f) else Color.Transparent,
                        contentColor = if (isSel) DarkSaffron else Color.Gray
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSel) MainSaffron else Color.LightGray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Reminder Type selector (Common Sense Feature #1)
        Text("३. रिमाइंडर का माध्यम:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val modes = listOf(
                "WHATSAPP" to "💬 व्हाट्सएप",
                "SYSTEM" to "🔔 सिस्टम नोटिफिकेशन"
            )
            modes.forEach { (modeId, label) ->
                val isSel = reminderType == modeId
                OutlinedButton(
                    onClick = { reminderType = modeId },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSel) MainSaffron.copy(alpha = 0.12f) else Color.Transparent,
                        contentColor = if (isSel) DarkSaffron else Color.Gray
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (isSel) MainSaffron else Color.LightGray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
            border = BorderStroke(1.dp, MainSaffron.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (reminderType == "WHATSAPP") "व्हाट्सएप / एस.एम.एस. सन्देश ड्राफ्ट की झलक:" else "सिस्टम चेतावनी नोटिफिकेशन ड्राफ्ट की झलक:",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, currentText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "तगादा सन्देश साझा करें:")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = MainSaffron, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = currentText,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (reminderType == "WHATSAPP") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("Store Payment Reminder", currentText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "सफलता: तगादा कॉपी हो गया!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy text", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("कॉपी करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        try {
                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                val cleanPhone = if (selectedDebt.customer.phone.startsWith("+91")) selectedDebt.customer.phone else "+91${selectedDebt.customer.phone}"
                                data = android.net.Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${android.net.Uri.encode(currentText)}")
                            }
                            context.startActivity(viewIntent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "व्हाट्सएप उपलब्ध नहीं है, कृपया शेयर बटन का उपयोग करें", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Direct whatsapp", tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("व्हाट्सएप भेजें", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // SYSTEM PUSH ALARM
            Button(
                onClick = {
                    viewModel.sendAppNotification(
                        username = selectedDebt.customer.username,
                        title = "⚠️ उधारी भुगतान चेतावनी - श्री बालाजी स्टोर!",
                        message = currentText,
                        outstandingAmount = outstanding,
                        isCritical = true
                    )
                    
                    // Native Android notification sound, vibration & banner
                    sendLocalNotification(
                        context = context,
                        title = "⚠️ श्री बालाजी स्टोर - उधारी तगादा!",
                        message = "${selectedDebt.customer.name} जी, आपका बकाया ₹${String.format("%.2f", outstanding)} तुरंत जमा करें!",
                        notificationId = selectedDebt.customer.id
                    )

                    Toast.makeText(
                        context,
                        "🎉 सफलता: ${custName} के फोन पे खतरनाक तगादा नोटिफिकेशन भेज दिया गया है!",
                        Toast.LENGTH_LONG
                    ).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CreditRed)
            ) {
                Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = "Ring alert", tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("खतरनाक तगादा नोटिफिकेशन भेजें 🔔", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = MainSaffron.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(12.dp))
        
        // --- BULK REMINDER BROADCAST CARD ---
        Text(
            text = "एक-क्लिक महा-तगादा (Mega-Broadcast Alert)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = DarkSaffron,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        
        val activeDebtors = debtorsList.filter { it.outstanding > 0 }
        var bulkReminderType by remember { mutableStateOf("WHATSAPP") } // "WHATSAPP", "SYSTEM"
        var activeSequenceIndex by remember { mutableStateOf(-1) }
        
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MainSaffron.copy(alpha = 0.05f)),
            border = BorderStroke(1.dp, MainSaffron.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(DarkSaffron.copy(alpha = 0.15f), CircleShape)
                                .size(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Campaign, contentDescription = "Broadcast", tint = DarkSaffron, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "सभी ${activeDebtors.size} सक्रीय ग्राहकों को संदेश",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Mini switcher for bulk reminder type
                    Row(
                        modifier = Modifier
                            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf("WHATSAPP" to "💬", "SYSTEM" to "🔔").forEach { (typeId, icon) ->
                            val isSel = bulkReminderType == typeId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) MainSaffron else Color.Transparent)
                                    .clickable { bulkReminderType = typeId }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(icon, fontSize = 10.sp)
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))

                if (bulkReminderType == "WHATSAPP") {
                    // Formulate Consolidated text
                    val consolidatedMsg = remember(activeDebtors) {
                        val sb = java.lang.StringBuilder()
                        sb.append("📢 *श्री बालाजी स्टोर - उधारी भुगतान महा-तगादा* 📢\n\n")
                        sb.append("सादर नमस्कार ग्राहकों! कृपया ध्यान दें कि बहीखाता अपडेट किया गया है। सभी ग्राहकों का लंबित उधारी विवरण नीचे दिया गया है:\n\n")
                        activeDebtors.forEachIndexed { idx, d ->
                            sb.append("${idx + 1}. *${d.customer.name}* (बिल नं: ${d.customer.getFormattedBillNumber()})\n")
                            sb.append("   बकाया राशि: *₹${String.format("%.2f", d.outstanding)}*\n\n")
                        }
                        sb.append("कृपया भुगतान समय पर कर सहयोग करें।\nधन्यवाद! - प्रो. दिलीप चौधरी (श्री बालाजी स्टोर)")
                        sb.toString()
                    }
                    
                    Text(
                        text = "संयुक्त महा-विवरण की झलक (व्हाट्सएप):",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp)
                    ) {
                        Text(text = consolidatedMsg, fontSize = 11.sp, color = Color.DarkGray, lineHeight = 14.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Master buttons row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 1. Copy consolidated text
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                val clip = android.content.ClipData.newPlainText("Consolidated Debt Report", consolidatedMsg)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "सफलता: संयुक्त रिपोर्ट कॉपी हो गई!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, MainSaffron)
                        ) {
                            Text("संयुक्त कॉपी", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkSaffron)
                        }
                        
                        // 2. Broadcast send to group or app select
                        Button(
                            onClick = {
                                try {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, consolidatedMsg)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "महा-तगादा भेजें:")
                                    context.startActivity(shareIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "त्रुटि: साझा करने में असमर्थ!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron)
                        ) {
                            Text("संयुक्त शेयर", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 3. Sequential 1-Click Reminder list runner (Super user requested convenience)
                    Button(
                        onClick = { activeSequenceIndex = 0 },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Fast sequence", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("1-Click वन-बाय-वन तगादा प्रारंभ करें", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // SYSTEM NOTIFICATION REMINDER FOR ALL CUSTOMERS (Personalized Common Sense Implementation!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MainSaffron.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .border(1.dp, MainSaffron.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "⚡ व्यक्तिगत ऑटो-सिस्टम ब्रॉडकास्ट",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = DarkSaffron
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "यह विकल्प सभी ${activeDebtors.size} ग्राहकों को उनके निजी खाता विवरण और बकाया उधारी राशि के अनुसार अनुकूलित (personalized) खतरनाक नोटिफिकेशन भेजेगा। सभी को समान मैसेज नहीं जायेगा।",
                                fontSize = 10.sp,
                                color = Color.DarkGray,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            activeDebtors.forEachIndexed { index, d ->
                                val personalText = "नमस्ते ${d.customer.name} जी, श्री बालाजी स्टोर से बकाया उधारी ₹${String.format("%.2f", d.outstanding)} है (बिल नं: ${d.customer.getFormattedBillNumber()})। कृपया जल्द से जल्द भुगतान करने में सहयोग करें। धन्यवाद! - दिलीप कुमार"
                                
                                // Insert into DB under and specific for customer username
                                viewModel.sendAppNotification(
                                    username = d.customer.username,
                                    title = "⚠️ उधारी तगादा - श्री बालाजी स्टोर!",
                                    message = personalText,
                                    outstandingAmount = d.outstanding,
                                    isCritical = true
                                )
                                
                                // Push Real Android Native local Notification with unique ID per customer
                                sendLocalNotification(
                                    context = context,
                                    title = "⚠️ बालाजी उधारी अलर्ट: बकाया भुगतान करें!",
                                    message = "${d.customer.name} जी, आपका बकाया ₹${String.format("%.2f", d.outstanding)} तुरंत जमा करें!",
                                    notificationId = 1000 + d.customer.id
                                )
                            }
                            Toast.makeText(
                                context,
                                "🎉 सफलता: ${activeDebtors.size} सक्रीय उधारी ग्राहकों को उनके व्यक्तिगत खाते के अनुसार तगादा भेज दिया गया है!",
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreditRed)
                    ) {
                        Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = "Blast notifications", tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("सभी को व्यक्तिगत नोटिफिकेशन भेजें 🔔", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
                
                // Sequence Dialog Runner
                if (activeSequenceIndex >= 0 && activeSequenceIndex < activeDebtors.size) {
                    val currentSequenceDebt = activeDebtors[activeSequenceIndex]
                    val remText = "नमस्ते *${currentSequenceDebt.customer.name}* जी, श्री बालाजी स्टोर से सादर निवेदन है कि आपका बकाया उधारी ₹${String.format("%.2f", currentSequenceDebt.outstanding)} है (बिल नं: ${currentSequenceDebt.customer.getFormattedBillNumber()})। कृपया जल्द से जल्द भुगतान करने में सहयोग करें। धन्यवाद! - दिलीप स्वामी"
                    
                    Dialog(onDismissRequest = { activeSequenceIndex = -1 }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, MainSaffron),
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "⚡ 1-Click उधारी तगादा सीक्वेंस रनर",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DarkSaffron
                                )
                                Text(
                                    text = "ग्राहक प्रगति: ${activeSequenceIndex + 1} / ${activeDebtors.size}",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                
                                Divider(modifier = Modifier.padding(bottom = 12.dp))
                                
                                Text(text = "ग्राहक का नाम: *${currentSequenceDebt.customer.name}*", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(text = "बिल नंबर: ${currentSequenceDebt.customer.getFormattedBillNumber()}  |  बकाया राशि: ₹${currentSequenceDebt.outstanding}", fontSize = 12.sp, color = CreditRed, fontWeight = FontWeight.Bold)
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(text = remText, fontSize = 11.sp, color = Color.DarkGray)
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { activeSequenceIndex = -1 },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("बंद करें", fontSize = 12.sp)
                                    }
                                    
                                    Button(
                                        onClick = {
                                            // 1. Fire Whatsapp Intent
                                            try {
                                                val cleanPhone = if (currentSequenceDebt.customer.phone.startsWith("+91")) currentSequenceDebt.customer.phone else "+91${currentSequenceDebt.customer.phone}"
                                                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                    data = android.net.Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${android.net.Uri.encode(remText)}")
                                                }
                                                context.startActivity(viewIntent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "व्हाट्सएप शेयर एरर!", Toast.LENGTH_SHORT).show()
                                            }
                                            
                                            // 2. Advance sequence index
                                            if (activeSequenceIndex + 1 < activeDebtors.size) {
                                                activeSequenceIndex++
                                            } else {
                                                activeSequenceIndex = -1
                                                Toast.makeText(context, "🎉 सभी सक्रिय ग्राहकों को तगादा सीक्वेंस पूर्ण हुआ!", Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        Text(
                                            text = if (activeSequenceIndex + 1 < activeDebtors.size) "भेजें और अगला ➡️" else "अंतिम सेंड करें 🎉",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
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
fun InterestCalculatorSection(debtorsList: List<CustomerDebtInfo>, context: android.content.Context) {
    if (debtorsList.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("कोई सक्रिय उधारी ग्राहक नहीं है!", fontSize = 12.sp, color = Color.Gray)
        }
        return
    }

    var selectedIndex by remember { mutableStateOf(0) }
    var interestRateInput by remember { mutableStateOf("1.5") } 
    var monthsInput by remember { mutableStateOf("3") } 
    var expandedDropdown by remember { mutableStateOf(false) }

    val selectedDebt = debtorsList.getOrNull(selectedIndex) ?: debtorsList[0]
    val principal = selectedDebt.outstanding
    val rate = interestRateInput.toDoubleOrNull() ?: 0.0
    val months = monthsInput.toDoubleOrNull() ?: 0.0

    val calculatedInterest = (principal * rate * months) / 100.0
    val totalRepayment = principal + calculatedInterest

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("उधारी ब्याज अनुमान लगाएं:", fontSize = 12.sp, fontWeight = FontWeight.Black, color = DarkSaffron)
            Text("साधारण ब्याज (Simple Interest)", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expandedDropdown = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${selectedDebt.customer.name} - बकाया: ₹$principal", fontSize = 12.sp, color = DarkSaffron, fontWeight = FontWeight.Bold)
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                }
            }
            DropdownMenu(
                expanded = expandedDropdown,
                onDismissRequest = { expandedDropdown = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                debtorsList.forEachIndexed { idx, item ->
                    DropdownMenuItem(
                        text = {
                            Text("${item.customer.name} (बकाया: ₹${item.outstanding})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        },
                        onClick = {
                            selectedIndex = idx
                            expandedDropdown = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = interestRateInput,
                onValueChange = { interestRateInput = it },
                label = { Text("ब्याज दर (% प्रति माह)", fontSize = 10.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            )
            OutlinedTextField(
                value = monthsInput,
                onValueChange = { monthsInput = it },
                label = { Text("महीनों की संख्या", fontSize = 10.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
            border = BorderStroke(1.dp, MainSaffron.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("मूल धन (Outstanding):", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                    Text("₹ ${String.format("%.2f", principal)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("अर्जित ब्याज (%$rate x $months माह):", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                    Text("₹ ${String.format("%.2f", calculatedInterest)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CreditRed)
                }
                HorizontalDivider(color = MainSaffron.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("कुल देय राशि (Total Payback):", fontSize = 13.sp, fontWeight = FontWeight.Black, color = DarkSaffron)
                    Text("₹ ${String.format("%.2f", totalRepayment)}", fontSize = 15.sp, fontWeight = FontWeight.Black, color = SuccessGreen)
                }
            }
        }

        Button(
            onClick = {
                val interestReminder = "नमस्ते ${selectedDebt.customer.name} जी, श्री बालाजी स्टोर की बहीखाता रिकॉर्ड से सूचित किया जाता है कि आपकी मूल उधारी राशि ₹${String.format("%.2f", principal)} है जिसके ऊपर $months माह का $rate% की दर से साधारण ब्याज ₹${String.format("%.2f", calculatedInterest)} लंबित है। कुल देय राशि ₹${String.format("%.2f", totalRepayment)} हो गयी है। कृपया शीघ्र अति शीघ्र चुकता करें। - प्रो. दिलीप कुमार"
                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("Store Payment Reminder", interestReminder)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "सफलता: ब्याज सहित तगादा कॉपी किया गया!", Toast.LENGTH_SHORT).show()
                
                try {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, interestReminder)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "साझा करें ब्याज रिमाइंडर:"))
                } catch (e: Exception) {
                    // ignore
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(imageVector = Icons.Default.TrendingUp, contentDescription = "Calculate", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("ब्याज सहित संदेश साझा करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TargetRecoverySection(metrics: DashboardMetrics) {
    var collectionTargetInput by remember { mutableStateOf("50000") } 
    val currentRecovery = metrics.thisMonthPaymentsRecv
    val overdueLeft = metrics.thisMonthPendingToCollect
    val target = collectionTargetInput.toDoubleOrNull() ?: 1.0
    val progressPercent = if (target > 0) (currentRecovery / target).coerceIn(0.0, 1.0) else 0.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("मासिक वसूली लक्ष्य ट्रैकर", fontSize = 12.sp, fontWeight = FontWeight.Black, color = DarkSaffron)
            Box(
                modifier = Modifier
                    .background(SuccessGreen.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "कैश जमा: ₹ ${String.format("%.2f", currentRecovery)}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SuccessGreen
                )
            }
        }

        OutlinedTextField(
            value = collectionTargetInput,
            onValueChange = { collectionTargetInput = it },
            label = { Text("वसूली लक्ष्य (₹ में)", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("वसूली लक्ष्य की प्रगति:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("${String.format("%.1f", progressPercent * 100)}%", fontSize = 14.sp, fontWeight = FontWeight.Black, color = DarkSaffron)
                }

                Column {
                    LinearProgressIndicator(
                        progress = progressPercent.toFloat(),
                        color = SuccessGreen,
                        trackColor = Color.LightGray.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("लक्ष्य: ₹ $collectionTargetInput", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("शेष उधारी: ₹ ${String.format("%.2f", overdueLeft)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CreditRed)
                }
            }
        }

        val adviceText = when {
            progressPercent >= 1.0 -> "बधाई हो! दिलीप जी, आपने इस महीने का वसूली लक्ष्य पूरी तरह से प्राप्त कर लिया है! आपकी दुकान की वित्तीय स्थिति बहुत मजबूत है। 🎉"
            progressPercent >= 0.75 -> "शानदार काम! आप अपने वसूली लक्ष्य के बिल्कुल करीब हैं। आज 2-3 पुराने उधारी ग्राहकों को संदेश शेयर करके बचे हुए ₹${String.format("%.2f", (target - currentRecovery).coerceAtLeast(0.0))} वसूलें।"
            progressPercent >= 0.40 -> "प्रगति अच्छी है! आधा लक्ष्य पूर्ण हो गया है। 'तगादा सेंडर' का उपयोग करके शेष बकायेदारों को व्हाट्सएप भेजें।"
            else -> "ध्यान दें दिलीप जी, इस महीने का वसूली प्रदर्शन धीमा है। दुकान के सुचारू कैश-फ्लो के लिए उधारी वसूली बढ़ाएं। 'तगादा सेंडर' से पेंडिंग रिमाइंडर्स रोज भेजें।"
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MainSaffron.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                .border(BorderStroke(1.dp, MainSaffron.copy(alpha = 0.1f)), RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Collection Advisor tip",
                    tint = MainSaffron,
                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = adviceText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request system push notification permission for API 33+ devices
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AppNavigationContent(viewModel)
                    }
                }
            }
        }
    }
}

// Global date formatter that is fully compatible
fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

// Global local system notification sender (Bahut Khatarnak)
fun sendLocalNotification(context: android.content.Context, title: String, message: String, notificationId: Int = 1001) {
    val notificationManager = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val channelId = "shree_balaji_store_reminders"

    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        val channel = android.app.NotificationChannel(
            channelId,
            "⚠️ उधारी भुगतान तगादा",
            android.app.NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "श्री बालाजी स्टोर बकाया तगादा और अलर्ट"
            enableLights(true)
            lightColor = android.graphics.Color.RED
            enableVibration(true)
            setBypassDnd(true)
            vibrationPattern = longArrayOf(100, 300, 200, 400, 300, 500)
        }
        notificationManager.createNotificationChannel(channel)
    }

    val builder = androidx.core.app.NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_MAX)
        .setCategory(androidx.core.app.NotificationCompat.CATEGORY_MESSAGE)
        .setAutoCancel(true)
        .setVibrate(longArrayOf(100, 300, 200, 400, 300, 500))
        .setDefaults(androidx.core.app.NotificationCompat.DEFAULT_ALL)

    try {
        notificationManager.notify(notificationId, builder.build())
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun AppNavigationContent(viewModel: StoreViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Observe onboarding messages to display beautiful modal alerts
    val onboardingMsg by viewModel.onboardingStatusMessage.collectAsStateWithLifecycle()
    if (onboardingMsg != null) {
        Dialog(onDismissRequest = { viewModel.clearOnboardingMessage() }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, MainSaffron, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MainSaffron.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = "Pending",
                            tint = MainSaffron,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "रजिस्ट्रेशन प्रोसेस में है!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainSaffron,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = onboardingMsg ?: "",
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.clearOnboardingMessage() },
                        colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                        modifier = Modifier.fillMaxWidth().testTag("close_onboarding_popup_btn")
                    ) {
                        Text("ठीक है (OK)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            "LOGIN" -> LoginScreen(viewModel)
            "ADMIN_MAIN" -> AdminMainScreen(viewModel)
            "CUSTOMER_DASHBOARD" -> CustomerDashboardScreen(viewModel)
            else -> LoginScreen(viewModel)
        }
    }
}

// --- LOGIN SCREEN ---
@Composable
fun LoginScreen(viewModel: StoreViewModel) {
    val context = LocalContext.current
    var isAdminMode by remember { mutableStateOf(false) } // false = worker, true = Dilip
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    // Register parameters
    var showRegisterModal by remember { mutableStateOf(false) }

    val loginError by viewModel.loginError.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MainSaffron.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Store App Logo & Title
        Box(
            modifier = Modifier
                .size(90.dp)
                .shadow(6.dp, CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(MainSaffron, DarkSaffron)
                    ), CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Store,
                contentDescription = "Store Logo",
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "श्री बालाजी स्टोर",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = DarkSaffron,
            textAlign = TextAlign.Center
        )

        Text(
            text = "SHREE BALAJI STORE",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "डिजिटल क्रेडिट खाता बही (Khata System)\nमालिक: दिलीप चौधरी",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Segmented Tab Select for Login Mode (Worker vs Owner)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isAdminMode) MainSaffron else Color.Transparent)
                        .clickable {
                            isAdminMode = false
                            username = ""
                            password = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Badge,
                            contentDescription = "Worker",
                            tint = if (!isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "श्रमिक (Worker)",
                            fontWeight = FontWeight.Bold,
                            color = if (!isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isAdminMode) DarkSaffron else Color.Transparent)
                        .clickable {
                            isAdminMode = true
                            // Prepopulate for very easy demoing
                            username = "dilip"
                            password = "balaji99"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = if (isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "मालिक (Owner)",
                            fontWeight = FontWeight.Bold,
                            color = if (isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Credentials Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (isAdminMode) "एडमिन सुरक्षा लॉगिन" else "श्रमिक डिजिटल लॉगिन",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isAdminMode) DarkSaffron else MainSaffron,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // ID input
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(if (isAdminMode) "एडमिन ID" else "बिल नंबर या यूज़र ID") },
                    placeholder = { Text(if (isAdminMode) "dilip" else "उदा: 051 या ramesh51") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    leadingIcon = {
                        Icon(
                            imageVector = if (isAdminMode) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                            contentDescription = "User info"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isAdminMode) DarkSaffron else MainSaffron,
                        focusedLabelColor = if (isAdminMode) DarkSaffron else MainSaffron
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password input
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("पासवर्ड (Password)") },
                    placeholder = { Text(if (isAdminMode) "balaji99" else "कस्टमर पासवर्ड दर्ज करें") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock") },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isAdminMode) DarkSaffron else MainSaffron,
                        focusedLabelColor = if (isAdminMode) DarkSaffron else MainSaffron
                    )
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = CreditRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = loginError ?: "",
                            color = CreditRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Submit Button
                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "कृपया संपूर्ण क्रेडेंशियल्स दर्ज करें!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.login(username, password, isAdminMode)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAdminMode) DarkSaffron else MainSaffron
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 4.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_submit_btn")
                ) {
                    Icon(
                        imageVector = if (isAdminMode) Icons.Default.AdminPanelSettings else Icons.Default.Login,
                        contentDescription = "Login icon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAdminMode) "एडमिन पैनल चालू करें" else "खाता इतिहास देखें",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // HELP & PASSWORD RESET SYSTEM ADDITIONS (OTP & HELP TICKETS)
                Spacer(modifier = Modifier.height(16.dp))
                
                var showAdminOtpDialog by remember { mutableStateOf(false) }
                var showHelpRequestDialog by remember { mutableStateOf(false) }

                TextButton(
                    onClick = {
                        if (isAdminMode) {
                            showAdminOtpDialog = true
                        } else {
                            showHelpRequestDialog = true
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally).testTag("need_help_login_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Contact store support icon",
                        tint = if (isAdminMode) DarkSaffron else MainSaffron,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAdminMode) "एडमिन पासवर्ड भूल गए? (Reset via OTP)" else "मदद चाहिए? पासवर्ड भूल गए या खाता बंद करवाना है?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAdminMode) DarkSaffron else MainSaffron
                    )
                }

                // Admin forgotten password OTP handler
                if (showAdminOtpDialog) {
                    var resetPhone by remember { mutableStateOf("") }
                    var otpGeneratedLocal by remember { mutableStateOf<String?>(null) }
                    var otpEntered by remember { mutableStateOf("") }
                    var newPassProposed by remember { mutableStateOf("") }
                    var isOtpSent by remember { mutableStateOf(false) }

                    Dialog(onDismissRequest = { showAdminOtpDialog = false }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    "एडमिन पासवर्ड रीसेट (OTP)",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkSaffron,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                if (!isOtpSent) {
                                    Text(
                                        "दिलीप चौधरी जी, कृपया अपना अधिकृत मोबाइल नंबर दर्ज करें ताकि सत्यापन कोड (OTP Code) भेजा जा सके।",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                    OutlinedTextField(
                                        value = resetPhone,
                                        onValueChange = { resetPhone = it },
                                        label = { Text("अधिकृत मोबाइल नंबर") },
                                        placeholder = { Text("उदाहरण: 9829012345") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            if (resetPhone.length < 10) {
                                                Toast.makeText(context, "कृपया सही मोबाइल नंबर दर्ज करें!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                val code = viewModel.sendOtpToAdmin(resetPhone)
                                                otpGeneratedLocal = code
                                                isOtpSent = true
                                                Toast.makeText(context, "ओनर सत्यापन कोड भेज दिया गया है!", Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("सत्यापन कोड (OTP) भेजें", color = Color.White)
                                    }
                                } else {
                                    // Simulated Verification Code Box details
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                    ) {
                                        Text(
                                            text = "सिम्युलेटेड SMS: श्री बालाजी स्टोर एडमिन रीसेट कोड है [$otpGeneratedLocal]. दिलीप जी, यह कोड दर्ज करें।",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkSaffron,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    OutlinedTextField(
                                        value = otpEntered,
                                        onValueChange = { otpEntered = it },
                                        label = { Text("6-अंकीय OTP कोड दर्ज करें") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                    )

                                    OutlinedTextField(
                                        value = newPassProposed,
                                        onValueChange = { newPassProposed = it },
                                        label = { Text("नया एडमिन पासवर्ड सहेजें") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { isOtpSent = false },
                                            modifier = Modifier.weight(1.0f)
                                        ) {
                                            Text("पीछे जाएं")
                                        }

                                        Button(
                                            onClick = {
                                                if (otpEntered != otpGeneratedLocal) {
                                                    Toast.makeText(context, "गलत OTP कोड! कृपया एसएमएस कोड ध्यान से देखें।", Toast.LENGTH_SHORT).show()
                                                } else if (newPassProposed.isBlank()) {
                                                    Toast.makeText(context, "पासवर्ड खाली नहीं रह सकता!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    val done = viewModel.verifyAdminOtpAndSetPassword(otpEntered, newPassProposed)
                                                    if (done) {
                                                        Toast.makeText(context, "पासवर्ड बदल गया! अब नए पासवर्ड से लॉगिन करें।", Toast.LENGTH_LONG).show()
                                                        showAdminOtpDialog = false
                                                    } else {
                                                        Toast.makeText(context, "सत्यापन विफल!", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                            modifier = Modifier.weight(1.5f)
                                        ) {
                                            Text("सहेजें (Save)", color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Worker Client Support / Help ticket Dialog
                if (showHelpRequestDialog) {
                    var requesterName by remember { mutableStateOf("") }
                    var requesterPhone by remember { mutableStateOf("") }
                    var requesterIssue by remember { mutableStateOf("PASSWORD_RESET") }
                    var requesterMsg by remember { mutableStateOf("") }

                    Dialog(onDismissRequest = { showHelpRequestDialog = false }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    "सहायता अनुरोध बक्सा (Store Support Form)",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MainSaffron,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                Text(
                                    "मदद अनुरोध सीधे दिलीप चौधरी (Store Owner) के पास जाएगा। वे अपने एडमिन पैनल से समीक्षा करके त्वरित कार्रवाई करेंगे।",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                OutlinedTextField(
                                    value = requesterName,
                                    onValueChange = { requesterName = it },
                                    label = { Text("आपका नाम (Name)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                )

                                OutlinedTextField(
                                    value = requesterPhone,
                                    onValueChange = { requesterPhone = it },
                                    label = { Text("मोबाइल नंबर या बिल संख्या") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                )

                                Text("समस्या का प्रकार:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val issues = listOf(
                                        "PASSWORD_RESET" to "पासवर्ड भूल गए",
                                        "ACCOUNT_CLOSE" to "खाता बंद करें",
                                        "OTHER" to "अन्य गड़बड़ी"
                                    )
                                    issues.forEach { (code, label) ->
                                        val isSel = requesterIssue == code
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSel) MainSaffron.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            border = if (isSel) BorderStroke(1.dp, MainSaffron) else null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { requesterIssue = code }
                                        ) {
                                            Box(modifier = Modifier.padding(8.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSel) MainSaffron else Color.Gray)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = requesterMsg,
                                    onValueChange = { requesterMsg = it },
                                    label = { Text("समस्या का संक्षिप्त विवरण (Message)") },
                                    placeholder = { Text("जैसे: दिलीप भाई, मेरा पासवर्ड '123' सेट कर दो मैं लॉगिन नहीं कर पा रहा...") },
                                    modifier = Modifier.fillMaxWidth().height(80.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showHelpRequestDialog = false },
                                        modifier = Modifier.weight(1.0f)
                                    ) {
                                        Text("रद्द करें")
                                    }

                                    Button(
                                        onClick = {
                                            if (requesterName.isBlank() || requesterPhone.isBlank() || requesterMsg.isBlank()) {
                                                Toast.makeText(context, "कृपया संपूर्ण विवरण दर्ज करें!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                viewModel.submitHelpRequest(
                                                    name = requesterName,
                                                    phoneOrBill = requesterPhone,
                                                    issueType = requesterIssue,
                                                    comment = requesterMsg
                                                )
                                                Toast.makeText(context, "सहायता अनुरोध भेज दिया गया है!", Toast.LENGTH_LONG).show()
                                                showHelpRequestDialog = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        Text("अनुरोध भेजें", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!isAdminMode) {
            // New Worker Sign up Journey Button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, MainSaffron.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRegisterModal = true }
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HowToReg,
                            contentDescription = "Register",
                            tint = MainSaffron,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "नया ग्राहक रजिस्ट्रेशन अर्ज भरें",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainSaffron
                        )
                    }
                    Text(
                        "रजिस्टर होने के बाद दिलीप चौधरी आपका पासवर्ड सेट करेंगे",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Admin Demo Helper text to avoid confusion
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Hint",
                        tint = DarkSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "टेस्ट करने के लिए एडमिन आईडी: dilip और पासवर्ड: balaji99 पहले से ही भरा हुआ है।",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Worker Registration full modal dialog
        if (showRegisterModal) {
            OnboardingRegisterDialog(
                viewModel = viewModel,
                onDismiss = { showRegisterModal = false }
            )
        }
    }
}

// Onboarding Form Dialog (Journey 1)
@Composable
fun OnboardingRegisterDialog(viewModel: StoreViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var aadhar by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "ग्राहक रजिस्ट्रेशन फॉर्म",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkSaffron
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MainSaffron.copy(alpha = 0.2f))

                Text(
                    "अपनी बुनियादी दुकान जानकारी भरें। दिलीप भाई द्वारा मंज़ूर होने के बाद आपका खाता चालू हो जाएगा।",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // 1. Full name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("कस्टमर का नाम (Full Name) *") },
                    placeholder = { Text("उदा: रमेश शर्मा") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Phone
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.all { char -> char.isDigit() }) phone = it },
                    label = { Text("मोबाइल नंबर (Mobile No.) *") },
                    placeholder = { Text("१० अंकों का नंबर") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("ईमेल ID (Email ID) *") },
                    placeholder = { Text("example@gmail.com") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_email_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Aadhar Number
                OutlinedTextField(
                    value = aadhar,
                    onValueChange = { aadhar = it },
                    label = { Text("आधार कार्ड नंबर (Aadhar No.) *") },
                    placeholder = { Text("उदा: 1234-5678-9012") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_aadhar_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 5. Domestic Address
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("स्थायी पता (Residential Address) *") },
                    placeholder = { Text("क्वार्टर नंबर या अस्थायी कैंप का पता") },
                    modifier = Modifier.fillMaxWidth().height(80.dp).testTag("reg_address_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 6. Working Company Name
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("आप किस कंपनी में काम करते हैं? (Company) *") },
                    placeholder = { Text("उदा: L&T Construction / Ultratech") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_company_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Validation & Submit
                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank() || email.isBlank() || aadhar.isBlank() || address.isBlank() || companyName.isBlank()) {
                            Toast.makeText(context, "कृपया सभी अनिवार्य फील्ड (*) भरें!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.registerCustomerFromForm(name, phone, email, aadhar, address, companyName)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                    modifier = Modifier.fillMaxWidth().testTag("reg_submit_btn")
                ) {
                    Text("रजिस्ट्रेशन सबमिट करें (Apply Now)", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("रद्द करें")
                }
            }
        }
    }
}


// --- ADMIN SYSTEM SCREEN (Dilip Choudhary Panel) ---
@Composable
fun AdminMainScreen(viewModel: StoreViewModel) {
    val sidebarSection by viewModel.adminSidebarSection.collectAsStateWithLifecycle()
    val searchedCustomer by viewModel.searchedCustomer.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Core Web-inspired Sidebar / Header Navigation Row
        AdminTopSection(viewModel)

        // Main dynamic section switcher
        Box(modifier = Modifier.weight(1f)) {
            // First Priority: If a specific customer is actively searched via Bill Number, override and display their ledger page!
            if (searchedCustomer != null) {
                CustomerLedgerAdminPage(viewModel)
            } else {
                when (sidebarSection) {
                    "DASHBOARD" -> AdminDashboardSection(viewModel)
                    "CHATS" -> AdminChatsSection(viewModel)
                    "APPROVE" -> AdminApproveQueueSection(viewModel)
                    "NEW_REG" -> AdminDirectAddSection(viewModel)
                    "PROBLEM_BOX" -> AdminProblemBoxSection(viewModel)
                    "HELP_PANEL" -> AdminHelpPanelSection(viewModel)
                    else -> AdminDashboardSection(viewModel)
                }
            }
        }
    }
}

@Composable
fun AdminTopSection(viewModel: StoreViewModel) {
    val sidebarSection by viewModel.adminSidebarSection.collectAsStateWithLifecycle()
    val searchInput by viewModel.searchBillInput.collectAsStateWithLifecycle()
    val searchError by viewModel.searchedCustomerError.collectAsStateWithLifecycle()
    val pendingCount by viewModel.pendingRegistrations.collectAsStateWithLifecycle()
    val disputesCount by viewModel.allDisputes.collectAsStateWithLifecycle()
    val helpReqAll by viewModel.allHelpRequests.collectAsStateWithLifecycle()

    val disputesActive = disputesCount.filter { !it.isResolved }.size
    val pendingActive = pendingCount.size
    val helpReqActive = helpReqAll.filter { !it.isResolved }.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(DarkSaffron, MainSaffron)
                ),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
            .padding(bottom = 16.dp, top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "श्री बालाजी स्टोर (एडमिन)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ID: 001-ADMIN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ONLINE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // Logout Button
            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.testTag("admin_logout_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Logout",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Enter Bill Number Direct Search Card (Requested: Admin login first requirement)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp))
                .border(2.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = DarkSaffron,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { viewModel.updateSearchBillInput(it) },
                    placeholder = { Text("ग्राहक का बिल नंबर दर्ज करें (उदा. 051)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bill_search_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedLabelColor = Color.Black
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Button(
                    onClick = { viewModel.searchBillNumber() },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("bill_search_submit_btn")
                ) {
                    Text("Go", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (searchError != null) {
            Text(
                text = searchError ?: "",
                color = Color.Yellow,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Row for Sidebar Tab Selections
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminTabChip(
                label = "डैशबोर्ड इतिहास",
                icon = Icons.Default.TrendingUp,
                selected = sidebarSection == "DASHBOARD",
                badgeCount = 0,
                onClick = { viewModel.selectAdminSidebar("DASHBOARD") }
            )

            AdminTabChip(
                label = "पेंडिंग अर्जियां",
                icon = Icons.Default.GroupAdd,
                selected = sidebarSection == "APPROVE",
                badgeCount = pendingActive,
                onClick = { viewModel.selectAdminSidebar("APPROVE") }
            )

            AdminTabChip(
                label = "नया ग्राहक जोड़ें",
                icon = Icons.Default.PersonAdd,
                selected = sidebarSection == "NEW_REG",
                badgeCount = 0,
                onClick = { viewModel.selectAdminSidebar("NEW_REG") }
            )

            AdminTabChip(
                label = "प्रॉब्लम बॉक्स",
                icon = Icons.Default.NotificationImportant,
                selected = sidebarSection == "PROBLEM_BOX",
                badgeCount = disputesActive,
                onClick = { viewModel.selectAdminSidebar("PROBLEM_BOX") }
            )

            AdminTabChip(
                label = "सहायता अनुरोध",
                icon = Icons.Default.ContactSupport,
                selected = sidebarSection == "HELP_PANEL",
                badgeCount = helpReqActive,
                onClick = { viewModel.selectAdminSidebar("HELP_PANEL") }
            )

            AdminTabChip(
                label = "मैसेज चैट Box",
                icon = Icons.Default.Forum,
                selected = sidebarSection == "CHATS",
                badgeCount = 0,
                onClick = { viewModel.selectAdminSidebar("CHATS") }
            )
        }
    }
}

@Composable
fun AdminTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) Color.White else Color.White.copy(alpha = 0.2f),
        contentColor = if (selected) DarkSaffron else Color.White,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold)

            // Optional badge counts
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .background(CreditRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// 1. ADMIN DASHBOARD SECTION
@Composable
fun AdminDashboardSection(viewModel: StoreViewModel) {
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val debtorsList by viewModel.customerDebtList.collectAsStateWithLifecycle()
    val disputesList by viewModel.allDisputes.collectAsStateWithLifecycle()
    val unresolvedDisputes = disputesList.filter { !it.isResolved }

    var selectedIntervalState by remember { mutableStateOf("TOTAL") } // "TODAY", "7DAYS", "30DAYS", "TOTAL"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // BACKUP & CLOUD SYNCHRONIZER ENGINE WIDGET
        item {
            val context = LocalContext.current
            val cloudSyncing by viewModel.cloudSyncing.collectAsStateWithLifecycle()
            val lastSyncTime by viewModel.lastCloudSyncTime.collectAsStateWithLifecycle()
            val firebaseDbUrl by viewModel.firebaseDbUrl.collectAsStateWithLifecycle()
            val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
            
            var showUrlEditDialog by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, MainSaffron.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().testTag("backup_sync_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Cloud backup sync icon",
                                tint = DarkSaffron,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "क्लाउड बैकअप एवं एक्सेल एक्सपोर्ट बक्सा",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkSaffron
                            )
                        }

                        IconButton(
                            onClick = { showUrlEditDialog = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Edit database settings",
                                tint = DarkSaffron,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "सुरक्षित सर्वर यूआरएल: $firebaseDbUrl",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (lastSyncTime > 0L) {
                            "आखिरी सफल क्लाउड बैकअप: " + SimpleDateFormat("dd/MM hh:mm aa", Locale("hi")).format(Date(lastSyncTime))
                        } else {
                            "आखिरी सफल क्लाउड बैकअप: कभी नहीं (No sync yet)"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Cloud Sync Button
                        Button(
                            onClick = {
                                viewModel.backupSyncToCloud { success, message ->
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }
                            },
                            enabled = !cloudSyncing,
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
                            modifier = Modifier.weight(1.2f).height(40.dp).testTag("cloud_sync_trigger_btn")
                        ) {
                            if (cloudSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("सिंक हो रहा है...", fontSize = 11.sp, color = Color.White)
                            } else {
                                Icon(Icons.Default.CloudUpload, "Sync upload icon", modifier = Modifier.size(16.dp).padding(end = 2.dp))
                                Text("क्लाउड सिंक", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Export Balance Excel Sheet Button
                        Button(
                            onClick = {
                                val csvContent = viewModel.buildCustomerBalanceSheetCsv(debtorsList)
                                val intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, csvContent)
                                    putExtra(Intent.EXTRA_SUBJECT, "Customer_Balances_Balaji_Store_${System.currentTimeMillis()}.csv")
                                    type = "text/csv"
                                }
                                intent.setType("text/plain")
                                context.startActivity(Intent.createChooser(intent, "कस्टमर बैलेंस शीट बहीखाता एक्सपोर्ट"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier.weight(1f).height(40.dp).testTag("export_balance_sheet_btn")
                        ) {
                            Icon(Icons.Default.Download, "Download csv icon", modifier = Modifier.size(16.dp).padding(end = 2.dp))
                            Text("Excel बैलेंस", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        // Export All Bills/Transactions Page
                        Button(
                            onClick = {
                                val csvContent = viewModel.buildLedgerTransactionsCsv(allTransactions)
                                val intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, csvContent)
                                    putExtra(Intent.EXTRA_SUBJECT, "All_Transactions_Ledger_Balaji_Store_${System.currentTimeMillis()}.csv")
                                    type = "text/csv"
                                }
                                intent.setType("text/plain")
                                context.startActivity(Intent.createChooser(intent, "सभी लेनदेन बही-समीक्षा एक्सपोर्ट"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1)),
                            modifier = Modifier.weight(1f).height(40.dp).testTag("export_transactions_ledger_btn")
                        ) {
                            Icon(Icons.Default.InsertDriveFile, "Doc file icon", modifier = Modifier.size(16.dp).padding(end = 2.dp))
                            Text("Excel बहीखाता", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Database URL configuration dialog
            if (showUrlEditDialog) {
                var localUrl by remember { mutableStateOf(firebaseDbUrl) }
                Dialog(onDismissRequest = { showUrlEditDialog = false }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "फ़ायरबेस क्लाउड बैकअप यूआरएल",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkSaffron,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                "अपना Realtime Database API REST endpoint यहाँ सेट करें ताकि ऐप हटने पर भी इस यूआरएल पर डेटा सुरक्षित सिंक रहे।",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            OutlinedTextField(
                                value = localUrl,
                                onValueChange = { localUrl = it },
                                label = { Text("Database REST URL") },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { showUrlEditDialog = false }, modifier = Modifier.weight(1f)) {
                                    Text("रद्द करें")
                                }
                                Button(
                                    onClick = {
                                        viewModel.updateFirebaseDbUrl(localUrl)
                                        showUrlEditDialog = false
                                        Toast.makeText(context, "क्लाउड यूआरएल सफलतापूर्वक बदल गया!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
                                    modifier = Modifier.weight(1.5f)
                                ) {
                                    Text("सहेजें (Save)")
                                }
                            }
                        }
                    }
                }
            }
        }

        // INTERVAL TAB SELECTOR
        item {
            ScrollableRowIntervalSelector(
                selectedInterval = selectedIntervalState,
                onSelected = { selectedIntervalState = it }
            )
        }

        // CURRENT REVENUE ACCORDING TO INTERVAL SELECTOR
        item {
            val (creditSum, paymentSum, labelText) = when (selectedIntervalState) {
                "TODAY" -> Triple(metrics.todayCredit, metrics.todayPayment, "आज का दिन (Today's)")
                "7DAYS" -> Triple(metrics.sevenDaysCredit, metrics.sevenDaysPayment, "पिछले ७ दिनों का (Last 7 Days)")
                "30DAYS" -> Triple(metrics.thirtyDaysCredit, metrics.thirtyDaysPayment, "पिछले ३० दिनों का (Last 30 Days)")
                else -> Triple(metrics.totalCredit, metrics.totalPayment, "कुल लाइफटाइम (Total Lifetime)")
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "$labelText बही-विवरण",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkSaffron,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Total Credited sales this period
                        Column(
                            modifier = Modifier
                                .weight(1.5f)
                                .background(CreditRed.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .border(1.dp, CreditRed.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text("उधार दिया माल (+)", fontSize = 11.sp, color = CreditRed, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("₹ $creditSum", fontSize = 18.sp, fontWeight = FontWeight.Black, color = CreditRed)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = 0.65f,
                                color = CreditRed,
                                trackColor = CreditRed.copy(alpha = 0.15f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }

                        // Total collected payments this period
                        Column(
                            modifier = Modifier
                                .weight(1.5f)
                                .background(SuccessGreen.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .border(1.dp, SuccessGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text("नगद प्राप्त भुगतान (-)", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("₹ $paymentSum", fontSize = 18.sp, fontWeight = FontWeight.Black, color = SuccessGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = 0.85f,
                                color = SuccessGreen,
                                trackColor = SuccessGreen.copy(alpha = 0.15f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
        }

        // CRITICAL HIGH CONTRAST OUTSTANDING CREDIT SUM CARD OVER ALL TIMES
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, CreditRed, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PriorityHigh,
                            contentDescription = "Alert",
                            tint = CreditRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "कुल बकाया उधारी राशि (Total Outstanding Outstandings)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreditRed
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "₹ ${metrics.totalOutstanding}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CreditRed
                    )
                    Text(
                        text = "ये सभी श्रमिकों की कुल उधारी मिलाकर बकाया राशि है।",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // SPECIAL MONTHLY DIARY MONITOR (Requested: summary calculation of credit given vs collection)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, MainSaffron.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Month Tracker",
                            tint = MainSaffron
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "इस चालू महीने का जमा-खर्च (This Month's Tracker)",
                            fontWeight = FontWeight.Bold,
                            color = DarkSaffron,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Dilip Choudhary, इस महीने का कुल सामूहिक डेटा नीचे दिया गया है:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Credit item given this month
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("कुल सामान क्रेडिट दिया इस महीने:", fontSize = 13.sp)
                        Text("₹ ${metrics.thisMonthCreditGiven}", fontWeight = FontWeight.Bold, color = CreditRed)
                    }

                    // 2. Collection got this month
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("कुल नगद प्राप्त पेमेंट इस महीने:", fontSize = 13.sp)
                        Text("₹ ${metrics.thisMonthPaymentsRecv}", fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }

                    Divider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                    // 3. Pending payment of this month
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("इस महीने की मिलने वाली बाकी राशि:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("₹ ${metrics.thisMonthPendingToCollect}", fontWeight = FontWeight.ExtraBold, color = DarkSaffron)
                    }
                }
            }
        }

        // High Density Alert: Problem Box Indicator
        if (unresolvedDisputes.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectAdminSidebar("PROBLEM_BOX") }
                        .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFFF59E0B), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unresolvedDisputes.size.toString(),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "प्रॉब्लम बॉक्स (Problem Box UPDATE)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F)
                            )
                            Text(
                                text = "अंतिम प्राप्त शिकायत: \"${unresolvedDisputes.lastOrNull()?.comment ?: "लेंन-देन डिफरेंस"}\"",
                                fontSize = 10.sp,
                                color = Color(0xFFB45309),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Open Problem Box",
                            tint = Color(0xFFF59E0B)
                        )
                    }
                }
            }
        }

        item {
            DilipSwamyDigitalAssistantCard(
                viewModel = viewModel,
                debtorsList = debtorsList
            )
        }

        // HEADER FOR TOP DEBTORS LIST (Highest to lowest outstanding logic)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ListAlt,
                        contentDescription = "List Icon",
                        tint = DarkSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "सभी ग्राहक (उधारी के घटते क्रम में)",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "${debtorsList.size} एक्टिव ग्राहक",
                    fontSize = 12.sp,
                    color = MainSaffron,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (debtorsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("कोई एक्टिव ग्राहक रिकॉर्ड नहीं मिला!", color = Color.Gray)
                }
            }
        } else {
            items(debtorsList) { debtInfo ->
                CustomerDebtCard(
                    debtInfo = debtInfo,
                    onOpenLedger = {
                        viewModel.updateSearchBillInput(debtInfo.customer.billNumber.toString())
                        viewModel.searchBillNumber()
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ScrollableRowIntervalSelector(selectedInterval: String, onSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val intervals = listOf(
            Pair("TODAY", "आज का"),
            Pair("7DAYS", "७ दिन"),
            Pair("30DAYS", "३० दिन"),
            Pair("TOTAL", "लाइफटाइम (Total)")
        )

        intervals.forEach { (key, titleName) ->
            FilterChip(
                selected = selectedInterval == key,
                onClick = { onSelected(key) },
                label = { Text(titleName, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DarkSaffron,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun CustomerDebtCard(debtInfo: CustomerDebtInfo, onOpenLedger: () -> Unit) {
    val bNum = debtInfo.customer.getFormattedBillNumber()
    val hash = bNum.hashCode()
    val (bgColor, txtColor) = when (Math.abs(hash) % 5) {
        0 -> Pair(Color(0xFFFFEDD5), Color(0xFFC2410C)) // orange
        1 -> Pair(Color(0xFFDBEAFE), Color(0xFF1D4ED8)) // blue
        2 -> Pair(Color(0xFFF3E8FF), Color(0xFF7E22CE)) // purple
        3 -> Pair(Color(0xFFD1FAE5), Color(0xFF047857)) // emerald
        else -> Pair(Color(0xFFFFE4E6), Color(0xFFBE123C)) // rose
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenLedger() }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // High Density Avatar rounded-lg badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bgColor, RoundedCornerShape(10.dp))
                    .border(1.dp, txtColor.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = bNum,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = txtColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = debtInfo.customer.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${debtInfo.customer.companyName} | Ph: ${debtInfo.customer.phone}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹ ${debtInfo.outstanding}",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = if (debtInfo.outstanding > 0) CreditRed else SuccessGreen
                )
                Text(
                    text = if (debtInfo.outstanding > 0) "बकाया जमा" else "चुक्ता खाता",
                    fontSize = 9.sp,
                    color = if (debtInfo.outstanding > 0) CreditRed.copy(alpha = 0.8f) else SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Details",
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

// 2. ADMIN APPROVAL QUEUE SECTION (Approving Onboardings)
@Composable
fun AdminApproveQueueSection(viewModel: StoreViewModel) {
    val pendingList by viewModel.pendingRegistrations.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var customerToApprove by remember { mutableStateOf<Customer?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AssignmentLate,
                contentDescription = "Pending Approval",
                tint = MainSaffron
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "अधूरी ग्राहक अर्जियां (Approve Registrations)",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "ये वे ग्राहक हैं जिन्होंने ऐप के माध्यम से अपना नया रजिस्ट्रेशन भेजा है। दिलीप भाई, इन्हें अप्रूव करके आईडी क्रेडेंशियल्स असाइन करें।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (pendingList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckBox,
                        contentDescription = "All done",
                        tint = SuccessGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "रजिस्ट्रेशन की कोई भी अर्जी पेंडिंग नहीं है !",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(pendingList) { customer ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // User meta details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    customer.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Surface(
                                    color = PendingYellow.copy(alpha = 0.15f),
                                    contentColor = DarkSaffron,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "एक नई अर्जी",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("फ़ोन: ${customer.phone}", fontSize = 13.sp)
                            Text("ईमेल: ${customer.email}", fontSize = 13.sp)
                            Text("आधार नंबर: ${customer.aadharNumber}", fontSize = 13.sp)
                            Text("स्थायी पता: ${customer.address}", fontSize = 13.sp)
                            Text("कार्यरत कंपनी: ${customer.companyName}", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { customerToApprove = customer },
                                colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("approve_action_trigger_btn")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Check, contentDescription = "Accept")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("आईडी/पासवर्ड देकर अप्रूव करें", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Approval set credentials Dialog
        if (customerToApprove != null) {
            val selectedCust = customerToApprove!!
            Dialog(onDismissRequest = { customerToApprove = null }) {
                var newUsername by remember { mutableStateOf(selectedCust.name.filter { it.isLetter() }.take(6).lowercase() + "51") }
                var newPassword by remember { mutableStateOf("shree123") }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "क्रेडेंशियल्स असाइन करें",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkSaffron
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "कस्टमर: ${selectedCust.name}\nकंपनी: ${selectedCust.companyName}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp))

                        // Custom Login ID
                        OutlinedTextField(
                            value = newUsername,
                            onValueChange = { newUsername = it },
                            label = { Text("कस्टमर लॉगिन यूज़र ID *") },
                            placeholder = { Text("उदा: ramesh51") },
                            modifier = Modifier.fillMaxWidth().testTag("new_assigned_username")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom Password ONLY set by Dilip Choudhary
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("सुरक्षित पासवर्ड *") },
                            placeholder = { Text("उदा: balaji123") },
                            modifier = Modifier.fillMaxWidth().testTag("new_assigned_password")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { customerToApprove = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("रद्द करें")
                            }

                            Button(
                                onClick = {
                                    if (newUsername.isBlank() || newPassword.isBlank()) {
                                        Toast.makeText(context, "क्रेडेन्शियल्स खाली नहीं रख सकते!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.approveRegistration(
                                            customer = selectedCust,
                                            adminSuppliedUsername = newUsername,
                                            adminSuppliedPassword = newPassword
                                        )
                                        customerToApprove = null
                                        Toast.makeText(context, "${selectedCust.name} का खात्ता अप्रूव होकर चालू हो गया!", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier.weight(1.5f).testTag("confirm_approval_action_btn")
                            ) {
                                Text("खाता चालू करें", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. ADMIN DIRECT ONBOARD/ADD CLIENT
@Composable
fun AdminDirectAddSection(viewModel: StoreViewModel) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var aadhar by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.PersonAddAlt1,
                contentDescription = "Direct register icon",
                tint = MainSaffron
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "नया एक्टिव ग्राहक जोड़ें (New Registration)",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "इस फार्म की मदद से दिलीप चौधरी सीधे किसी श्रमिक का विवरण भरकर उसका डिजिटल खाता तुरंत चालू कर सकते हैं।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            lineHeight = 16.sp
        )

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("श्रमिक / ग्राहक का नाम *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Phone & Email
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.all { char -> char.isDigit() }) phone = it },
                    label = { Text("मोबाइल नंबर *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("ईमेल ID *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Aadhar & Company
                OutlinedTextField(
                    value = aadhar,
                    onValueChange = { aadhar = it },
                    label = { Text("आधार नंबर (12-digit) *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("वर्किंग कंपनी (कंपनी का नाम) *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("स्थायी निवास पता *") },
                    modifier = Modifier.fillMaxWidth().height(70.dp)
                )

                Divider(modifier = Modifier.padding(vertical = 16.dp))

                Text(
                    "सुरक्षा लॉगिन क्रेडेंशियल्स",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DarkSaffron,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Login ID (Username)
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("यूज़र लॉगिन ID *") },
                    placeholder = { Text("उदा: suresh54") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("खाता पासवर्ड *") },
                    placeholder = { Text("उदा: suresh123") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank() || email.isBlank() || aadhar.isBlank() || companyName.isBlank() || address.isBlank() || username.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "कृपया संपूर्ण जानकारी भरें!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.createCustomerDirectly(
                                name = name,
                                phone = phone,
                                email = email,
                                aadhar = aadhar,
                                address = address,
                                companyName = companyName,
                                usernameSet = username,
                                passwordSet = password
                            )
                            Toast.makeText(context, "$name का डिजिटल ख़ाता थेट एक्टिवेट हो गया है!", Toast.LENGTH_LONG).show()
                            // Clear inputs
                            name = ""
                            phone = ""
                            email = ""
                            aadhar = ""
                            address = ""
                            companyName = ""
                            username = ""
                            password = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("ग्राहक थेट एक्टिवेट करें", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 4. ADMIN PROBLEM BOX (Dispute Log review)
@Composable
fun AdminProblemBoxSection(viewModel: StoreViewModel) {
    val disputesList by viewModel.allDisputes.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.NotificationImportant,
                contentDescription = "Alerts",
                tint = CreditRed
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "प्रॉब्लम बॉक्स (Disputes Panel)",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "जब ग्राहक को अपने खाते में किसी लेंन-देन पर संदेह होता है, तो वह वहां से शिकायत दर्ज करता है। वे यहाँ शिकायत देख कर उनका समाधान कर सकते हैं।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            lineHeight = 16.sp
        )

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        val pendingDisputes = disputesList.filter { !it.isResolved }

        if (pendingDisputes.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Mood,
                        contentDescription = "Happy",
                        tint = SuccessGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "प्रॉब्लम बॉक्स खाली है! कोई भी शिकायत पेंडिंग नहीं है।",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pendingDisputes) { disp ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CreditRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Dispute Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = disp.customerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "बिल नंबर: ${String.format("%03d", disp.customerBillNumber)}",
                                        fontSize = 11.sp,
                                        color = MainSaffron,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                ActionChipDispute(isResolved = disp.isResolved)
                            }

                            Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                            // Dispute Details
                            Text(
                                text = "शिकायत का विवरण (Comments):",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "“${disp.comment}”",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "शिकायत का समय: ${formatTimestamp(disp.timestamp)}",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    viewModel.resolveDispute(disp.id)
                                    Toast.makeText(context, "विवाद का निपटारा किया गया!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Beenhere, contentDescription = "Resolve", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("विवाद का निपटारा करें (Resolve & Close)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionChipDispute(isResolved: Boolean) {
    Surface(
        color = if (isResolved) SuccessGreen.copy(alpha = 0.15f) else CreditRed.copy(alpha = 0.15f),
        contentColor = if (isResolved) SuccessGreen else CreditRed,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(if (isResolved) SuccessGreen else CreditRed, CircleShape)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isResolved) "हल हो गया" else "गड़बड़ी शिकायत",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// --- ADMIN ACTION ON INDIVIDUAL LEDGER/ACCOUNT ---
@Composable
fun CustomerLedgerAdminPage(viewModel: StoreViewModel) {
    val context = LocalContext.current
    val customer by viewModel.searchedCustomer.collectAsStateWithLifecycle()
    val ledger by viewModel.customerLedger.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("CREDIT") } // "CREDIT" (add credit item), "PAYMENT" (repayment collection)

    // Form items
    var description by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }

    if (customer == null) return
    val cust = customer!!

    val totalCredit = ledger.filter { it.type == "ITEM" }.sumOf { it.amount }
    val totalPaid = ledger.filter { it.type == "PAYMENT" }.sumOf { it.amount }
    val outstanding = totalCredit - totalPaid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Go back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { viewModel.clearSearchedCustomer() },
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go back", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("वापस (Main Panel)")
                }
            }

            Text(
                text = "बिल # ${cust.getFormattedBillNumber()}",
                fontWeight = FontWeight.Bold,
                color = DarkSaffron,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Worker Summary Info Profile Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MainSaffron.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(DarkSaffron.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBox, contentDescription = "Worker", tint = DarkSaffron)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "कंपनी: ${cust.companyName} | फ़ोन: ${cust.phone}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("कुल उधारी खाता शेष (Current Balance due):", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "₹ $outstanding",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (outstanding > 0) CreditRed else SuccessGreen
                        )
                    }

                    Surface(
                        color = if (outstanding > 0) CreditRed.copy(alpha = 0.1f) else SuccessGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.border(1.dp, if (outstanding > 0) CreditRed else SuccessGreen, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = if (outstanding > 0) "उधारी बकाया है" else "खाता साफ़ है",
                            color = if (outstanding > 0) CreditRed else SuccessGreen,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // DOUBLE ACTION BOX SYSTEM (Add Item Credit vs Add payment Repayment)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                TabRow(
                    selectedTabIndex = if (activeTab == "CREDIT") 0 else 1,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    contentColor = DarkSaffron
                ) {
                    Tab(
                        selected = activeTab == "CREDIT",
                        onClick = { activeTab = "CREDIT"; description = ""; amountStr = "" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = "Credit", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("सामान उधार दें (+ ID)", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeTab == "PAYMENT",
                        onClick = { activeTab = "PAYMENT"; description = "नगद प्राप्त भुगतान"; amountStr = "" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Payments, contentDescription = "Repay", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("भुगतान जमा करें (- Pay)", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (activeTab == "CREDIT") "सामान का विवरण व उधारी जोड़ें" else "श्रमिक भुगतान जमा करें",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 1. Transaction description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(if (activeTab == "CREDIT") "सामान एवं मात्रा विवरण *" else "भुगतान टिप्पणी/विवरण *") },
                        placeholder = { Text(if (activeTab == "CREDIT") "उदा: घी २ किलो, फॉर्चून तेल 3ली, चायपत्ती" else "उदा: सैलरी द्वारा पेमेंट, आंशिक पेमेंट") },
                        modifier = Modifier.fillMaxWidth().testTag("tx_desc_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Transaction Amount
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amountStr = it },
                        label = { Text("कुल राशि (₹ रुपए में) *") },
                        placeholder = { Text("उदा: 480") },
                        modifier = Modifier.fillMaxWidth().testTag("tx_amount_input"),
                        leadingIcon = { Text("₹", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull()
                            if (description.isBlank() || amt == null || amt <= 0) {
                                Toast.makeText(context, "कृपया वैध विवरण और राशि भरें!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.addLedgerEntry(
                                    billNo = cust.billNumber,
                                    type = if (activeTab == "CREDIT") "ITEM" else "PAYMENT",
                                    description = description,
                                    amount = amt
                                )
                                Toast.makeText(context, "डिजिटल खाता बही अपडेट की गई!", Toast.LENGTH_SHORT).show()
                                description = if (activeTab == "CREDIT") "" else "नगद प्राप्त भुगतान"
                                amountStr = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeTab == "CREDIT") CreditRed else SuccessGreen
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tx_submit_btn")
                    ) {
                        Text(
                            text = if (activeTab == "CREDIT") "खाता में उधारी जोड़ें" else "खाता में जमा करें",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // LEDGER HISTORY ROWS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "लेंन-देन का इतिहास (Ledger History)",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                "${ledger.size} प्रविष्टियां",
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (ledger.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("इस ग्राहक का कोई लेन-देन इतिहास नहीं है!", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            ledger.forEach { tx ->
                LedgerRowView(
                    tx = tx,
                    isAdmin = true,
                    onDelete = {
                        viewModel.deleteTransaction(tx)
                        Toast.makeText(context, "लेनदेन डिलीट किया गया!", Toast.LENGTH_SHORT).show()
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}


// Shared transaction list row view modifier
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LedgerRowView(
    tx: Transaction,
    isAdmin: Boolean,
    onDelete: () -> Unit = {},
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = { onLongClick() }
            )
            .border(
                1.dp,
                if (tx.type == "ITEM") CreditRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                RoundedCornerShape(10.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circle Badge type
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (tx.type == "ITEM") CreditRed.copy(alpha = 0.12f) else SuccessGreen.copy(alpha = 0.12f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (tx.type == "ITEM") Icons.Default.ShoppingCart else Icons.Default.Paid,
                        contentDescription = tx.type,
                        tint = if (tx.type == "ITEM") CreditRed else SuccessGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = tx.description,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatTimestamp(tx.timestamp),
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (tx.type == "ITEM") "- ₹ ${tx.amount}" else "+ ₹ ${tx.amount}",
                    color = if (tx.type == "ITEM") CreditRed else SuccessGreen,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    textAlign = TextAlign.End
                )

                if (isAdmin) {
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Delete",
                            tint = CreditRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}


// --- 4. CUSTOMER VIEW DASHBOARD PANEL ---
@Composable
fun CustomerDashboardScreen(viewModel: StoreViewModel) {
    val context = LocalContext.current
    val customer by viewModel.currentUser.collectAsStateWithLifecycle()
    val ledger by viewModel.customerLedger.collectAsStateWithLifecycle()

    val notifications by viewModel.getNotificationsForUser(customer?.username ?: "").collectAsStateWithLifecycle(initialValue = emptyList())
    val unreadNotifications = remember(notifications) { notifications.filter { !it.isRead } }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    var showDisputeModal by remember { mutableStateOf(false) }
    var selectedDisputeTx by remember { mutableStateOf<Transaction?>(null) }
    var disputeComment by remember { mutableStateOf("") }
    var showReceiptDetailsModal by remember { mutableStateOf(false) }

    // Toggle for testing 15th payment reminder popup/banner
    var simulate15thDay by remember { mutableStateOf(false) }

    if (customer == null) return
    val cust = customer!!

    val totalCredit = ledger.filter { it.type == "ITEM" }.sumOf { it.amount }
    val totalPaid = ledger.filter { it.type == "PAYMENT" }.sumOf { it.amount }
    val outstanding = totalCredit - totalPaid

    // Actual calendar 15th calculation
    val todayCalendar = Calendar.getInstance()
    val is15thActual = todayCalendar.get(Calendar.DAY_OF_MONTH) == 15
    val showPaymentReminderBanner = is15thActual || simulate15thDay

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Extreme Warning Pulse Banner (Common Sense Feature #2)
        if (unreadNotifications.isNotEmpty()) {
            val alert = unreadNotifications.first()
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CreditRed.copy(alpha = 0.08f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .border(
                        BorderStroke(
                            2.dp,
                            CreditRed.copy(alpha = pulseAlpha)
                        ),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning Alert",
                            tint = CreditRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "अति-आवश्यक उधारी तगादा चेतावनी! ⚠️",
                            color = CreditRed,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "प्रो. दिलीप कुमार चौधरी सर की तरफ से सख्त चेतावनी सन्देश आया है आपके लिए:",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = alert.message,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.sp,
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, CreditRed.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                viewModel.markAllNotificationsRead(cust.username)
                                Toast.makeText(context, "चेतावनी को पढ़ा हुआ मार्क किया गया 👍", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreditRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Read", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("मैंने पूरा हिसाब पढ़ लिया है ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Customer panel header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "डिजिटल खाता लॉग",
                    fontSize = 14.sp,
                    color = MainSaffron,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "SHREE BALAJI STORE",
                    fontSize = 18.sp,
                    color = DarkSaffron,
                    fontWeight = FontWeight.Black
                )
            }

            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .testTag("customer_logout_btn")
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Log out", tint = DarkSaffron)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Worker Personal Meta Data Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MainSaffron.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MainSaffron.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cust.getFormattedBillNumber(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = DarkSaffron
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "कंपनी: ${cust.companyName} | फ़ोन: ${cust.phone}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(8.dp))

                // Outstanding debt banner
                Text(
                    "आपका कुल बकाया हिसाब (Total Outstanding Due):",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹ $outstanding",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = if (outstanding > 0) CreditRed else SuccessGreen
                    )

                    Surface(
                        color = if (outstanding > 0) CreditRed.copy(alpha = 0.12f) else SuccessGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (outstanding > 0) "पेमेंट अभी बाकी है" else "हिसाब पूर्ण है",
                            color = if (outstanding > 0) CreditRed else SuccessGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Chatroom Card
        var showChatDialog by remember { mutableStateOf(false) }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MainSaffron.copy(alpha = 0.05f)),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, MainSaffron.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(MainSaffron.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = "Chat icon",
                            tint = DarkSaffron,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "बहीखाता लाइव चैट",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = DarkSaffron
                        )
                        Text(
                            text = "दुकानदार से सीधा हिसाब-किताब चैट करें",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
                Button(
                    onClick = { showChatDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("चैट रूम खोलें", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        if (showChatDialog) {
            val messages by viewModel.allChatMessages.collectAsStateWithLifecycle()
            val custMessages = messages.filter { 
                (it.sender == cust.username && it.recipient == "dilip") || 
                (it.sender == "dilip" && it.recipient == cust.username)
            }
            
            Dialog(onDismissRequest = { showChatDialog = false }) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(MainSaffron.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Forum, contentDescription = "Chat", tint = DarkSaffron, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = "श्री बालाजी स्टोर चैट", fontWeight = FontWeight.Black, fontSize = 16.sp, color = DarkSaffron)
                                    Text(text = "प्रो: दिलीप चौधरी भाई", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            IconButton(onClick = { showChatDialog = false }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                            }
                        }
                        
                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                        
                        // Conversational Chat Screen
                        val custScrollState = rememberLazyListState()
                        LaunchedEffect(custMessages.size) {
                            if (custMessages.isNotEmpty()) {
                                custScrollState.animateScrollToItem(custMessages.size - 1)
                            }
                        }
                        
                        LazyColumn(
                            state = custScrollState,
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (custMessages.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier.fillParentMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "कोई पिछला संदेश नहीं मिला है। बातचीत शुरू करने के लिए नीचे संदेश टाइप करें!",
                                            color = Color.LightGray,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(24.dp)
                                        )
                                    }
                                }
                            } else {
                                items(custMessages) { msg ->
                                    val isMe = msg.sender == cust.username
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                                    ) {
                                        Card(
                                            shape = RoundedCornerShape(
                                                topStart = 12.dp,
                                                topEnd = 12.dp,
                                                bottomStart = if (isMe) 12.dp else 0.dp,
                                                bottomEnd = if (isMe) 0.dp else 12.dp
                                            ),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isMe) MainSaffron.copy(alpha = 0.15f) else Color(0xFFF1F5F9)
                                            ),
                                            modifier = Modifier.widthIn(max = 240.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(text = msg.content, fontSize = 14.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                                                val timeStr = sdf.format(java.util.Date(msg.timestamp))
                                                Text(
                                                    text = timeStr,
                                                    fontSize = 9.sp,
                                                    color = Color.Gray,
                                                    modifier = Modifier.align(Alignment.End)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Input bar area
                        var userMsgText by remember { mutableStateOf("") }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = userMsgText,
                                onValueChange = { userMsgText = it },
                                placeholder = { Text("पूछें या संदेश लिखें...") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            IconButton(
                                onClick = {
                                    if (userMsgText.isNotBlank()) {
                                        viewModel.sendChatMessage(cust.username, "dilip", userMsgText)
                                        userMsgText = ""
                                    }
                                },
                                modifier = Modifier
                                    .background(DarkSaffron, CircleShape)
                                    .size(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Received alerts log panel for the logged in worker / customer (Common Sense Feature #3)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Notification Alerts History",
                        tint = DarkSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "प्राप्त आवश्यक तागादा अलर्ट इतिहास (${notifications.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (notifications.isEmpty()) {
                    Text(
                        text = "आपको श्री बालाजी स्टोर से अभी तक कोई आधिकारिक सिस्टम चेतावनी सन्देश नहीं मिला है।",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        notifications.forEach { item ->
                            val isUnread = !item.isRead
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isUnread) CreditRed.copy(alpha = 0.04f) else Color.Gray.copy(alpha = 0.03f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isUnread) CreditRed.copy(alpha = 0.15f) else Color.LightGray.copy(alpha = 0.3f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isUnread) "🔴 अपठित चेतावनी (Unread)" else "🟢 पठित (Read)",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUnread) CreditRed else SuccessGreen
                                        )
                                        Text(
                                            text = formatTimestamp(item.timestamp),
                                            fontSize = 9.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.message,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // REQUESTED: 15TH MONTH DUE POPUP/BANNER REMINDER ALERT DISPLAY
        if (showPaymentReminderBanner) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2E9)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .border(2.dp, SandAccent, RoundedCornerShape(12.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationImportant,
                                contentDescription = "Reminder Alert",
                                tint = DarkSaffron,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "पेमेंट सुचना (Payment Reminder Date)",
                                fontWeight = FontWeight.Bold,
                                color = DarkSaffron,
                                fontSize = 14.sp
                            )
                        }

                        // Close simulation helper
                        IconButton(onClick = { simulate15thDay = false }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = DarkSaffron)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "कृपया ध्यान दें: आज महीने की १५ तारीख आ चुकी है। कृपया श्री बालाजी स्टोर आकर दिलीप भाई के पास अपनी बकाया राशि ₹ $outstanding जमा करवाएं।",
                        fontSize = 13.sp,
                        color = Color.Black,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Demo Helper bar to toggle the 15th of the month reminder banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "Simulate",
                        tint = MainSaffron,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "१५ तारीख का नोटिफिकेशन चेक करें:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Switch(
                    checked = simulate15thDay,
                    onCheckedChange = { simulate15thDay = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = DarkSaffron)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CHRONOLOGICAL DATA DIARY LIST
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "मेरा डिजिटल खाता बही (My Ledger Logs)",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                "${ledger.size} एंट्री",
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.HelpOutline,
                    contentDescription = "Tip",
                    tint = CreditRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "टिप: लेनदेन में कोई गड़बड़ी शिकायत दर्ज करने के लिए, उस प्रविष्टि (Entry) को दबाकर रखें।",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 15.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (ledger.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("आपका यहाँ अभी कोई लेनदेन इतिहास नहीं है।", color = Color.Gray)
            }
        } else {
            ledger.forEach { tx ->
                LedgerRowView(
                    tx = tx,
                    isAdmin = false,
                    onClick = {
                        selectedDisputeTx = tx
                        showReceiptDetailsModal = true
                    },
                    onLongClick = {
                        selectedDisputeTx = tx
                        showReceiptDetailsModal = true
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // AUTO-PROMPTING COMPLAINT & E-RECEIPT DETAIL MODAL SYSTEM
        if (showReceiptDetailsModal && selectedDisputeTx != null) {
            val rxTx = selectedDisputeTx!!
            TransactionDetailsReceiptDialog(
                tx = rxTx,
                customerName = cust.name,
                onReportAutoIssue = { autoMsg ->
                    viewModel.reportDispute(
                        transactionId = rxTx.id,
                        customerBillNo = cust.billNumber,
                        customerName = cust.name,
                        commentInput = autoMsg
                    )
                },
                onOpenCustomIssue = {
                    disputeComment = ""
                    showDisputeModal = true
                },
                onDismiss = { showReceiptDetailsModal = false }
            )
        }

        // DISPUTE DIALOG FORM ON MOUSE LONG CLICK
        if (showDisputeModal && selectedDisputeTx != null) {
            val dispTx = selectedDisputeTx!!
            Dialog(onDismissRequest = { showDisputeModal = false }) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "शिकायत रिपोर्ट (Dispute Account Entry)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = CreditRed
                            )
                            IconButton(onClick = { showDisputeModal = false }, modifier = Modifier.size(16.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        // Original transaction description info
                        Text(
                            text = "चुनी गई प्रविष्टि:",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${dispTx.description} (₹ ${dispTx.amount}) - ${formatTimestamp(dispTx.timestamp)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Detailed comment with word-count limits (Max 100 words text constraint)
                        OutlinedTextField(
                            value = disputeComment,
                            onValueChange = { disputeComment = it },
                            label = { Text("गड़बड़ी विवरण (टिप्पणी दर्ज करें) *") },
                            placeholder = { Text("दिलीप भाई, मैंने इस दिन यह सामान नहीं लिया था...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .testTag("dispute_comment_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                        )

                        val wordCount = disputeComment.trim().split("\\s+".toRegex()).count { it.isNotEmpty() }
                        Text(
                            text = "शब्द सीमा: $wordCount/100 words",
                            fontSize = 10.sp,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            textAlign = TextAlign.End,
                            color = if (wordCount > 100) CreditRed else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDisputeModal = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("रद्द करें")
                            }

                            Button(
                                onClick = {
                                    if (disputeComment.isBlank()) {
                                        Toast.makeText(context, "विवरण खाली नहीं रख सकते!", Toast.LENGTH_SHORT).show()
                                    } else if (wordCount > 100) {
                                        Toast.makeText(context, "विवरण १०० शब्दों के भीतर होना चाहिए!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.reportDispute(
                                            transactionId = dispTx.id,
                                            customerBillNo = cust.billNumber,
                                            customerName = cust.name,
                                            commentInput = disputeComment
                                        )
                                        showDisputeModal = false
                                        Toast.makeText(context, "शिकायत दिलीप चौधरी के प्रॉब्लम बॉक्स में भेजी गई!", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CreditRed),
                                modifier = Modifier.weight(1.5f).testTag("dispute_submit_btn")
                            ) {
                                Text("शिकायत दर्ज करें", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun TransactionDetailsReceiptDialog(
    tx: Transaction,
    customerName: String,
    onReportAutoIssue: (comment: String) -> Unit,
    onOpenCustomIssue: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            border = BorderStroke(1.dp, if (tx.type == "ITEM") CreditRed.copy(alpha = 0.3f) else SuccessGreen.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Royal Invoice Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (tx.type == "ITEM") CreditRed.copy(alpha = 0.08f) else SuccessGreen.copy(alpha = 0.08f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "★ श्री बालाजी स्टोर अधिकृत पर्ची ★",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.type == "ITEM") CreditRed else SuccessGreen
                        )
                        Text(
                            text = "ई-रसीद प्रविष्टि संख्या: TXN-${tx.id + 1000}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Large Amount Head
                Text(
                    text = if (tx.type == "ITEM") "उधार माल (Credit Given)" else "नकद जमा (Cash Deposited)",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "₹${tx.amount}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (tx.type == "ITEM") CreditRed else SuccessGreen
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Detail Fields Table
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReceiptRow(label = "दिनांक (Date):", value = SimpleDateFormat("dd MMMM yyyy", Locale("hi")).format(Date(tx.timestamp)))
                    ReceiptRow(label = "समय (Time):", value = SimpleDateFormat("hh:mm aa", Locale("hi")).format(Date(tx.timestamp)))
                    ReceiptRow(label = "विवरण/विवरणी:", value = tx.description)
                    ReceiptRow(label = "सत्यापन स्थिति:", value = "डिजिटल हस्ताक्षरित ✓")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))

                // Options/Issue Actions
                Text(
                    "क्या इस लेनदेन में कोई समस्या/गड़बड़ी है?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Button: Amount Problem Auto dispute
                OutlinedButton(
                    onClick = {
                        val disputeMsg = "पैसे या एंट्री राशि में दिक्कत: राशि ₹${tx.amount} जमा करने या गणना में विसंगति है।"
                        onReportAutoIssue(disputeMsg)
                        onDismiss()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreditRed),
                    border = BorderStroke(1.dp, CreditRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).padding(bottom = 6.dp)
                ) {
                    Icon(Icons.Default.TrendingDown, "Money issue Icon", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("पैसे/राशि में दिक्कत है (Auto-Report)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Button: Incorrect Item Auto dispute
                OutlinedButton(
                    onClick = {
                        val disputeMsg = "गलत सामान एंट्री: 'विवरण: ${tx.description}' - मैंने यह सामान नहीं लिया था।"
                        onReportAutoIssue(disputeMsg)
                        onDismiss()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkSaffron),
                    border = BorderStroke(1.dp, DarkSaffron.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).padding(bottom = 6.dp)
                ) {
                    Icon(Icons.Default.RemoveShoppingCart, "Wrong entry Icon", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("समान नहीं लिया/गलत एंट्री है (Auto-Report)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // WhatsApp Share
                    OutlinedButton(
                        onClick = {
                            val msg = """
                                🧾 *श्री बालाजी स्टोर - लेनदेन विवरण* 🧾
                                👤 *ग्राहक:* $customerName
                                📅 *तारीख:* ${SimpleDateFormat("dd/MM/yyyy hh:mm aa", Locale("hi")).format(Date(tx.timestamp))}
                                💸 *प्रकार:* ${if (tx.type == "ITEM") "उधार सामान" else "जमा नकद"}
                                💰 *राशि:* ₹${tx.amount}
                                📝 *विवरण:* ${tx.description}
                                ---------------------------------
                                *प्रोप्राइटर: दिलीप चौधरी*
                            """.trimIndent()
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, msg)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "रसीद साझा करें"))
                        },
                        modifier = Modifier.weight(1f).height(45.dp)
                    ) {
                        Text("शेयर (Share)", fontSize = 11.sp)
                    }

                    // Write Custom Message
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenCustomIssue()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                        modifier = Modifier.weight(1.2f).height(45.dp)
                    ) {
                        Text("विवरण लिखें", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1.5f), textAlign = TextAlign.End)
    }
}

@Composable
fun AdminHelpPanelSection(viewModel: StoreViewModel) {
    val helpReqAll by viewModel.allHelpRequests.collectAsStateWithLifecycle()
    val approvedCustomers by viewModel.approvedCustomers.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedRequestToResetPassword by remember { mutableStateOf<HelpRequest?>(null) }
    var selectedRequestToDeleteCustomer by remember { mutableStateOf<HelpRequest?>(null) }

    var newCustomerPasswordInput by remember { mutableStateOf("") }
    
    // Sort unresolved first, then newest first
    val sortedRequests = remember(helpReqAll) {
        helpReqAll.sortedWith(compareBy<HelpRequest> { it.isResolved }.thenByDescending { it.timestamp })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "ग्राहक सहायता अनुरोध पैनल",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkSaffron
                )
                Text(
                    "पासवर्ड रीसेट एवं हेल्प अर्जियों का समाधान यहाँ करें",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Surface(
                color = DarkSaffron.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "${sortedRequests.filter { !it.isResolved }.size} पेंडिंग",
                    color = DarkSaffron,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (sortedRequests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "No help requests icon",
                        tint = SuccessGreen.copy(alpha = 0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("कोई सहायता अनुरोध या हेल्प अर्जियां अभी उपलब्ध नहीं हैं!", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sortedRequests) { hr ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (hr.isResolved) MaterialTheme.colorScheme.surface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (hr.isResolved) 0.dp else 2.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (hr.isResolved) Color.LightGray.copy(alpha = 0.4f) else DarkSaffron.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("help_request_card_${hr.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (hr.isResolved) Icons.Default.CheckCircle else Icons.Default.Pending,
                                        contentDescription = "Status",
                                        tint = if (hr.isResolved) SuccessGreen else PendingYellow,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "बिल नंबर: ${hr.phoneOrBill}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = formatTimestamp(hr.timestamp),
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Customer name
                            Text(
                                text = "ग्राहक का नाम: ${hr.name}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Details message
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = hr.comment,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.testTag("help_request_comment_${hr.id}")
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Action buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!hr.isResolved) {
                                    Button(
                                        onClick = {
                                            viewModel.resolveHelpRequest(hr.id)
                                            Toast.makeText(context, "अनुरोध हल चिह्नित किया गया!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.weight(1.2f).height(38.dp).testTag("resolve_help_btn_${hr.id}")
                                    ) {
                                        Text("हल चिह्नित करें", fontSize = 11.sp, color = Color.White)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            viewModel.deleteHelpRequest(hr.id)
                                            Toast.makeText(context, "अनुरोध इतिहास से हटाया गया!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                                        modifier = Modifier.weight(1.2f).height(38.dp)
                                    ) {
                                        Text("इतिहास साफ करें", fontSize = 11.sp, color = Color.DarkGray)
                                    }
                                }

                                // Quick Password Setup Option
                                OutlinedButton(
                                    onClick = {
                                        selectedRequestToResetPassword = hr
                                        newCustomerPasswordInput = ""
                                    },
                                    border = BorderStroke(1.dp, MainSaffron),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkSaffron),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Text("पासवर्ड बदलें", fontSize = 11.sp)
                                }

                                // Danger: Close Account entirely Option
                                OutlinedButton(
                                    onClick = {
                                        selectedRequestToDeleteCustomer = hr
                                    },
                                    border = BorderStroke(1.dp, CreditRed.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreditRed),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Text("खाता बंद करें", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Password Reset Modal Screen
        if (selectedRequestToResetPassword != null) {
            val req = selectedRequestToResetPassword!!
            Dialog(onDismissRequest = { selectedRequestToResetPassword = null }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ग्राहक का नया पासवर्ड बनाएं",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkSaffron,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "ग्राहक '${req.name}' (बिल नं: ${req.phoneOrBill}) के लिए नया सुरक्षित पासवर्ड यहाँ दर्ज करें।",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = newCustomerPasswordInput,
                            onValueChange = { newCustomerPasswordInput = it },
                            placeholder = { Text("नया पासवर्ड प्रविष्ट करें") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedRequestToResetPassword = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("रद्द करें")
                            }
                            Button(
                                onClick = {
                                    if (newCustomerPasswordInput.isBlank()) {
                                        Toast.makeText(context, "पासवर्ड खाली नहीं हो सकता!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val custObj = approvedCustomers.find { it.billNumber.toString() == req.phoneOrBill }
                                        if (custObj == null) {
                                            Toast.makeText(context, "त्रुटि: ग्राहक खाता (बिल नंबर: ${req.phoneOrBill}) डेटाबेस में नहीं मिला!", Toast.LENGTH_LONG).show()
                                        } else {
                                            viewModel.updateCustomerPassword(custObj, newCustomerPasswordInput)
                                            viewModel.resolveHelpRequest(req.id) // Automatically resolve customer request
                                            selectedRequestToResetPassword = null
                                            Toast.makeText(context, "ग्राहक '${req.name}' का पासवर्ड बदला गया एवं अर्जी हल की गई!", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
                                modifier = Modifier.weight(1.5f)
                            ) {
                                Text("नया पासवर्ड सेट करें", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 2. Close Account & Delete Customer Modal Screen
        if (selectedRequestToDeleteCustomer != null) {
            val req = selectedRequestToDeleteCustomer!!
            Dialog(onDismissRequest = { selectedRequestToDeleteCustomer = null }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, CreditRed),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "⚠️ सावधान: खाता बंद व डेटा हटाएं?",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreditRed,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "क्या आप ग्राहक '${req.name}' (बिल नं: ${req.phoneOrBill}) का खाता बंद करना चाहते हैं? इससे उनका समस्त बहीखाता इतिहास एवं रजिस्ट्रेशन डेटा स्थायी रूप से डिलीट कर दिया जाएगा। यह क्रिया वापस नहीं ली जा सकती!",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedRequestToDeleteCustomer = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("रद्द करें")
                            }
                            Button(
                                onClick = {
                                    val custObj = approvedCustomers.find { it.billNumber.toString() == req.phoneOrBill }
                                    if (custObj == null) {
                                        Toast.makeText(context, "त्रुटि: ग्राहक खाता (बिल नंबर: ${req.phoneOrBill}) डेटाबेस में नहीं मिला!", Toast.LENGTH_LONG).show()
                                    } else {
                                        viewModel.deleteCustomerAccountAndData(custObj)
                                        viewModel.resolveHelpRequest(req.id)
                                        selectedRequestToDeleteCustomer = null
                                        Toast.makeText(context, "ग्राहक खाता और समस्त डेटा डिलीट कर दिया गया है!", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CreditRed),
                                modifier = Modifier.weight(1.5f)
                            ) {
                                Text("खाता स्थायी डिलीट करें", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- ADMIN IN-APP CHAT INBOX SYSTEM ---
@Composable
fun AdminChatsSection(viewModel: StoreViewModel) {
    val customers by viewModel.approvedCustomers.collectAsStateWithLifecycle()
    val messages by viewModel.allChatMessages.collectAsStateWithLifecycle()
    
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (selectedCustomer == null) {
            // Master message thread overview lists
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "ग्राहक चैट इनबॉक्स (Store Chatroom)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkSaffron,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                if (customers.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("कोई भी सक्रिय ग्राहक नहीं मिला।", color = Color.Gray, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(customers) { cust ->
                            val custMessages = messages.filter { 
                                (it.sender == cust.username && it.recipient == "dilip") || 
                                (it.sender == "dilip" && it.recipient == cust.username)
                            }
                            val lastMsg = custMessages.lastOrNull()?.content ?: "कोई वार्तालाप नहीं हुआ है"
                            val lastMsgTimeStr = custMessages.lastOrNull()?.let {
                                val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                                sdf.format(java.util.Date(it.timestamp))
                            } ?: ""
                            
                            Card(
                                onClick = { selectedCustomer = cust },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MainSaffron.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(MainSaffron.copy(alpha = 0.12f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cust.getFormattedBillNumber(),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DarkSaffron,
                                            fontSize = 14.sp
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = cust.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = lastMsgTimeStr,
                                                color = Color.Gray,
                                                fontSize = 10.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = lastMsg,
                                            color = Color.Gray,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Chat detail layout pane with selected customer
            val cust = selectedCustomer!!
            val custMessages = messages.filter { 
                (it.sender == cust.username && it.recipient == "dilip") || 
                (it.sender == "dilip" && it.recipient == cust.username)
            }
            
            Column(modifier = Modifier.fillMaxSize()) {
                // Thread head elements
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedCustomer = null }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkSaffron)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MainSaffron.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cust.getFormattedBillNumber(),
                            fontWeight = FontWeight.Black,
                            color = DarkSaffron,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = cust.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = "दूकान का हिसाब बहीखाता विवरण चैट", fontSize = 11.sp, color = Color.Gray)
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 12.dp))
                
                // Conversational Bubbles
                val listState = rememberLazyListState()
                LaunchedEffect(custMessages.size) {
                    if (custMessages.isNotEmpty()) {
                        listState.animateScrollToItem(custMessages.size - 1)
                    }
                }
                
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(custMessages) { msg ->
                        val isAdmin = msg.sender == "dilip"
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (isAdmin) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isAdmin) 12.dp else 0.dp,
                                    bottomEnd = if (isAdmin) 0.dp else 12.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isAdmin) MainSaffron.copy(alpha = 0.12f) else Color(0xFFF1F5F9)
                                ),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(text = msg.content, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                                    val timeStr = sdf.format(java.util.Date(msg.timestamp))
                                    Text(
                                        text = timeStr,
                                        fontSize = 9.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
                
                // Dynamic Input elements
                var inputMessage by remember { mutableStateOf("") }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputMessage,
                        onValueChange = { inputMessage = it },
                        placeholder = { Text("उत्तर टाइप करें...") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    IconButton(
                        onClick = {
                            if (inputMessage.isNotBlank()) {
                                viewModel.sendChatMessage("dilip", cust.username, inputMessage)
                                inputMessage = ""
                            }
                        },
                        modifier = Modifier
                            .background(DarkSaffron, CircleShape)
                            .size(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send Message", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

