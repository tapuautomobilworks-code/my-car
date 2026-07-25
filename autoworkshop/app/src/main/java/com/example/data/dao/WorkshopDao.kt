package com.example.data.dao

import androidx.room.*
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkshopDao {

    // --- Employee Queries ---
    @Query("SELECT * FROM employees ORDER BY name ASC")
    fun getAllEmployees(): Flow<List<Employee>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee): Long

    @Delete
    suspend fun deleteEmployee(employee: Employee)


    // --- Part (Inventory) Queries ---
    @Query("SELECT * FROM parts ORDER BY name ASC")
    fun getAllParts(): Flow<List<Part>>

    @Query("SELECT * FROM parts WHERE id = :id LIMIT 1")
    suspend fun getPartById(id: Int): Part?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPart(part: Part): Long

    @Query("UPDATE parts SET stockQuantity = :newStock WHERE id = :id")
    suspend fun updatePartStock(id: Int, newStock: Int)

    @Delete
    suspend fun deletePart(part: Part)


    // --- Tool Queries ---
    @Query("SELECT * FROM tools ORDER BY name ASC")
    fun getAllTools(): Flow<List<Tool>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTool(tool: Tool): Long

    @Delete
    suspend fun deleteTool(tool: Tool)


    // --- Customer Queries ---
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE phone = :phone LIMIT 1")
    suspend fun getCustomerByPhone(phone: String): Customer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Delete
    suspend fun deleteCustomer(customer: Customer)


    // --- Job Card Queries ---
    @Transaction
    @Query("SELECT * FROM job_cards ORDER BY date DESC")
    fun getAllJobCards(): Flow<List<JobCardWithParts>>

    @Transaction
    @Query("SELECT * FROM job_cards WHERE customerContact = :phone ORDER BY date DESC")
    fun getJobCardsForCustomer(phone: String): Flow<List<JobCardWithParts>>

    @Transaction
    @Query("SELECT * FROM job_cards WHERE assignedMechanicId = :mechanicId ORDER BY date DESC")
    fun getJobCardsForEmployee(mechanicId: Int): Flow<List<JobCardWithParts>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobCard(jobCard: JobCard): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobCardPart(part: JobCardPart): Long

    @Query("DELETE FROM job_cards WHERE id = :jobCardId")
    suspend fun deleteJobCardById(jobCardId: Int)

    @Query("DELETE FROM job_card_parts WHERE jobCardId = :jobCardId")
    suspend fun deleteJobCardPartsByJobCardId(jobCardId: Int)


    // --- Financial Queries (Rent) ---
    @Query("SELECT * FROM rent_payments ORDER BY date DESC")
    fun getAllRentPayments(): Flow<List<RentPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRentPayment(rentPayment: RentPayment): Long

    @Delete
    suspend fun deleteRentPayment(rentPayment: RentPayment)


    // --- Financial Queries (Salary) ---
    @Query("SELECT * FROM salary_payments ORDER BY paymentDate DESC")
    fun getAllSalaryPayments(): Flow<List<SalaryPayment>>

    @Query("SELECT * FROM salary_payments WHERE employeeId = :employeeId ORDER BY paymentDate DESC")
    fun getSalaryPaymentsForEmployee(employeeId: Int): Flow<List<SalaryPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaryPayment(salaryPayment: SalaryPayment): Long

    @Delete
    suspend fun deleteSalaryPayment(salaryPayment: SalaryPayment)


    // --- INTERCONNECTED SYSTEM TRANSACTION ---
    @Transaction
    suspend fun saveJobCardWithParts(jobCard: JobCard, partsUsed: List<JobCardPart>) {
        // 1. Insert/update Customer profile automatically
        val customer = Customer(
            phone = jobCard.customerContact,
            name = jobCard.ownerName,
            vehicleNumber = jobCard.vehicleNumber,
            vehicleModel = jobCard.vehicleModel,
            address = jobCard.address
        )
        insertCustomer(customer)

        // 2. Insert the Job Card
        val jobCardId = insertJobCard(jobCard).toInt()

        // 3. Process each part used
        for (partUsed in partsUsed) {
            val partRecord = partUsed.copy(jobCardId = jobCardId)
            insertJobCardPart(partRecord)

            val currentPart = getPartById(partUsed.partId)
            if (currentPart != null) {
                val updatedQuantity = (currentPart.stockQuantity - partUsed.quantityUsed).coerceAtLeast(0)
                updatePartStock(partUsed.partId, updatedQuantity)
            }
        }
    }

    @Transaction
    suspend fun deleteJobCardWithParts(jobCardId: Int) {
        // Find if we need to restore inventory stock (optional, but let's do simple deletion)
        deleteJobCardPartsByJobCardId(jobCardId)
        deleteJobCardById(jobCardId)
    }
}
