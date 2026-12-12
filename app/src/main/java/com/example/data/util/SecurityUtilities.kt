package com.example.data.util

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import com.example.data.model.AttendanceStatus
import com.example.data.model.BookingType
import com.example.data.model.DutyChartEntry
import com.example.data.model.GroceryBakiCustomer
import com.example.data.model.GuardAttendance
import com.example.data.model.HospitalityBooking
import com.example.data.model.HospitalityOrder
import com.example.data.model.LeaveRequest
import com.example.data.model.MenuItem
import com.example.data.model.SecurityGuard
import com.example.data.model.ShopBranch
import com.example.data.model.ShopBrand
import com.example.data.model.ShopProduct
import com.example.data.model.ShopSale
import com.example.data.model.SosAlert
import com.example.ui.viewmodel.GuardSalarySummary
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object SecurityDateUtils {
    private val keyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayLabelFormat get() = SimpleDateFormat("EEE, MMM dd", Locale.US)
    private val timeFormat get() = SimpleDateFormat("hh:mm a", Locale.US)
    private val fullDateFormat get() = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)

    fun todayKey(): String = keyFormat.format(Date())

    fun dateKeyOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return keyFormat.format(cal.time)
    }

    fun dayLabelOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return dayLabelFormat.format(cal.time)
    }

    fun currentTimeLabel(): String = timeFormat.format(Date())

    fun formatDateTime(epochMs: Long): String {
        if (epochMs <= 0L) return "Not shared yet"
        return fullDateFormat.format(Date(epochMs))
    }

    fun formatInr(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        }
        return "₹${nf.format(amount)}"
    }
}

object PhotoEncodingUtils {
    suspend fun encodeUriToBase64Thumbnail(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext null
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
                val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
                var sample = 1
                while (maxDim / sample > 440) sample *= 2

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                    ?: return@withContext null

                val scale = minOf(220f / decoded.width, 220f / decoded.height, 1f)
                val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                val scaled = if (targetW != decoded.width || targetH != decoded.height) {
                    Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                } else decoded

                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 72, baos)
                if (scaled !== decoded) scaled.recycle()
                decoded.recycle()
                Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            }.getOrNull()
        }

    fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}

object LocationFetcher {
    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentCoordinates(context: Context): Pair<Double, Double>? =
        withContext(Dispatchers.IO) {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                val cts = CancellationTokenSource()
                val current = runCatching {
                    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
                }.getOrNull()
                if (current != null) {
                    return@withContext current.latitude to current.longitude
                }
                val last = runCatching { client.lastLocation.await() }.getOrNull()
                if (last != null) {
                    return@withContext last.latitude to last.longitude
                }
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                val fallback: Location? = lm?.let {
                    runCatching { it.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
                        ?: runCatching { it.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()
                }
                fallback?.let { it.latitude to it.longitude }
            } catch (_: SecurityException) {
                null
            } catch (_: Exception) {
                null
            }
        }
}

object DailyPdfReportGenerator {
    suspend fun generateAndShareDailyReport(
        context: Context,
        businessName: String,
        dateKey: String,
        guards: List<SecurityGuard>,
        todayAttendance: List<GuardAttendance>,
        todayCharts: List<DutyChartEntry>,
        salaries: List<GuardSalarySummary>,
        leaves: List<LeaveRequest>,
        sosAlerts: List<SosAlert>
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val goldPaint = Paint().apply { color = Color.rgb(212, 175, 55) }
            val darkPaint = Paint().apply {
                color = Color.rgb(17, 17, 17)
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(179, 135, 22)
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(45, 45, 52)
                textSize = 10.5f
            }
            val mutedPaint = Paint().apply {
                color = Color.rgb(100, 100, 110)
                textSize = 9.5f
            }

            // Header Banner
            canvas.drawRect(32f, 32f, 563f, 88f, goldPaint)
            canvas.drawText("OMZOO SECURITY - DAILY REPORT", 46f, 58f, darkPaint)
            canvas.drawText("$businessName  •  Date: $dateKey", 46f, 76f, bodyPaint)

            var y = 114f
            val presentCount = todayAttendance.count { it.resolvedStatus() == AttendanceStatus.PRESENT }
            val lateCount = todayAttendance.count { it.resolvedStatus() == AttendanceStatus.LATE }
            val absentCount = todayAttendance.count { it.resolvedStatus() == AttendanceStatus.ABSENT }
            val replacedCount = todayAttendance.count { it.resolvedStatus() == AttendanceStatus.REPLACED }

            canvas.drawText("1. EXECUTIVE SUMMARY", 36f, y, sectionPaint)
            y += 18f
            canvas.drawText(
                "Total Guards: ${guards.size}  |  Present: $presentCount  |  Late: $lateCount  |  Absent: $absentCount  |  Replaced: $replacedCount",
                36f,
                y,
                bodyPaint
            )
            y += 16f
            val totalSalaryPool = salaries.sumOf { it.earnedSalary }
            val pendingLeaves = leaves.count { it.status == "PENDING" }
            val activeSos = sosAlerts.count { it.status == "ACTIVE" }
            canvas.drawText(
                "Earned Salary Pool: ${SecurityDateUtils.formatInr(totalSalaryPool)}  |  Pending Leaves: $pendingLeaves  |  Active SOS: $activeSos",
                36f,
                y,
                bodyPaint
            )

            y += 28f
            canvas.drawText("2. GUARD ATTENDANCE & SHIFT ROSTER ($dateKey)", 36f, y, sectionPaint)
            y += 16f
            canvas.drawLine(36f, y, 559f, y, goldPaint)
            y += 14f

            if (guards.isEmpty()) {
                canvas.drawText("No guards registered yet.", 36f, y, mutedPaint)
                y += 16f
            } else {
                guards.take(18).forEach { guard ->
                    val att = todayAttendance.firstOrNull { it.guardId == guard.id }
                    val statusLabel = att?.resolvedStatus()?.label ?: "Not Marked"
                    val checkText = buildString {
                        if (!att?.checkInTime.isNullOrBlank()) append("In ${att?.checkInTime}")
                        if (!att?.checkOutTime.isNullOrBlank()) append(" / Out ${att?.checkOutTime}")
                        if (!att?.replacedByGuardName.isNullOrBlank()) append(" -> ${att?.replacedByGuardName}")
                    }
                    val line = "${guard.name} (${guard.resolvedShift().label}) • ${guard.assignedSite} • $statusLabel $checkText"
                    canvas.drawText(line.take(92), 36f, y, bodyPaint)
                    y += 15f
                }
            }

            y += 14f
            canvas.drawText("3. AUTO SALARY BREAKDOWN", 36f, y, sectionPaint)
            y += 16f
            canvas.drawLine(36f, y, 559f, y, goldPaint)
            y += 14f
            salaries.take(12).forEach { sal ->
                val line = "${sal.guard.name}: ${sal.presentDays}P / ${sal.lateDays}L / ${sal.absentDays}A  •  Rate ${SecurityDateUtils.formatInr(sal.guard.dailyRate)}/day  •  Net ${SecurityDateUtils.formatInr(sal.earnedSalary)}"
                canvas.drawText(line.take(92), 36f, y, bodyPaint)
                y += 15f
            }

            if (y < 760f && todayCharts.isNotEmpty()) {
                y += 12f
                canvas.drawText("4. TODAY'S DUTY CHART (${todayCharts.size} ASSIGNMENTS)", 36f, y, sectionPaint)
                y += 16f
                todayCharts.take(8).forEach { chart ->
                    if (y < 805f) {
                        canvas.drawText(
                            "${chart.guardName}: ${chart.shiftTime} @ ${chart.siteName}".take(92),
                            36f,
                            y,
                            bodyPaint
                        )
                        y += 14f
                    }
                }
            }

            canvas.drawText(
                "Generated by OMZOO Security CRM • ${SecurityDateUtils.formatDateTime(System.currentTimeMillis())}",
                36f,
                818f,
                mutedPaint
            )
            doc.finishPage(page)

            val fileName = "OMZOO_Security_Report_${dateKey}.pdf"
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val cacheFile = File(reportsDir, fileName)
            FileOutputStream(cacheFile).use { out -> doc.writeTo(out) }

            // Also save to device Downloads on Android 10+ (zero-permission MediaStore)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { uri ->
                    resolver.openOutputStream(uri)?.use { os ->
                        cacheFile.inputStream().use { ins -> ins.copyTo(os) }
                    }
                }
            }
            doc.close()

            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
            withContext(Dispatchers.Main) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(fileUri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, fileUri)
                    putExtra(Intent.EXTRA_SUBJECT, "OMZOO Security Daily Report ($dateKey)")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Open or Share Daily Report PDF").apply {
                    putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(viewIntent))
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(chooser) }
            }

            "Daily Report PDF downloaded: $fileName"
        }
    }

    suspend fun generateAndShareHospitalityReport(
        context: Context,
        businessName: String,
        dateKey: String,
        todayOrders: List<HospitalityOrder>,
        todaySale: Double,
        todayProfit: Double,
        lowStockItems: List<MenuItem>,
        bookings: List<HospitalityBooking>
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val goldPaint = Paint().apply { color = Color.rgb(212, 175, 55) }
            val darkPaint = Paint().apply {
                color = Color.rgb(17, 17, 17)
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(179, 135, 22)
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(45, 45, 52)
                textSize = 10.5f
            }
            val mutedPaint = Paint().apply {
                color = Color.rgb(100, 100, 110)
                textSize = 9.5f
            }

            canvas.drawRect(32f, 32f, 563f, 88f, goldPaint)
            canvas.drawText("OMZOO HOSPITALITY - DAILY HISAB REPORT", 46f, 58f, darkPaint)
            canvas.drawText("$businessName  •  Date: $dateKey", 46f, 76f, bodyPaint)

            var y = 116f
            canvas.drawText("1. DAILY HISAB SUMMARY", 36f, y, sectionPaint)
            y += 18f
            val paidCount = todayOrders.count { it.paid }
            val activeRooms = bookings.count { it.resolvedType() == BookingType.ROOM && it.status == "CHECKED_IN" }
            canvas.drawText(
                "Today Total Sale: ${SecurityDateUtils.formatInr(todaySale)}  |  Estimated Profit: ${SecurityDateUtils.formatInr(todayProfit)}",
                36f,
                y,
                bodyPaint
            )
            y += 16f
            canvas.drawText(
                "Today Orders: ${todayOrders.size} (Paid: $paidCount)  |  Low Stock Alerts: ${lowStockItems.size}  |  Checked-In Rooms: $activeRooms",
                36f,
                y,
                bodyPaint
            )

            y += 28f
            canvas.drawText("2. TODAY'S ORDERS & BILLING ($dateKey)", 36f, y, sectionPaint)
            y += 14f
            canvas.drawLine(36f, y, 559f, y, goldPaint)
            y += 15f
            if (todayOrders.isEmpty()) {
                canvas.drawText("No orders placed today yet.", 36f, y, mutedPaint)
                y += 16f
            } else {
                todayOrders.take(18).forEach { ord ->
                    val paidTag = if (ord.paid) "PAID" else "OPEN"
                    val line = "${ord.orderNumber} (${ord.tableOrRoom}) • ${SecurityDateUtils.formatInr(ord.totalAmount)} • ${ord.resolvedStatus().label} [$paidTag]"
                    canvas.drawText(line.take(92), 36f, y, bodyPaint)
                    y += 15f
                }
            }

            y += 14f
            canvas.drawText("3. LOW STOCK ALERT ITEMS (${lowStockItems.size})", 36f, y, sectionPaint)
            y += 14f
            canvas.drawLine(36f, y, 559f, y, goldPaint)
            y += 15f
            if (lowStockItems.isEmpty()) {
                canvas.drawText("All menu items are well stocked.", 36f, y, mutedPaint)
            } else {
                lowStockItems.take(10).forEach { item ->
                    canvas.drawText(
                        "${item.name} (${item.category}) • Stock Left: ${item.stockQty} (Threshold: ${item.lowStockThreshold})".take(92),
                        36f,
                        y,
                        bodyPaint
                    )
                    y += 14f
                }
            }

            canvas.drawText(
                "Generated by OMZOO Restaurant / Hotel / Cafe CRM • ${SecurityDateUtils.formatDateTime(System.currentTimeMillis())}",
                36f,
                818f,
                mutedPaint
            )
            doc.finishPage(page)

            val fileName = "OMZOO_Daily_Hisab_${dateKey}.pdf"
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val cacheFile = File(reportsDir, fileName)
            FileOutputStream(cacheFile).use { out -> doc.writeTo(out) }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { uri ->
                    resolver.openOutputStream(uri)?.use { os ->
                        cacheFile.inputStream().use { ins -> ins.copyTo(os) }
                    }
                }
            }
            doc.close()

            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
            withContext(Dispatchers.Main) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(fileUri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, fileUri)
                    putExtra(Intent.EXTRA_SUBJECT, "OMZOO Daily Hisab Report ($dateKey)")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Open or Share Daily Hisab PDF").apply {
                    putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(viewIntent))
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(chooser) }
            }

            "Daily Hisab PDF downloaded: $fileName"
        }
    }

    suspend fun generateAndShareShopReport(
        context: Context,
        businessName: String,
        brand: ShopBrand,
        dateKey: String,
        branches: List<ShopBranch>,
        products: List<ShopProduct>,
        sales: List<ShopSale>,
        bakiCustomers: List<GroceryBakiCustomer>
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val goldPaint = Paint().apply { color = Color.rgb(212, 175, 55) }
            val darkPaint = Paint().apply {
                color = Color.rgb(17, 17, 17)
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(179, 135, 22)
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(45, 45, 52)
                textSize = 10.5f
            }
            val mutedPaint = Paint().apply {
                color = Color.rgb(100, 100, 110)
                textSize = 9.5f
            }

            val todaySales = sales.filter { it.dateKey == dateKey }
            val todayTotal = todaySales.sumOf { it.totalAmount }
            val totalRevenue = sales.sumOf { it.totalAmount }
            val paidReceived = todaySales.sumOf { it.paidAmount }
            val totalBaki = bakiCustomers.sumOf { it.totalBakiDue }
            val lowStock = products.filter { it.hasLowStock() }
            val stockValue = products.sumOf { it.stockQty * it.price }

            canvas.drawRect(32f, 32f, 563f, 88f, goldPaint)
            canvas.drawText("OMZOO SHOP'S (${brand.label.uppercase()}) - MONEY & HISAB REPORT", 44f, 58f, darkPaint)
            canvas.drawText("$businessName  •  Date: $dateKey", 44f, 76f, bodyPaint)

            var y = 116f
            canvas.drawText("1. EXECUTIVE MONEY SUMMARY", 36f, y, sectionPaint)
            y += 18f
            canvas.drawText(
                "Today Sale: ${SecurityDateUtils.formatInr(todayTotal)}  |  Paid Received Today: ${SecurityDateUtils.formatInr(paidReceived)}  |  All-Time Sale: ${SecurityDateUtils.formatInr(totalRevenue)}",
                36f,
                y,
                bodyPaint
            )
            y += 16f
            val thirdMetric = if (brand == ShopBrand.GROCERY) {
                "Outstanding Udhaar/Baki: ${SecurityDateUtils.formatInr(totalBaki)} (${bakiCustomers.count { it.totalBakiDue > 0.0 }} customers)"
            } else {
                "Branches: ${branches.size} (Blocked: ${branches.count { it.blocked }})  |  Stock Value: ${SecurityDateUtils.formatInr(stockValue)}"
            }
            canvas.drawText(
                "$thirdMetric  |  Low Stock Alerts: ${lowStock.size}",
                36f,
                y,
                bodyPaint
            )

            y += 28f
            if (brand == ShopBrand.GROCERY) {
                canvas.drawText("2. BAKI KHATA / CREDIT BOOK (${bakiCustomers.size} CUSTOMERS)", 36f, y, sectionPaint)
                y += 14f
                canvas.drawLine(36f, y, 559f, y, goldPaint)
                y += 15f
                if (bakiCustomers.isEmpty()) {
                    canvas.drawText("No Baki Khata customers yet.", 36f, y, mutedPaint)
                    y += 16f
                } else {
                    bakiCustomers.take(14).forEach { cust ->
                        val line = "${cust.name} (${cust.phone}) • Due: ${SecurityDateUtils.formatInr(cust.totalBakiDue)} • Reminders: ${cust.reminderCount}"
                        canvas.drawText(line.take(92), 36f, y, bodyPaint)
                        y += 15f
                    }
                }
            } else {
                canvas.drawText("2. BRANCH LIVE SALE & STATUS (${branches.size} BRANCHES)", 36f, y, sectionPaint)
                y += 14f
                canvas.drawLine(36f, y, 559f, y, goldPaint)
                y += 15f
                if (branches.isEmpty()) {
                    canvas.drawText("No branches configured yet.", 36f, y, mutedPaint)
                    y += 16f
                } else {
                    branches.take(12).forEach { br ->
                        val brToday = todaySales.filter { it.branchId == br.id }.sumOf { it.totalAmount }
                        val brStock = products.filter { it.branchId == br.id }.sumOf { it.stockQty }
                        val statusTag = if (br.blocked) "BLOCKED" else "ACTIVE"
                        val line = "${br.name} (${br.location.ifBlank { "Main" }}) • Today: ${SecurityDateUtils.formatInr(brToday)} • Stock: $brStock [$statusTag]"
                        canvas.drawText(line.take(92), 36f, y, bodyPaint)
                        y += 15f
                    }
                }
            }

            y += 14f
            canvas.drawText("3. TODAY'S BILLS & SALES (${todaySales.size})", 36f, y, sectionPaint)
            y += 14f
            canvas.drawLine(36f, y, 559f, y, goldPaint)
            y += 15f
            if (todaySales.isEmpty()) {
                canvas.drawText("No bills recorded today yet.", 36f, y, mutedPaint)
                y += 16f
            } else {
                todaySales.take(12).forEach { sale ->
                    if (y < 760f) {
                        val line = "${sale.billNumber} • ${sale.itemsSummary} • ${SecurityDateUtils.formatInr(sale.totalAmount)} (${sale.resolvedPaymentMode().label})"
                        canvas.drawText(line.take(92), 36f, y, bodyPaint)
                        y += 14f
                    }
                }
            }

            canvas.drawText(
                "Generated by OMZOO Shop's (${brand.label}) CRM • ${SecurityDateUtils.formatDateTime(System.currentTimeMillis())}",
                36f,
                818f,
                mutedPaint
            )
            doc.finishPage(page)

            val fileName = "OMZOO_${brand.label}_Report_${dateKey}.pdf"
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val cacheFile = File(reportsDir, fileName)
            FileOutputStream(cacheFile).use { out -> doc.writeTo(out) }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { uri ->
                    resolver.openOutputStream(uri)?.use { os ->
                        cacheFile.inputStream().use { ins -> ins.copyTo(os) }
                    }
                }
            }
            doc.close()

            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
            withContext(Dispatchers.Main) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(fileUri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, fileUri)
                    putExtra(Intent.EXTRA_SUBJECT, "OMZOO ${brand.label} Report ($dateKey)")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Open or Share ${brand.label} PDF").apply {
                    putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(viewIntent))
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(chooser) }
            }

            "${brand.label} Report PDF downloaded: $fileName"
        }
    }
}
