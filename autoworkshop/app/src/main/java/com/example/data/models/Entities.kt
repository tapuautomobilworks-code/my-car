package com.example.data.models

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val role: String,
    val avatarUrl: String? = null
)

@Entity(tableName = "parts")
data class Part(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val brand: String,
    val stockQuantity: Int,
    val stockInDate: String,
    val warrantyPeriod: String, // e.g. "6 Months", "1 Year", "None"
    val conditionType: String, // "New", "Old", "Reconditioned", "Used"
    val unitPrice: Double,
    val notes: String
)

@Entity(tableName = "tools")
data class Tool(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int,
    val status: String // "Active", "In Repair", "Damaged"
)

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey val phone: String, // primary key is their contact number
    val name: String,
    val vehicleNumber: String,
    val vehicleModel: String,
    val address: String
)

@Entity(tableName = "job_cards")
data class JobCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val vehicleNumber: String,
    val vehicleModel: String,
    val ownerName: String,
    val customerContact: String,
    val date: Long, // timestamp
    val address: String,
    val serviceDescription: String,
    val assignedMechanicId: Int,
    val assignedMechanicName: String,
    val totalLaborCharges: Double,
    val totalPartsCost: Double,
    val totalBillAmount: Double,
    val isPaid: Boolean
)

@Entity(tableName = "job_card_parts")
data class JobCardPart(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobCardId: Int,
    val partId: Int,
    val partName: String,
    val partBrand: String,
    val quantityUsed: Int,
    val unitPrice: Double
)

@Entity(tableName = "rent_payments")
data class RentPayment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long,
    val rentType: String, // e.g. "Garage Rent", "Shop Rent"
    val amountPaid: Double
)

@Entity(tableName = "salary_payments")
data class SalaryPayment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: Int,
    val employeeName: String,
    val paymentDate: Long,
    val amountPaid: Double
)

// Relational Aggregations
data class JobCardWithParts(
    @Embedded val jobCard: JobCard,
    @Relation(
        parentColumn = "id",
        entityColumn = "jobCardId"
    )
    val partsUsed: List<JobCardPart>
)
