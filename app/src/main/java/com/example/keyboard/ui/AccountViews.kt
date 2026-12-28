package com.example.keyboard.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AccountState
import java.text.DateFormat
import java.util.Date

/** The profile picture, or the first letter of the name until there is one. */
@Composable
fun AccountPicture(account: AccountState, size: Dp, accent: Color) {
    val bytes = account.profile?.avatar
    val picture = remember(bytes) {
        bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(accent.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        if (picture != null) {
            Image(picture, null, contentScale = ContentScale.Crop, modifier = Modifier.size(size))
        } else {
            val letter = account.profile?.name?.ifBlank { null } ?: account.email
            Text(letter.take(1).uppercase(), color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

/** Picture, name and everything the account app shares. */
@Composable
fun AccountDetails(account: AccountState, accent: Color, ink: Color) {
    val person = account.profile
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccountPicture(account, 64.dp, accent)
            Column {
                Text(person?.name?.ifBlank { null } ?: "Goat Account", style = MaterialTheme.typography.titleLarge, color = ink)
                person?.handle?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = ink.copy(alpha = 0.7f))
                }
            }
        }
        listOf(
            "Goat ID" to person?.number?.takeIf { it > 0L }?.toString().orEmpty(),
            "Email" to account.email,
            "Phone" to person?.phone.orEmpty(),
            "Bio" to person?.bio.orEmpty(),
            "Member since" to person?.createdAt?.takeIf { it > 0L }
                ?.let { DateFormat.getDateInstance(DateFormat.LONG).format(Date(it)) }.orEmpty(),
        ).filter { it.second.isNotBlank() }.forEach { (label, value) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = accent)
                Text(value, style = MaterialTheme.typography.bodyMedium, color = ink, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
        }
    }
}

/** The account page inside the keyboard. */
@Composable
fun AccountPanel(
    account: AccountState,
    height: Dp,
    ink: Color,
    accent: Color,
    onManage: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().height(height).padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            AccountDetails(account, accent, ink)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PanelButton("Keyboard", ink.copy(alpha = 0.12f), ink, Modifier.weight(1f), onClose)
            PanelButton("Manage account", accent.copy(alpha = 0.22f), accent, Modifier.weight(1f), onManage)
        }
    }
}

@Composable
private fun PanelButton(label: String, fill: Color, ink: Color, modifier: Modifier, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = ink,
        textAlign = TextAlign.Center,
        modifier = modifier.clip(RoundedCornerShape(50)).background(fill).clickable(onClick = onClick).padding(vertical = 10.dp),
    )
}
