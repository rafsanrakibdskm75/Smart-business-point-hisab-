package com.example.data.local.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nameEn: String,
    val nameBn: String,
    val type: String, // "INCOME" or "EXPENSE"
    val iconKey: String,
    val colorHex: Long,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["dateEpochDay"]),
        Index(value = ["categoryId"]),
        Index(value = ["type"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String, // "INCOME" or "EXPENSE"
    val amountMinor: Long,
    val categoryId: Long,
    val note: String,
    val partyName: String = "",
    val paymentMethod: String = "CASH",
    val businessSource: String = "GENERAL",
    val tags: String = "",
    val dateEpochDay: Long,
    val timeMinutes: Int?,
    val createdAt: Long,
    val updatedAt: Long
)

data class TransactionWithCategory(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity?
)
