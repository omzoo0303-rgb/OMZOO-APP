package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingStatus
import com.example.data.model.BookingType
import com.example.data.model.DutyShift
import com.example.data.model.HospitalityCustomer
import com.example.data.model.HospitalityOrderType
import com.example.data.model.HospitalityStaffRole
import com.example.data.model.MenuItem
import com.example.data.repository.CartMenuSelection
import com.example.data.util.PhotoEncodingUtils
import com.example.data.util.SecurityDateUtils
import com.example.ui.theme.OmzooAmber
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooEmerald
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooGoldGradient
import com.example.ui.theme.OmzooGoldPrimary
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooSoftIvory
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import kotlinx.coroutines.launch

@Composable
private fun hospitalityChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = OmzooChampagneSoft,
    selectedLabelColor = OmzooTextBlack,
    containerColor = OmzooPureWhite,
    labelColor = OmzooTextDarkGrey
)

@Composable
fun FoodThumbImage(
    photoBase64: String,
    name: String,
    size: Dp = 56.dp,
    borderColor: Color = OmzooGoldBorder
) {
    val bitmap = remember(photoBase64) { PhotoEncodingUtils.decodeBase64ToImageBitmap(photoBase64) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(OmzooGoldGradient)
            .border(1.3.dp, borderColor, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Photo of $name",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Fastfood,
                contentDescription = name,
                tint = OmzooTextBlack,
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@Composable
fun AddEditMenuItemDialog(
    initialItem: MenuItem?,
    onDismiss: () -> Unit,
    onConfirm: (
        existingId: String?,
        name: String,
        category: String,
        price: Double,
        costPrice: Double,
        photoBase64: String,
        discountPercent: Double,
        offerTitle: String,
        stockQty: Long,
        lowStockThreshold: Long,
        available: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: "Main Course") }
    var priceText by remember { mutableStateOf(initialItem?.price?.takeIf { it > 0 }?.toString() ?: "") }
    var costText by remember { mutableStateOf(initialItem?.costPrice?.takeIf { it > 0 }?.toString() ?: "") }
    var discountText by remember { mutableStateOf(initialItem?.discountPercent?.takeIf { it > 0 }?.toString() ?: "0") }
    var offerTitle by remember { mutableStateOf(initialItem?.offerTitle ?: "") }
    var stockText by remember { mutableStateOf((initialItem?.stockQty ?: 25L).toString()) }
    var thresholdText by remember { mutableStateOf((initialItem?.lowStockThreshold ?: 5L).toString()) }
    var available by remember { mutableStateOf(initialItem?.itemAvailable ?: true) }
    var photoBase64 by remember { mutableStateOf(initialItem?.photoBase64 ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Main Course", "Starters", "Beverages", "Cafe", "Desserts", "Room Service")

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = PhotoEncodingUtils.encodeUriToBase64Thumbnail(context, uri)
                if (encoded != null) photoBase64 = encoded
                else error = "Could not load selected food photo."
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text(
                if (initialItem == null) "Add Menu Item" else "Edit Menu Item",
                color = OmzooTextBlack,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FoodThumbImage(photoBase64 = photoBase64, name = name.ifBlank { "Dish" }, size = 58.dp)
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, OmzooGoldBorder),
                        modifier = Modifier.weight(1f).testTag("pick_menu_photo_btn")
                    ) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (photoBase64.isBlank()) "Select Food Photo" else "Change Photo", color = OmzooTextBlack)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Dish / Item Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("menu_name_input")
                )

                Text("Category", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category.equals(cat, ignoreCase = true),
                            onClick = { category = cat },
                            colors = hospitalityChipColors(),
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it; error = null },
                        label = { Text("Price ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("menu_price_input")
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it; error = null },
                        label = { Text("Cost ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it },
                        label = { Text("Offer %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                    OutlinedTextField(
                        value = offerTitle,
                        onValueChange = { offerTitle = it },
                        label = { Text("Offer Label") },
                        placeholder = { Text("e.g. Chef Special") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stock Qty *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thresholdText,
                        onValueChange = { thresholdText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Low Alert <= *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Available for Order", style = MaterialTheme.typography.bodyMedium, color = OmzooTextBlack)
                    Switch(checked = available, onCheckedChange = { available = it })
                }

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = if (initialItem == null) "Save Item" else "Update Item",
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    val cost = costText.toDoubleOrNull() ?: ((price ?: 0.0) * 0.5)
                    val disc = discountText.toDoubleOrNull() ?: 0.0
                    val stock = stockText.toLongOrNull() ?: 0L
                    val thresh = thresholdText.toLongOrNull() ?: 5L
                    when {
                        name.isBlank() -> error = "Item name is required"
                        price == null || price <= 0.0 -> error = "Enter a valid selling price"
                        cost < 0.0 -> error = "Cost price cannot be negative"
                        else -> onConfirm(
                            initialItem?.id,
                            name,
                            category,
                            price,
                            cost,
                            photoBase64,
                            disc,
                            offerTitle,
                            stock,
                            thresh,
                            available
                        )
                    }
                },
                modifier = Modifier.testTag("save_menu_item_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun CreateOfferDialog(
    menuItems: List<MenuItem>,
    initialItem: MenuItem?,
    onDismiss: () -> Unit,
    onConfirm: (itemId: String, discountPercent: Double, offerTitle: String) -> Unit
) {
    var selectedItem by remember { mutableStateOf(initialItem ?: menuItems.firstOrNull()) }
    var discountText by remember { mutableStateOf((selectedItem?.discountPercent?.takeIf { it > 0 } ?: 15.0).toString()) }
    var offerTitle by remember { mutableStateOf(selectedItem?.offerTitle?.ifBlank { "Special Offer" } ?: "Special Offer") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Create Menu Offer / Discount", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (menuItems.isEmpty()) {
                    Text("Add menu items first before creating an offer.", color = OmzooTextDarkGrey)
                } else {
                    Text("Select Menu Item", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        menuItems.forEach { item ->
                            FilterChip(
                                selected = selectedItem?.id == item.id,
                                onClick = {
                                    selectedItem = item
                                    if (item.offerTitle.isNotBlank()) offerTitle = item.offerTitle
                                },
                                colors = hospitalityChipColors(),
                                label = { Text(item.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it; error = null },
                        label = { Text("Discount Percent (0 - 95%) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("offer_discount_input")
                    )
                    OutlinedTextField(
                        value = offerTitle,
                        onValueChange = { offerTitle = it; error = null },
                        label = { Text("Offer Tag / Title *") },
                        placeholder = { Text("e.g. Weekend 20% Off") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("offer_title_input")
                    )
                }
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Apply Offer",
                enabled = selectedItem != null,
                onClick = {
                    val target = selectedItem
                    val pct = discountText.toDoubleOrNull()
                    when {
                        target == null -> error = "No menu item selected"
                        pct == null || pct !in 0.0..95.0 -> error = "Enter discount between 0 and 95%"
                        else -> onConfirm(target.id, pct, offerTitle)
                    }
                },
                modifier = Modifier.testTag("apply_offer_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun AddHospitalityStaffDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, role: HospitalityStaffRole, shift: DutyShift, salary: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var staffRole by remember { mutableStateOf(HospitalityStaffRole.WAITER) }
    var shift by remember { mutableStateOf(DutyShift.MORNING) }
    var salaryText by remember { mutableStateOf("15000") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Add Cafe / Hotel Staff", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Staff Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("staff_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = { Text("Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("staff_phone_input")
                )
                Text("Staff Role", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HospitalityStaffRole.entries.forEach { role ->
                        FilterChip(
                            selected = staffRole == role,
                            onClick = { staffRole = role },
                            colors = hospitalityChipColors(),
                            label = { Text(role.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Text("Duty Shift", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DutyShift.entries.forEach { s ->
                        FilterChip(
                            selected = shift == s,
                            onClick = { shift = s },
                            colors = hospitalityChipColors(),
                            label = { Text(s.label.removeSuffix(" Shift"), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { salaryText = it },
                    label = { Text("Monthly Salary ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Staff",
                onClick = {
                    val salary = salaryText.toDoubleOrNull() ?: 0.0
                    when {
                        name.isBlank() -> error = "Staff name is required"
                        phone.isBlank() -> error = "Phone number is required"
                        else -> onConfirm(name, phone, staffRole, shift, salary)
                    }
                },
                modifier = Modifier.testTag("save_staff_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun AddBookingDialog(
    initialType: BookingType = BookingType.TABLE,
    onDismiss: () -> Unit,
    onConfirm: (
        type: BookingType,
        customerName: String,
        customerPhone: String,
        unitLabel: String,
        guestCount: Long,
        bookingTime: String,
        roomTariff: Double,
        notes: String,
        initialStatus: BookingStatus
    ) -> Unit
) {
    var bookingType by remember { mutableStateOf(initialType) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var unitLabel by remember { mutableStateOf(if (initialType == BookingType.ROOM) "Room 101" else "Table 1") }
    var guestCountText by remember { mutableStateOf("2") }
    var bookingTime by remember { mutableStateOf(if (initialType == BookingType.ROOM) "Today Check-In" else "08:00 PM Today") }
    var roomTariffText by remember { mutableStateOf(if (initialType == BookingType.ROOM) "2500" else "0") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text(
                if (bookingType == BookingType.ROOM) "Book Hotel Room" else "New Table Booking",
                color = OmzooTextBlack,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BookingType.entries.forEach { t ->
                        FilterChip(
                            selected = bookingType == t,
                            onClick = {
                                bookingType = t
                                if (t == BookingType.ROOM && unitLabel.startsWith("Table")) unitLabel = "Room 101"
                                if (t == BookingType.TABLE && unitLabel.startsWith("Room")) unitLabel = "Table 1"
                                if (t == BookingType.ROOM && roomTariffText == "0") roomTariffText = "2500"
                                if (t == BookingType.TABLE) roomTariffText = "0"
                            },
                            colors = hospitalityChipColors(),
                            label = { Text(t.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it; error = null },
                    label = { Text("Guest / Customer Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("booking_name_input")
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it; error = null },
                    label = { Text("Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("booking_phone_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unitLabel,
                        onValueChange = { unitLabel = it; error = null },
                        label = { Text(if (bookingType == BookingType.ROOM) "Room No. *" else "Table No. *") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = guestCountText,
                        onValueChange = { guestCountText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Guests") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                OutlinedTextField(
                    value = bookingTime,
                    onValueChange = { bookingTime = it },
                    label = { Text(if (bookingType == BookingType.ROOM) "Stay Dates / Check-In Time" else "Booking Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (bookingType == BookingType.ROOM) {
                    OutlinedTextField(
                        value = roomTariffText,
                        onValueChange = { roomTariffText = it },
                        label = { Text("Room Tariff ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Special Notes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = if (bookingType == BookingType.ROOM) "Confirm Room" else "Save Booking",
                onClick = {
                    val guests = guestCountText.toLongOrNull() ?: 2L
                    val tariff = roomTariffText.toDoubleOrNull() ?: 0.0
                    when {
                        customerName.isBlank() -> error = "Guest name is required"
                        customerPhone.isBlank() -> error = "Phone number is required"
                        unitLabel.isBlank() -> error = "Table or Room number is required"
                        else -> onConfirm(
                            bookingType,
                            customerName,
                            customerPhone,
                            unitLabel,
                            guests,
                            bookingTime,
                            tariff,
                            notes,
                            if (bookingType == BookingType.ROOM) BookingStatus.ACCEPTED else BookingStatus.PENDING
                        )
                    }
                },
                modifier = Modifier.testTag("save_booking_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun TakeOrderDialog(
    menuItems: List<MenuItem>,
    initialOrderType: HospitalityOrderType = HospitalityOrderType.DINE_IN,
    initialTableOrRoom: String = "Table 1",
    onDismiss: () -> Unit,
    onConfirm: (
        selections: List<CartMenuSelection>,
        orderType: HospitalityOrderType,
        tableOrRoom: String,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        extraDiscount: Double,
        urgentOrder: Boolean,
        markPaidImmediately: Boolean
    ) -> Unit
) {
    var orderType by remember { mutableStateOf(initialOrderType) }
    var tableOrRoom by remember { mutableStateOf(initialTableOrRoom) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var extraDiscountText by remember { mutableStateOf("0") }
    var urgentOrder by remember { mutableStateOf(false) }
    var markPaidImmediately by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val qtyMap = remember { mutableStateMapOf<String, Int>() }
    val availableMenu = remember(menuItems) { menuItems.filter { it.itemAvailable } }
    val selections = availableMenu.mapNotNull { item ->
        val q = qtyMap[item.id] ?: 0
        if (q > 0) CartMenuSelection(item, q) else null
    }
    val subtotal = selections.sumOf { it.menuItem.price * it.quantity }
    val offerDisc = selections.sumOf { (it.menuItem.price - it.menuItem.effectivePrice()) * it.quantity }
    val extraDisc = extraDiscountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val netTotal = (subtotal - offerDisc - extraDisc).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Take Order / Make Bill (KOT)", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Order Type", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HospitalityOrderType.entries.forEach { t ->
                        FilterChip(
                            selected = orderType == t,
                            onClick = {
                                orderType = t
                                tableOrRoom = when (t) {
                                    HospitalityOrderType.DINE_IN -> "Table 1"
                                    HospitalityOrderType.ROOM_SERVICE -> "Room 101"
                                    HospitalityOrderType.DELIVERY -> "Home Delivery"
                                    HospitalityOrderType.TAKEAWAY -> "Counter"
                                }
                            },
                            colors = hospitalityChipColors(),
                            label = { Text(t.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = tableOrRoom,
                    onValueChange = { tableOrRoom = it; error = null },
                    label = {
                        Text(
                            when (orderType) {
                                HospitalityOrderType.DINE_IN -> "Table Number *"
                                HospitalityOrderType.ROOM_SERVICE -> "Room Number *"
                                HospitalityOrderType.DELIVERY -> "Area / Delivery Tag *"
                                HospitalityOrderType.TAKEAWAY -> "Counter / Token *"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("order_table_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Customer Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("Phone (Loyalty)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (orderType == HospitalityOrderType.DELIVERY) {
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it; error = null },
                        label = { Text("Customer Delivery Address *") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("order_address_input")
                    )
                }

                HorizontalDivider(color = OmzooGoldBorderSubtle)
                Text("Select Menu Items", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = OmzooTextBlack)

                if (availableMenu.isEmpty()) {
                    Text(
                        text = "No menu items available. Add dishes in Owner -> Digital Menu first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooRose
                    )
                } else {
                    availableMenu.forEach { item ->
                        val q = qtyMap[item.id] ?: 0
                        Surface(
                            color = if (q > 0) OmzooChampagneSoft else OmzooSoftIvory,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (q > 0) OmzooGoldBorder else OmzooGoldBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FoodThumbImage(photoBase64 = item.photoBase64, name = item.name, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OmzooTextBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${SecurityDateUtils.formatInr(item.effectivePrice())}${if (item.discountPercent > 0) " (${item.discountPercent.toInt()}% off)" else ""} • Stock ${item.stockQty}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OmzooTextDarkGrey
                                    )
                                }
                                IconButton(
                                    onClick = { if (q > 0) qtyMap[item.id] = q - 1 },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = OmzooTextBlack)
                                }
                                Text("$q", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                IconButton(
                                    onClick = { qtyMap[item.id] = q + 1 },
                                    modifier = Modifier.size(32.dp).testTag("add_qty_${item.id}")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = OmzooGoldDeep)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = extraDiscountText,
                    onValueChange = { extraDiscountText = it },
                    label = { Text("Extra Counter Discount ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = urgentOrder, onCheckedChange = { urgentOrder = it })
                    Text("Mark Urgent Rush Order", style = MaterialTheme.typography.bodySmall, color = OmzooRose, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = markPaidImmediately, onCheckedChange = { markPaidImmediately = it })
                    Text("Settle / Mark Paid Now (Instant Bill)", style = MaterialTheme.typography.bodySmall, color = OmzooTextBlack)
                }

                Surface(
                    color = OmzooChampagneSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OmzooGoldBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selections.sumOf { it.quantity }} item(s) • Offer -${SecurityDateUtils.formatInr(offerDisc)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = OmzooTextDarkGrey
                        )
                        Text(
                            text = "Bill: ${SecurityDateUtils.formatInr(netTotal)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                    }
                }

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Place Order",
                enabled = selections.isNotEmpty(),
                onClick = {
                    when {
                        selections.isEmpty() -> error = "Add at least one menu item"
                        tableOrRoom.isBlank() -> error = "Enter Table or Room number"
                        orderType == HospitalityOrderType.DELIVERY && deliveryAddress.isBlank() ->
                            error = "Delivery address is required for Home Delivery"
                        else -> onConfirm(
                            selections,
                            orderType,
                            tableOrRoom,
                            customerName,
                            customerPhone,
                            deliveryAddress,
                            extraDisc,
                            urgentOrder,
                            markPaidImmediately
                        )
                    }
                },
                modifier = Modifier.testTag("confirm_place_order_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun LoyaltyCustomerDialog(
    initialCustomer: HospitalityCustomer?,
    onDismiss: () -> Unit,
    onConfirm: (customerId: String?, name: String, phone: String, points: Long) -> Unit
) {
    var name by remember { mutableStateOf(initialCustomer?.name ?: "") }
    var phone by remember { mutableStateOf(initialCustomer?.phone ?: "") }
    var pointsText by remember { mutableStateOf((initialCustomer?.loyaltyPoints ?: 100L).toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Customer Loyalty Points", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Customer Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    enabled = initialCustomer == null,
                    label = { Text("Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Loyalty Points") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Points",
                onClick = {
                    val pts = pointsText.toLongOrNull() ?: 0L
                    when {
                        name.isBlank() -> error = "Customer name required"
                        phone.isBlank() -> error = "Phone required"
                        else -> onConfirm(initialCustomer?.id, name, phone, pts)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun AddFeedbackDialog(
    onDismiss: () -> Unit,
    onConfirm: (customerName: String, rating: Long, comment: String, orderOrUnit: String) -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var orderOrUnit by remember { mutableStateOf("") }
    var rating by remember { mutableLongStateOf(5L) }
    var comment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Customer Rating & Feedback", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it; error = null },
                    label = { Text("Customer Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = orderOrUnit,
                    onValueChange = { orderOrUnit = it },
                    label = { Text("Table / Room / Order No.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Select Rating", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1L..5L).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star stars",
                                tint = OmzooGoldPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it; error = null },
                    label = { Text("Feedback Comment *") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Submit Rating",
                onClick = {
                    when {
                        customerName.isBlank() -> error = "Customer name is required"
                        comment.isBlank() -> error = "Feedback comment is required"
                        else -> onConfirm(customerName, rating, comment, orderOrUnit)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}
