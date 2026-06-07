package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BarcodeDao {
    @Query("SELECT * FROM barcodes ORDER BY timestamp DESC")
    fun getAllBarcodes(): Flow<List<BarcodeEntity>>

    @Query("SELECT * FROM barcodes WHERE title LIKE :query OR url LIKE :query ORDER BY timestamp DESC")
    fun searchBarcodes(query: String): Flow<List<BarcodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBarcode(barcode: BarcodeEntity): Long

    @Update
    suspend fun updateBarcode(barcode: BarcodeEntity)

    @Delete
    suspend fun deleteBarcode(barcode: BarcodeEntity)

    @Query("DELETE FROM barcodes WHERE id = :id")
    suspend fun deleteBarcodeById(id: Int)
}
