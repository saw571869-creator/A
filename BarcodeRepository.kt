package com.example.database

import kotlinx.coroutines.flow.Flow

class BarcodeRepository(private val barcodeDao: BarcodeDao) {
    val allBarcodes: Flow<List<BarcodeEntity>> = barcodeDao.getAllBarcodes()

    fun searchBarcodes(query: String): Flow<List<BarcodeEntity>> {
        return barcodeDao.searchBarcodes("%$query%")
    }

    suspend fun insertBarcode(barcode: BarcodeEntity): Long {
        return barcodeDao.insertBarcode(barcode)
    }

    suspend fun updateBarcode(barcode: BarcodeEntity) {
        barcodeDao.updateBarcode(barcode)
    }

    suspend fun deleteBarcode(barcode: BarcodeEntity) {
        barcodeDao.deleteBarcode(barcode)
    }

    suspend fun deleteBarcodeById(id: Int) {
        barcodeDao.deleteBarcodeById(id)
    }
}
