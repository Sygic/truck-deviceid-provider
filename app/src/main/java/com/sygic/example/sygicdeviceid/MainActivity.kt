package com.sygic.example.sygicdeviceid

import android.content.ContentValues
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.widget.TextView
import android.widget.Toast
import androidx.core.database.getStringOrNull
import com.sygic.example.sygicdeviceid.databinding.ActivityMainBinding
import java.util.*

private const val KEY_ID = "id"
private const val KEY_AID = "aid"
private const val KEY_PRODUCT = "product"

class MainActivity : AppCompatActivity() {

    // use "content://com.sygic.fleet.provider/id" for Sygic Professional navigation
    // use "content://com.sygic.truck.provider/id" for Sygic Truck navigation
    private val sygicProviderUri = Uri.parse("content://com.sygic.fleet.provider/id")
    private val sygicProviderAlternativeUri = Uri.parse("content://com.sygic.fleet.provider/aid")
    private val sygicProviderProductUri = Uri.parse("content://com.sygic.fleet.provider/product")
    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater, null, false)
        setContentView(binding.root)

        binding.btnGetId.setOnClickListener {
            val sygicId = getSygicId()
            if (sygicId != null)
                binding.textId.text = sygicId
            else
                Toast.makeText(this, "Failed to get ID", Toast.LENGTH_SHORT).show()
        }

        binding.btnGenerateId.setOnClickListener {
            binding.editId.setText(UUID.randomUUID().toString(), TextView.BufferType.EDITABLE)
        }

        binding.btnAGetId.setOnClickListener {
            binding.tvAGetId.setText(getAlternativeId() ?: "No alternative ID set")
        }

        binding.btnSetId.setOnClickListener {
            val newId = binding.editId.text.toString()
            if(!TextUtils.isEmpty(newId)) {
                val success = setSygicId(newId)
                val msg = if(success) "New ID set successfully" else "Failed to set ID"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnGetProducts.setOnClickListener {
            contentResolver.query(sygicProviderProductUri, arrayOf(KEY_PRODUCT), null, null, null)?.use {
                val result = if (it.moveToFirst()) it.getStringOrNull(0) else null
                binding.tvProducts.text = result ?: "No products found"
            }
        }
    }

    /** Returns Sygic device ID or null if device ID can't be read. */
    private fun getSygicId(): String? {
        contentResolver.query(sygicProviderUri, arrayOf(KEY_ID), null, null, null)?.use {
            return if (it.moveToFirst()) it.getStringOrNull(0) else null
        }
        return null
    }

    /** Returns Sygic device ID or null if device ID can't be read. */
    private fun getAlternativeId(): String? {
        contentResolver.query(sygicProviderAlternativeUri, arrayOf(KEY_AID), null, null, null)?.use {
            return if (it.moveToFirst()) it.getStringOrNull(0) else null
        }
        return null
    }

    /** Pushes new alternative ID to Sygic app. Returns true if success. */
    private fun setSygicId(id: String): Boolean {
        val contentValues = ContentValues(1).apply {
            put(KEY_ID, id)
        }
        return contentResolver.insert(sygicProviderUri, contentValues) != null
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
