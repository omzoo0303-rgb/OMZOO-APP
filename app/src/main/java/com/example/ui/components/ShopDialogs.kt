package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BakiEntryType
import com.example.data.model.DutyShift
import com.example.data.model.GroceryBakiCustomer
import com.example.data.model.ShopBranch
import com.example.data.model.ShopBrand
import com.example.data.model.ShopPaymentMode
import com.example.data.model.ShopProduct
import com.example.data.model.ShopSalaryStatus
import com.example.data.model.ShopStaff
import com.example.data.repository.ShopCartSelection
import com.example.data.util.SecurityDateUtils
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooEmerald
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey

@Composable
private fun shopChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = OmzooChampagneSoft,
    selectedLabelColor = OmzooTextBlack,
    containerColor = OmzooPureWhite,
    labelColor = OmzooTextDarkGrey
)

@Composable
fun AddEditShopBranchDialog(
    brand: ShopBrand,
    initialBranch: ShopBranch? = null,
    onDismiss: () -> Unit,
    onConfirm: (id: String?, name: String, location: String, managerName: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf(initialBranch?.name ?: "") }
    var location by remember { mutableStateOf(initialBranch?.location ?: "") }
    var managerName by remember { mutableStateOf(initialBranch?.managerName ?: "") }
    var phone by remember { mutableStateOf(initialBranch?.phone ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text(
                if (initialBranch == null) "Add ${brand.label} Branch" else "Edit Branch",
                color = OmzooTextBlack,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Branch Name *") },
                    placeholder = { Text("e.g. City Center Branch") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("shop_branch_name_input")
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Area / Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = managerName,
                    onValueChange = { managerName = it },
                    label = { Text("Branch Manager Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' } },
                    label = { Text("Contact Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Branch",
                modifier = Modifier.testTag("save_shop_branch_btn"),
                onClick = {
                    if (name.isBlank()) {
                        error = "Branch name is required."
                    } else {
                        onConfirm(initialBranch?.id, name.trim(), location.trim(), managerName.trim(), phone.trim())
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
fun AddEditShopProductDialog(
    brand: ShopBrand,
    branches: List<ShopBranch>,
    defaultBranch: ShopBranch?,
    initialProduct: ShopProduct? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        existingId: String?,
        branchId: String,
        branchName: String,
        name: String,
        barcode: String,
        unitLabel: String,
        price: Double,
        costPrice: Double,
        stockQty: Long,
        lowStockThreshold: Long,
        bottlesPerCrate: Long,
        cratesCount: Long,
        looseBottlesCount: Long,
        expiryDateKey: String,
        discountPercent: Double,
        offerTitle: String
    ) -> Unit
) {
    var selectedBranchId by remember {
        mutableStateOf(initialProduct?.branchId?.ifBlank { defaultBranch?.id ?: "" } ?: (defaultBranch?.id ?: ""))
    }
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var barcode by remember { mutableStateOf(initialProduct?.barcode ?: "") }
    var unitLabel by remember {
        mutableStateOf(
            initialProduct?.unitLabel ?: when (brand) {
                ShopBrand.COLDDRINK -> "Bottle"
                ShopBrand.ICECREAM -> "Tub / Pack"
                ShopBrand.GROCERY -> "Pack / Kg"
            }
        )
    }
    var priceText by remember { mutableStateOf(initialProduct?.price?.takeIf { it > 0 }?.toInt()?.toString() ?: "") }
    var costText by remember { mutableStateOf(initialProduct?.costPrice?.takeIf { it > 0 }?.toInt()?.toString() ?: "") }
    var stockText by remember { mutableStateOf(initialProduct?.stockQty?.toString() ?: "40") }
    var lowThresholdText by remember { mutableStateOf(initialProduct?.lowStockThreshold?.toString() ?: "10") }
    var perCrateText by remember { mutableStateOf(initialProduct?.bottlesPerCrate?.toString() ?: "24") }
    var cratesText by remember { mutableStateOf(initialProduct?.cratesCount?.toString() ?: "2") }
    var looseText by remember { mutableStateOf(initialProduct?.looseBottlesCount?.toString() ?: "0") }
    var expiryDate by remember {
        mutableStateOf(initialProduct?.expiryDateKey ?: SecurityDateUtils.dateKeyOffset(30))
    }
    var discountText by remember { mutableStateOf(initialProduct?.discountPercent?.toInt()?.toString() ?: "0") }
    var offerTitle by remember { mutableStateOf(initialProduct?.offerTitle ?: "") }
    var showScanner by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    if (showScanner) {
        BarcodeScannerDialog(
            title = "Scan Product Barcode",
            onDismiss = { showScanner = false },
            onBarcodeDetected = { code ->
                barcode = code
                showScanner = false
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text(
                if (initialProduct == null) "Add ${brand.label} Item" else "Edit ${initialProduct.name}",
                color = OmzooTextBlack,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (brand != ShopBrand.GROCERY && branches.isNotEmpty()) {
                    Text("Branch", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        branches.forEach { br ->
                            FilterChip(
                                selected = selectedBranchId == br.id,
                                onClick = { selectedBranchId = br.id },
                                label = { Text(br.name) },
                                colors = shopChipColors()
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Item Name *") },
                    placeholder = {
                        Text(
                            when (brand) {
                                ShopBrand.ICECREAM -> "e.g. Belgian Choco Tub 700ml"
                                ShopBrand.COLDDRINK -> "e.g. Cola 750ml"
                                ShopBrand.GROCERY -> "e.g. Basmati Rice 5Kg"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("shop_product_name_input")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Barcode (Optional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("shop_product_barcode_input")
                    )
                    OutlinedButton(
                        onClick = { showScanner = true },
                        border = BorderStroke(1.dp, OmzooGoldBorder),
                        modifier = Modifier.testTag("scan_product_barcode_btn")
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan Barcode", tint = OmzooGoldDeep)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null },
                        label = { Text("Selling ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("shop_product_price_input")
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Cost ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (brand == ShopBrand.COLDDRINK) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cratesText,
                            onValueChange = { cratesText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Crates") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = looseText,
                            onValueChange = { looseText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Loose Bottles") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = perCrateText,
                            onValueChange = { perCrateText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Btl/Crate") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stockText,
                            onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Stock Qty") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lowThresholdText,
                            onValueChange = { lowThresholdText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Low Alert At") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unitLabel,
                        onValueChange = { unitLabel = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("Expiry (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Offer %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = offerTitle,
                        onValueChange = { offerTitle = it },
                        label = { Text("Offer Label") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                if (error != null) {
                    Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Item",
                modifier = Modifier.testTag("save_shop_product_btn"),
                onClick = {
                    val selling = priceText.toDoubleOrNull()
                    if (name.isBlank() || selling == null) {
                        error = "Item name and valid selling price are required."
                    } else {
                        val branchObj = branches.firstOrNull { it.id == selectedBranchId } ?: defaultBranch
                        onConfirm(
                            initialProduct?.id,
                            branchObj?.id ?: "",
                            branchObj?.name ?: "Main Store",
                            name.trim(),
                            barcode.trim(),
                            unitLabel.trim().ifBlank { "Unit" },
                            selling,
                            costText.toDoubleOrNull() ?: (selling * 0.72),
                            stockText.toLongOrNull() ?: 0L,
                            lowThresholdText.toLongOrNull() ?: 10L,
                            (perCrateText.toLongOrNull() ?: 24L).coerceAtLeast(1L),
                            cratesText.toLongOrNull() ?: 0L,
                            looseText.toLongOrNull() ?: 0L,
                            expiryDate.trim(),
                            discountText.toDoubleOrNull() ?: 0.0,
                            offerTitle.trim()
                        )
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
fun BranchTransferDialog(
    branches: List<ShopBranch>,
    fromBranch: ShopBranch?,
    products: List<ShopProduct>,
    onDismiss: () -> Unit,
    onConfirm: (from: ShopBranch, to: ShopBranch, product: ShopProduct, qty: Long, notes: String) -> Unit
) {
    val activeBranches = branches.filter { !it.blocked }
    var selectedFrom by remember { mutableStateOf(fromBranch?.takeIf { !it.blocked } ?: activeBranches.firstOrNull()) }
    var selectedTo by remember {
        mutableStateOf(activeBranches.firstOrNull { it.id != selectedFrom?.id })
    }
    val eligibleProducts = remember(selectedFrom, products) {
        products.filter { (it.branchId.isBlank() || it.branchId == selectedFrom?.id) && it.stockQty > 0 }
    }
    var selectedProduct by remember(eligibleProducts) { mutableStateOf(eligibleProducts.firstOrNull()) }
    var qtyText by remember { mutableStateOf("10") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Branch to Branch Transfer", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeBranches.size < 2 || eligibleProducts.isEmpty()) {
                    Text(
                        "You need at least 2 active (unblocked) branches and 1 stocked item to transfer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                } else {
                    Text("From Branch", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeBranches.forEach { br ->
                            FilterChip(
                                selected = selectedFrom?.id == br.id,
                                onClick = {
                                    selectedFrom = br
                                    if (selectedTo?.id == br.id) {
                                        selectedTo = activeBranches.firstOrNull { it.id != br.id }
                                    }
                                },
                                label = { Text(br.name) },
                                colors = shopChipColors()
                            )
                        }
                    }

                    Text("To Destination Branch", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeBranches.filter { it.id != selectedFrom?.id }.forEach { br ->
                            FilterChip(
                                selected = selectedTo?.id == br.id,
                                onClick = { selectedTo = br },
                                label = { Text(br.name) },
                                colors = shopChipColors()
                            )
                        }
                    }

                    Text("Select Item", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        eligibleProducts.forEach { prod ->
                            FilterChip(
                                selected = selectedProduct?.id == prod.id,
                                onClick = { selectedProduct = prod },
                                label = { Text("${prod.name} (${prod.stockQty})") },
                                colors = shopChipColors()
                            )
                        }
                    }

                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }; error = null },
                        label = { Text("Transfer Qty (Max ${selectedProduct?.stockQty ?: 0}) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (error != null) {
                    Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Transfer Stock",
                enabled = activeBranches.size >= 2 && eligibleProducts.isNotEmpty(),
                onClick = {
                    val f = selectedFrom
                    val t = selectedTo
                    val p = selectedProduct
                    val qty = qtyText.toLongOrNull() ?: 0L
                    if (f == null || t == null || p == null || qty < 1L || qty > p.stockQty) {
                        error = "Enter a valid quantity (1..${p?.stockQty ?: 0})."
                    } else {
                        onConfirm(f, t, p, qty, notes.trim())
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
fun DistributionOrderDialog(
    branches: List<ShopBranch>,
    defaultBranch: ShopBranch?,
    products: List<ShopProduct>,
    onDismiss: () -> Unit,
    onConfirm: (toBranch: ShopBranch, product: ShopProduct?, customName: String, qty: Long, unitCost: Double, notes: String) -> Unit
) {
    var selectedBranch by remember { mutableStateOf(defaultBranch ?: branches.firstOrNull()) }
    var selectedProduct by remember { mutableStateOf(products.firstOrNull()) }
    var customName by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("24") }
    var unitCostText by remember { mutableStateOf("40") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Order from Super Owner", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (branches.isEmpty()) {
                    Text("Create a branch first before sending a Distribution Order.", color = OmzooRose)
                } else {
                    Text("Receiving Branch", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        branches.forEach { br ->
                            FilterChip(
                                selected = selectedBranch?.id == br.id,
                                onClick = { selectedBranch = br },
                                label = { Text(br.name) },
                                colors = shopChipColors()
                            )
                        }
                    }

                    if (products.isNotEmpty()) {
                        Text("Pick Product (or type new below)", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedProduct == null,
                                onClick = { selectedProduct = null },
                                label = { Text("New Item") },
                                colors = shopChipColors()
                            )
                            products.forEach { prod ->
                                FilterChip(
                                    selected = selectedProduct?.id == prod.id,
                                    onClick = { selectedProduct = prod },
                                    label = { Text(prod.name) },
                                    colors = shopChipColors()
                                )
                            }
                        }
                    }

                    if (selectedProduct == null) {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it; error = null },
                            label = { Text("Product Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = unitCostText,
                            onValueChange = { unitCostText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Unit Wholesale Cost ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }; error = null },
                        label = { Text("Order Quantity (Units/Bottles) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Urgency / Dispatch Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (error != null) {
                    Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Send Order",
                enabled = selectedBranch != null,
                onClick = {
                    val br = selectedBranch
                    val qty = qtyText.toLongOrNull() ?: 0L
                    val itemName = selectedProduct?.name ?: customName.trim()
                    if (br == null || qty < 1L || itemName.isBlank()) {
                        error = "Select branch, product, and valid quantity."
                    } else if (br.blocked) {
                        error = "${br.name} is blocked by Super Owner."
                    } else {
                        onConfirm(
                            br,
                            selectedProduct,
                            customName.trim(),
                            qty,
                            unitCostText.toDoubleOrNull() ?: 40.0,
                            notes.trim()
                        )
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
fun ShopOfferDialog(
    products: List<ShopProduct>,
    initialProduct: ShopProduct?,
    onDismiss: () -> Unit,
    onConfirm: (productId: String, discountPercent: Double, offerTitle: String) -> Unit
) {
    var selected by remember { mutableStateOf(initialProduct ?: products.firstOrNull()) }
    var discountText by remember {
        mutableStateOf(selected?.discountPercent?.takeIf { it > 0 }?.toInt()?.toString() ?: "15")
    }
    var offerTitle by remember { mutableStateOf(selected?.offerTitle ?: "Festive Combo Offer") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Create Brand Offer", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (products.isEmpty()) {
                    Text("Add stock items first to create an offer.", color = OmzooRose)
                } else {
                    Text("Select Item", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        products.forEach { prod ->
                            FilterChip(
                                selected = selected?.id == prod.id,
                                onClick = { selected = prod },
                                label = { Text(prod.name) },
                                colors = shopChipColors()
                            )
                        }
                    }
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null },
                        label = { Text("Discount % (0-95)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = offerTitle,
                        onValueChange = { offerTitle = it },
                        label = { Text("Offer Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Apply Offer",
                enabled = selected != null,
                onClick = {
                    val target = selected
                    val pct = discountText.toDoubleOrNull()
                    if (target == null || pct == null || pct !in 0.0..95.0) {
                        error = "Enter a valid discount (0-95%)."
                    } else {
                        onConfirm(target.id, pct, offerTitle.trim())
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
fun QuantityEntryDialog(
    title: String,
    subtitle: String,
    label: String,
    confirmText: String,
    initialQty: String = "1",
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var qtyText by remember { mutableStateOf(initialQty) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text(title, color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }; error = null },
                    label = { Text(label) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = confirmText,
                onClick = {
                    val qty = qtyText.toLongOrNull() ?: 0L
                    if (qty < 1L) error = "Enter at least 1." else onConfirm(qty)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun AddDistributorDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, company: String, phone: String, items: String, crates: Long, balanceDue: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var items by remember { mutableStateOf("Cola / Soda / Juice Crates") }
    var pendingCratesText by remember { mutableStateOf("0") }
    var balanceDueText by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Add Colddrink Distributor", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Distributor Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it; error = null },
                    label = { Text("Agency / Company *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' }; error = null },
                    label = { Text("Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = items,
                    onValueChange = { items = it },
                    label = { Text("Supplied Items") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pendingCratesText,
                        onValueChange = { pendingCratesText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Pending Crates") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = balanceDueText,
                        onValueChange = { balanceDueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Balance Due ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Distributor",
                onClick = {
                    if (name.isBlank() || company.isBlank() || phone.length < 6) {
                        error = "Enter distributor name, agency, and valid phone."
                    } else {
                        onConfirm(
                            name.trim(),
                            company.trim(),
                            phone.trim(),
                            items.trim(),
                            pendingCratesText.toLongOrNull() ?: 0L,
                            balanceDueText.toDoubleOrNull() ?: 0.0
                        )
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
fun AddShopStaffDialog(
    brand: ShopBrand,
    branches: List<ShopBranch>,
    defaultBranch: ShopBranch?,
    onDismiss: () -> Unit,
    onConfirm: (branchId: String, branchName: String, name: String, phone: String, shift: DutyShift, salary: Double) -> Unit
) {
    var selectedBranchId by remember { mutableStateOf(defaultBranch?.id ?: branches.firstOrNull()?.id ?: "") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var shift by remember { mutableStateOf(DutyShift.MORNING) }
    var salaryText by remember { mutableStateOf("14000") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Add ${brand.label} Staff", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (branches.isNotEmpty() && brand != ShopBrand.GROCERY) {
                    Text("Assign Branch", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        branches.forEach { br ->
                            FilterChip(
                                selected = selectedBranchId == br.id,
                                onClick = { selectedBranchId = br.id },
                                label = { Text(br.name) },
                                colors = shopChipColors()
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Staff Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' }; error = null },
                    label = { Text("Mobile Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Shift System", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(DutyShift.MORNING, DutyShift.EVENING).forEach { item ->
                        FilterChip(
                            selected = shift == item,
                            onClick = { shift = item },
                            label = { Text(item.label) },
                            colors = shopChipColors()
                        )
                    }
                }
                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { salaryText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Monthly Salary ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Staff",
                onClick = {
                    if (name.isBlank() || phone.length < 6) {
                        error = "Enter staff name and valid phone."
                    } else {
                        val br = branches.firstOrNull { it.id == selectedBranchId }
                        onConfirm(
                            br?.id ?: "",
                            br?.name ?: "Main Store",
                            name.trim(),
                            phone.trim(),
                            shift,
                            salaryText.toDoubleOrNull() ?: 14000.0
                        )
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
fun SalaryNotificationDialog(
    staff: ShopStaff,
    onDismiss: () -> Unit,
    onConfirm: (status: ShopSalaryStatus, notice: String) -> Unit
) {
    var status by remember { mutableStateOf(staff.resolvedSalaryStatus()) }
    var notice by remember {
        mutableStateOf(
            staff.salaryNotice.ifBlank {
                "Salary ${SecurityDateUtils.formatInr(staff.salaryMonthly)} processed for ${staff.name}"
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Salary Notification: ${staff.name}", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Monthly Pay: ${SecurityDateUtils.formatInr(staff.salaryMonthly)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = OmzooGoldDeep,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopSalaryStatus.entries.forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s.label) },
                            colors = shopChipColors()
                        )
                    }
                }
                OutlinedTextField(
                    value = notice,
                    onValueChange = { notice = it },
                    label = { Text("Notification Message to Staff") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Send Notification",
                onClick = { onConfirm(status, notice.trim()) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun ApplyShopLeaveDialog(
    staff: ShopStaff,
    onDismiss: () -> Unit,
    onConfirm: (fromDate: String, toDate: String, reason: String) -> Unit
) {
    var fromDate by remember { mutableStateOf(SecurityDateUtils.todayKey()) }
    var toDate by remember { mutableStateOf(SecurityDateUtils.dateKeyOffset(1)) }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Apply Leave / Chuti (${staff.name})", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fromDate,
                        onValueChange = { fromDate = it; error = null },
                        label = { Text("From Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = toDate,
                        onValueChange = { toDate = it; error = null },
                        label = { Text("To Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it; error = null },
                    label = { Text("Chuti Reason *") },
                    placeholder = { Text("e.g. Family function / Urgent work") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Submit Chuti",
                onClick = {
                    if (fromDate.isBlank() || toDate.isBlank() || reason.isBlank()) {
                        error = "Dates and reason are required."
                    } else {
                        onConfirm(fromDate.trim(), toDate.trim(), reason.trim())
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
fun ShopBillingDialog(
    brand: ShopBrand,
    products: List<ShopProduct>,
    bakiCustomers: List<GroceryBakiCustomer>,
    initialProductId: String? = null,
    initialPaymentMode: ShopPaymentMode = ShopPaymentMode.CASH_PAID,
    onDismiss: () -> Unit,
    onConfirmSale: (
        selections: List<ShopCartSelection>,
        extraDiscount: Double,
        paymentMode: ShopPaymentMode,
        customerName: String,
        customerPhone: String,
        existingCustomer: GroceryBakiCustomer?,
        bottlesReturned: Long
    ) -> Unit
) {
    val quantities = remember {
        mutableStateMapOf<String, Long>().apply {
            if (!initialProductId.isNullOrBlank()) {
                put(initialProductId, 1L)
            }
        }
    }
    var paymentMode by remember { mutableStateOf(initialPaymentMode) }
    var selectedBakiCustomer by remember { mutableStateOf(bakiCustomers.firstOrNull()) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var extraDiscountText by remember { mutableStateOf("0") }
    var bottlesReturnedText by remember { mutableStateOf("0") }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var scanNotice by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            title = "Barcode Scan Bikri",
            onDismiss = { showBarcodeScanner = false },
            onBarcodeDetected = { code ->
                showBarcodeScanner = false
                val matched = products.firstOrNull {
                    it.barcode.equals(code, ignoreCase = true) ||
                        it.name.contains(code, ignoreCase = true)
                }
                if (matched != null) {
                    val cur = quantities[matched.id] ?: 0L
                    quantities[matched.id] = cur + 1L
                    scanNotice = "Added ${matched.name} (+1) from barcode $code"
                } else {
                    scanNotice = "No product with barcode '$code' found. Add it in Stock first or tap item below."
                }
            }
        )
    }

    val totalSelectedAmount = products.sumOf { p ->
        val qty = quantities[p.id] ?: 0L
        p.effectivePrice() * qty
    }
    val extraDiscount = extraDiscountText.toDoubleOrNull() ?: 0.0
    val netTotal = (totalSelectedAmount - extraDiscount).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (brand == ShopBrand.GROCERY) "Make Bill / Scan Bikri" else "${brand.label} Sale Billing",
                    color = OmzooTextBlack,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { showBarcodeScanner = true },
                    border = BorderStroke(1.dp, OmzooGoldBorder),
                    modifier = Modifier.testTag("billing_scan_barcode_btn")
                ) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan Barcode", tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Scan", color = OmzooGoldDeep)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (scanNotice != null) {
                    Surface(
                        color = OmzooChampagneSoft,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OmzooGoldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            scanNotice!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = OmzooGoldDeep,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                if (products.isEmpty()) {
                    Text("No products available in stock. Add items first.", color = OmzooRose)
                } else {
                    products.forEach { prod ->
                        val qty = quantities[prod.id] ?: 0L
                        Surface(
                            color = if (qty > 0) OmzooChampagneSoft else OmzooPureWhite,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (qty > 0) OmzooGoldBorder else OmzooGoldBorderSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        prod.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OmzooTextBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${SecurityDateUtils.formatInr(prod.effectivePrice())} / ${prod.unitLabel} • Stock ${prod.stockQty}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OmzooTextDarkGrey
                                    )
                                }
                                IconButton(
                                    onClick = { if (qty > 0) quantities[prod.id] = qty - 1L },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = OmzooTextDarkGrey)
                                }
                                Text(
                                    "$qty",
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(
                                    onClick = { quantities[prod.id] = qty + 1L },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = OmzooGoldDeep)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = OmzooGoldBorderSubtle)

                Text("Payment Mode", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val modes = if (brand == ShopBrand.GROCERY) {
                        ShopPaymentMode.entries
                    } else {
                        listOf(ShopPaymentMode.CASH_PAID, ShopPaymentMode.UPI_PAID)
                    }
                    modes.forEach { pm ->
                        FilterChip(
                            selected = paymentMode == pm,
                            onClick = { paymentMode = pm },
                            label = { Text(pm.label) },
                            colors = shopChipColors()
                        )
                    }
                }

                if (paymentMode == ShopPaymentMode.BAKI_CREDIT && brand == ShopBrand.GROCERY) {
                    if (bakiCustomers.isNotEmpty()) {
                        Text("Select Khata Customer (or add new below)", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedBakiCustomer == null,
                                onClick = { selectedBakiCustomer = null },
                                label = { Text("+ New Customer") },
                                colors = shopChipColors()
                            )
                            bakiCustomers.forEach { c ->
                                FilterChip(
                                    selected = selectedBakiCustomer?.id == c.id,
                                    onClick = { selectedBakiCustomer = c },
                                    label = { Text("${c.name} (${SecurityDateUtils.formatInr(c.totalBakiDue)})") },
                                    colors = shopChipColors()
                                )
                            }
                        }
                    }
                }

                if (selectedBakiCustomer == null || paymentMode != ShopPaymentMode.BAKI_CREDIT) {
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
                            onValueChange = { customerPhone = it.filter { ch -> ch.isDigit() || ch == '+' } },
                            label = { Text("Phone") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = extraDiscountText,
                        onValueChange = { extraDiscountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Extra Discount ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (brand == ShopBrand.COLDDRINK) {
                        OutlinedTextField(
                            value = bottlesReturnedText,
                            onValueChange = { bottlesReturnedText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Empty Btl Return") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Surface(
                    color = OmzooChampagneSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OmzooGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Net Bill Total", fontWeight = FontWeight.SemiBold, color = OmzooTextDarkGrey)
                        Text(
                            SecurityDateUtils.formatInr(netTotal),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooEmerald
                        )
                    }
                }

                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = if (paymentMode == ShopPaymentMode.BAKI_CREDIT) "Save to Baki" else "Save Bill",
                modifier = Modifier.testTag("confirm_shop_bill_btn"),
                onClick = {
                    val selections = products.mapNotNull { prod ->
                        val qty = quantities[prod.id] ?: 0L
                        if (qty > 0L) ShopCartSelection(prod, qty) else null
                    }
                    if (selections.isEmpty()) {
                        error = "Select at least 1 item quantity."
                    } else if (
                        brand == ShopBrand.GROCERY &&
                        paymentMode == ShopPaymentMode.BAKI_CREDIT &&
                        selectedBakiCustomer == null &&
                        customerName.isBlank()
                    ) {
                        error = "Select or enter Customer Name for Baki Khata."
                    } else {
                        onConfirmSale(
                            selections,
                            extraDiscount,
                            paymentMode,
                            customerName.trim(),
                            customerPhone.trim(),
                            if (paymentMode == ShopPaymentMode.BAKI_CREDIT) selectedBakiCustomer else null,
                            bottlesReturnedText.toLongOrNull() ?: 0L
                        )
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
fun AddBakiCustomerDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, address: String, openingBaki: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var openingBakiText by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Add Baki Khata Customer", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Customer Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("baki_customer_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' }; error = null },
                    label = { Text("Mobile Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("baki_customer_phone_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address / Mohalla") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = openingBakiText,
                    onValueChange = { openingBakiText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Opening Baki / Udhaar ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Customer",
                modifier = Modifier.testTag("save_baki_customer_btn"),
                onClick = {
                    if (name.isBlank() || phone.length < 6) {
                        error = "Customer name and valid phone are required."
                    } else {
                        onConfirm(
                            name.trim(),
                            phone.trim(),
                            address.trim(),
                            openingBakiText.toDoubleOrNull() ?: 0.0
                        )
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
fun BakiLedgerEntryDialog(
    customers: List<GroceryBakiCustomer>,
    initialCustomer: GroceryBakiCustomer?,
    entryType: BakiEntryType,
    onDismiss: () -> Unit,
    onConfirm: (customer: GroceryBakiCustomer, type: BakiEntryType, amount: Double, note: String) -> Unit
) {
    var selectedCustomer by remember { mutableStateOf(initialCustomer ?: customers.firstOrNull()) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val title = if (entryType == BakiEntryType.BAKI_ADDED) {
        "Baki Likha / Add Udhaar (+)"
    } else {
        "Record Payment / Jama (-)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text(title, color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (customers.isEmpty()) {
                    Text("Add a Baki Khata customer first.", color = OmzooRose)
                } else {
                    Text("Select Customer", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        customers.forEach { c ->
                            FilterChip(
                                selected = selectedCustomer?.id == c.id,
                                onClick = { selectedCustomer = c },
                                label = { Text("${c.name} (${SecurityDateUtils.formatInr(c.totalBakiDue)})") },
                                colors = shopChipColors()
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null },
                        label = { Text("Amount ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("baki_entry_amount_input")
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Items / Payment Note") },
                        placeholder = {
                            Text(
                                if (entryType == BakiEntryType.BAKI_ADDED) "e.g. Atta, Oil, Sugar"
                                else "e.g. Cash / PhonePe received"
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (error != null) Text(error!!, color = OmzooRose, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = if (entryType == BakiEntryType.BAKI_ADDED) "Add Baki" else "Save Payment",
                enabled = selectedCustomer != null,
                modifier = Modifier.testTag("confirm_baki_entry_btn"),
                onClick = {
                    val cust = selectedCustomer
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (cust == null || amt <= 0.0) {
                        error = "Select customer and enter valid amount (> 0)."
                    } else {
                        onConfirm(cust, entryType, amt, note.trim())
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}
