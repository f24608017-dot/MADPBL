package com.duakhan.foodstore

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.duakhan.foodstore.data.CartManager
import com.duakhan.foodstore.ui.order.OrderConfirmationActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ClientBased : AppCompatActivity() {

    private val db by lazy { FirebaseFirestore.getInstance() }

    private var selectedPaymentMethod: String = ""
    private var orderInstructions: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }
        setContentView(R.layout.activity_client_based)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etCustomerName = findViewById<TextInputEditText>(R.id.etCustomerName)
        val etCustomerPhone = findViewById<TextInputEditText>(R.id.etCustomerPhone)
        val etCustomerEmail = findViewById<TextInputEditText>(R.id.etCustomerEmail)
        val etAlternatePhone = findViewById<TextInputEditText>(R.id.etAlternatePhone)
        val tvDeliveryAddress = findViewById<TextView>(R.id.tvDeliveryAddress)
        val tvAddInstructions = findViewById<TextView>(R.id.tvAddInstructions)
        val tvPaymentMethod = findViewById<TextView>(R.id.tvPaymentMethod)
        val btnChoosePayment = findViewById<MaterialButton>(R.id.btnChoosePayment)
        val btnConfirmOrder = findViewById<MaterialButton>(R.id.btnConfirmOrder)

        // Back button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Populate live cart totals
        findViewById<TextView>(R.id.tvCheckoutSubtotal).text =
            getString(R.string.store_price_pkr, CartManager.getSubtotal())
        findViewById<TextView>(R.id.tvCheckoutDeliveryFee).text =
            getString(R.string.store_price_pkr, CartManager.getDeliveryFee())

        // Choose Payment Method dialog
        val paymentOptions = arrayOf("Cash on Delivery", "JazzCash", "EasyPaisa", "Credit / Debit Card")
        btnChoosePayment.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Select Payment Method")
                .setItems(paymentOptions) { _, which ->
                    selectedPaymentMethod = paymentOptions[which]
                    tvPaymentMethod.text = selectedPaymentMethod
                }
                .show()
        }

        // Optional: Add instructions dialog
        tvAddInstructions.setOnClickListener {
            val input = EditText(this).apply {
                hint = "e.g. Ring the bell, extra ketchup"
                setText(orderInstructions)
            }
            AlertDialog.Builder(this)
                .setTitle("Order Instructions")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    orderInstructions = input.text.toString().trim()
                    tvAddInstructions.text = if (orderInstructions.isNotEmpty()) {
                        "Note: $orderInstructions"
                    } else {
                        "+ Add any instructions for your order"
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Confirm Order -> Validate -> Save to Firebase -> Go to OrderConfirmationActivity
        btnConfirmOrder.setOnClickListener {
            if (CartManager.getItems().isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val name = etCustomerName.text?.toString()?.trim().orEmpty()
            val phone = etCustomerPhone.text?.toString()?.trim().orEmpty()
            val email = etCustomerEmail.text?.toString()?.trim().orEmpty()
            val altPhone = etAlternatePhone.text?.toString()?.trim().orEmpty()
            val address = tvDeliveryAddress.text?.toString()?.trim().orEmpty()

            // Required field checks
            if (name.isEmpty()) {
                etCustomerName.error = "Name is required"
                etCustomerName.requestFocus()
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                etCustomerPhone.error = "Phone number is required"
                etCustomerPhone.requestFocus()
                return@setOnClickListener
            }
            if (selectedPaymentMethod.isEmpty()) {
                Toast.makeText(this, "Please choose a payment method", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Disable button while saving to prevent double-taps
            btnConfirmOrder.isEnabled = false
            btnConfirmOrder.text = "Placing order..."

            val orderSummary = CartManager.placeOrder()

            val orderData = hashMapOf(
                "orderId" to orderSummary.orderId,
                "customerName" to name,
                "phone" to "+92$phone",
                "email" to email,
                "alternatePhone" to if (altPhone.isNotEmpty()) "+92$altPhone" else "",
                "deliveryAddress" to if (address == "Tap to add address") "" else address,
                "instructions" to orderInstructions,
                "paymentMethod" to selectedPaymentMethod,
                "subtotal" to orderSummary.subtotal,
                "deliveryFee" to orderSummary.deliveryFee,
                "total" to orderSummary.total,
                "items" to orderSummary.items.map { item ->
                    hashMapOf(
                        "name" to item.menuItem.name,
                        "quantity" to item.quantity,
                        "unitPrice" to item.menuItem.pricePkr,
                        "totalPrice" to item.totalPrice
                    )
                },
                "createdAt" to FieldValue.serverTimestamp()
            )

            db.collection("orders")
                .document(orderSummary.orderId)
                .set(orderData)
                .addOnSuccessListener {
                    val intent = Intent(this, OrderConfirmationActivity::class.java).apply {
                        putExtra(OrderConfirmationActivity.EXTRA_ORDER_SUMMARY, orderSummary)
                    }
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    btnConfirmOrder.isEnabled = true
                    btnConfirmOrder.text = "Confirm Order"
                    Toast.makeText(
                        this,
                        "Failed to save order: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}