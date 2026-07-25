package com.example.data.repository

import com.example.data.dao.WorkshopDao
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow

class WorkshopRepository(private val dao: WorkshopDao) {

    // --- Employee Operations ---
    val allEmployees: Flow<List<Employee>> = dao.getAllEmployees()
    
    suspend fun insertEmployee(employee: Employee) = dao.insertEmployee(employee)
    suspend fun deleteEmployee(employee: Employee) = dao.deleteEmployee(employee)
    fun getSalaryPaymentsForEmployee(id: Int) = dao.getSalaryPaymentsForEmployee(id)
    fun getJobCardsForEmployee(id: Int) = dao.getJobCardsForEmployee(id)


    // --- Inventory/Part Operations ---
    val allParts: Flow<List<Part>> = dao.getAllParts()
    
    suspend fun insertPart(part: Part) = dao.insertPart(part)
    suspend fun deletePart(part: Part) = dao.deletePart(part)
    suspend fun getPartById(id: Int) = dao.getPartById(id)
    suspend fun updatePartStock(id: Int, newStock: Int) = dao.updatePartStock(id, newStock)


    // --- Tool Operations ---
    val allTools: Flow<List<Tool>> = dao.getAllTools()
    
    suspend fun insertTool(tool: Tool) = dao.insertTool(tool)
    suspend fun deleteTool(tool: Tool) = dao.deleteTool(tool)


    // --- Customer Operations ---
    val allCustomers: Flow<List<Customer>> = dao.getAllCustomers()
    
    suspend fun insertCustomer(customer: Customer) = dao.insertCustomer(customer)
    suspend fun deleteCustomer(customer: Customer) = dao.deleteCustomer(customer)
    suspend fun getCustomerByPhone(phone: String) = dao.getCustomerByPhone(phone)
    fun getJobCardsForCustomer(phone: String) = dao.getJobCardsForCustomer(phone)


    // --- Job Card Operations ---
    val allJobCards: Flow<List<JobCardWithParts>> = dao.getAllJobCards()

    suspend fun saveJobCardWithParts(jobCard: JobCard, partsUsed: List<JobCardPart>) =
        dao.saveJobCardWithParts(jobCard, partsUsed)

    suspend fun deleteJobCardWithParts(jobCardId: Int) =
        dao.deleteJobCardWithParts(jobCardId)


    // --- Rent Operations ---
    val allRentPayments: Flow<List<RentPayment>> = dao.getAllRentPayments()
    
    suspend fun insertRentPayment(rentPayment: RentPayment) = dao.insertRentPayment(rentPayment)
    suspend fun deleteRentPayment(rentPayment: RentPayment) = dao.deleteRentPayment(rentPayment)


    // --- Salary Operations ---
    val allSalaryPayments: Flow<List<SalaryPayment>> = dao.getAllSalaryPayments()
    
    suspend fun insertSalaryPayment(salaryPayment: SalaryPayment) = dao.insertSalaryPayment(salaryPayment)
    suspend fun deleteSalaryPayment(salaryPayment: SalaryPayment) = dao.deleteSalaryPayment(salaryPayment)
}
