package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserWorkspaceProfile
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooEmerald
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRoyalGoldButtonGradient
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey

@Composable
fun InviteStaffDialog(
    profile: UserWorkspaceProfile,
    isBusy: Boolean = false,
    onRegenerateLink: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val inviteToken = profile.inviteLinkToken.ifBlank { "GENERATING" }
    val ownerCode = profile.ownerCode.ifBlank { "------" }
    val joinLink = "https://omzoo.app/join/$inviteToken"
    var copiedNotice by remember(inviteToken, ownerCode) { mutableStateOf<String?>(null) }

    fun copyToClipboard(label: String, value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
        copiedNotice = "$label copied!"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = OmzooChampagneSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, OmzooGoldBorder)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = OmzooTextBlack,
                        modifier = Modifier.padding(8.dp).size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "INVITE STAFF",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    Text(
                        text = profile.businessName.ifBlank { "OMZOO Team" },
                        style = MaterialTheme.typography.labelSmall,
                        color = OmzooTextDarkGrey
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Staff can open the OMZOO app, tap JOIN WITH LINK, and paste this Link or enter the 6-Digit Owner Code. No Owner Login required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OmzooTextDarkGrey
                )

                // Invite Link Box
                Surface(
                    color = OmzooChampagneSoft.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Text(
                                text = "STAFF JOIN LINK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooGoldDeep
                            )
                        }
                        Text(
                            text = joinLink,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack,
                            modifier = Modifier.testTag("invite_link_text")
                        )
                        OutlinedButton(
                            onClick = { copyToClipboard("Invite Link", joinLink) },
                            border = BorderStroke(1.1.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("copy_invite_link_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Invite Link", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // 6-Digit Owner Code Box
                Surface(
                    color = OmzooChampagneSoft.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Text(
                                text = "6-DIGIT OWNER CODE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooGoldDeep
                            )
                        }
                        Text(
                            text = ownerCode,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 3.sp,
                            color = OmzooTextBlack,
                            modifier = Modifier.testTag("invite_code_text")
                        )
                        OutlinedButton(
                            onClick = { copyToClipboard("Invite Code", ownerCode) },
                            border = BorderStroke(1.1.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("copy_invite_code_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Invite Code", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (copiedNotice != null) {
                    Text(
                        text = copiedNotice!!,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooEmerald
                    )
                }

                // Share on WhatsApp
                Button(
                    onClick = {
                        val message = "Join *${profile.businessName}* on OMZOO CRM!\n\nTap 'JOIN WITH LINK' in app and enter:\nLink: $joinLink\nOR 6-Digit Owner Code: *$ownerCode*"
                        val waIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/?text=${Uri.encode(message)}")
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(waIntent) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("whatsapp_share_invite_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OmzooRoyalGoldButtonGradient, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(18.dp))
                            Text("Share on WhatsApp", color = OmzooTextBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Regenerate Link button
                OutlinedButton(
                    onClick = onRegenerateLink,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("regenerate_invite_link_btn")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = OmzooGoldDeep, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Regenerate Link (Revokes Old)", color = OmzooGoldDeep, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("close_invite_dialog_btn")) {
                Text("Close", color = OmzooTextDarkGrey, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
