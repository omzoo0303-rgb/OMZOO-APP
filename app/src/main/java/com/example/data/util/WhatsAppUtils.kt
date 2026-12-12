package com.example.data.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppUtils {
    fun sendWhatsAppMessage(context: Context, phoneNumber: String, message: String) {
        val cleanPhone = phoneNumber.filter { it.isDigit() }
        if (cleanPhone.isBlank()) {
            Toast.makeText(context, "Invalid phone number for WhatsApp", Toast.LENGTH_SHORT).show()
            return
        }
        val encodedMessage = Uri.encode(message)
        val url = "https://wa.me/$cleanPhone?text=$encodedMessage"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "WhatsApp not installed or unable to open link", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendBakiReminder(context: Context, customerName: String, phone: String, dueAmount: Double) {
        val msg = "Hello $customerName, your Baki / Udhaar due is ₹${dueAmount.toInt()} at OMZOO CRM. Please pay at your earliest convenience. Thank you!"
        sendWhatsAppMessage(context, phone, msg)
    }

    fun sendSalaryReminder(context: Context, staffName: String, phone: String, salaryAmount: Double) {
        val msg = "Dear $staffName, your salary of ₹${salaryAmount.toInt()} has been credited successfully by OMZOO. Keep up the great work!"
        sendWhatsAppMessage(context, phone, msg)
    }

    fun sendLeaveReminder(context: Context, staffName: String, phone: String, status: String, fromDate: String, toDate: String) {
        val msg = "Hello $staffName, your leave request from $fromDate to $toDate has been $status by OMZOO Management."
        sendWhatsAppMessage(context, phone, msg)
    }

    fun sendLowStockReminder(context: Context, phone: String, itemName: String, stockQty: Long) {
        val msg = "ALERT: Low stock warning for item '$itemName' (Qty remaining: $stockQty). Please restock immediately on OMZOO."
        sendWhatsAppMessage(context, phone, msg)
    }

    fun sendSubscriptionReminder(context: Context, phone: String, planName: String, daysLeft: Int) {
        val msg = "ALERT: Your OMZOO CRM subscription plan '$planName' expires in $daysLeft days. Please renew now to avoid dashboard lock."
        sendWhatsAppMessage(context, phone, msg)
    }
}
