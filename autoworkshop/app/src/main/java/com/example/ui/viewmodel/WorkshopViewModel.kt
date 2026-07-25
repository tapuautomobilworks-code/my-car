package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.models.*
import com.example.data.repository.WorkshopRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WorkshopViewModel(private val repository: WorkshopRepository) : ViewModel() {

    // --- Core Database Flows ---
    val employees: StateFlow<List<Employee>> = repository.allEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val parts: StateFlow<List<Part>> = repository.allParts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tools: StateFlow<List<Tool>> = repository.allTools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobCards: StateFlow<List<JobCardWithParts>> = repository.allJobCards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rentPayments: StateFlow<List<RentPayment>> = repository.allRentPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val salaryPayments: StateFlow<List<SalaryPayment>> = repository.allSalaryPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- Reactive Dashboard Metrics ---
    val totalRevenue: StateFlow<Double> = jobCards
        .map { list -> list.sumOf { it.jobCard.totalBillAmount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = combine(rentPayments, salaryPayments) { rents, salaries ->
        rents.sumOf { it.amountPaid } + salaries.sumOf { it.amountPaid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val netProfit: StateFlow<Double> = combine(totalRevenue, totalExpenses) { rev, exp ->
        rev - exp
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val lowStockParts: StateFlow<List<Part>> = parts
        .map { list -> list.filter { it.stockQuantity <= 5 } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentActivities: StateFlow<List<ActivityItem>> = combine(
        jobCards, rentPayments, salaryPayments
    ) { jobs, rents, salaries ->
        val items = mutableListOf<ActivityItem>()
        jobs.take(10).forEach {
            items.add(
                ActivityItem(
                    title = "Job Card Added - ${it.jobCard.vehicleNumber}",
                    description = "${it.jobCard.ownerName} (${it.jobCard.vehicleModel}) - $${String.format("%.2f", it.jobCard.totalBillAmount)}",
                    timestamp = it.jobCard.date,
                    type = ActivityType.JOB_CARD,
                    amount = it.jobCard.totalBillAmount,
                    isIncome = true
                )
            )
        }
        rents.take(10).forEach {
            items.add(
                ActivityItem(
                    title = "Rent Paid - ${it.rentType}",
                    description = "Monthly business rental expense",
                    timestamp = it.date,
                    type = ActivityType.RENT,
                    amount = it.amountPaid,
                    isIncome = false
                )
            )
        }
        salaries.take(10).forEach {
            items.add(
                ActivityItem(
                    title = "Salary Disbursed",
                    description = "Paid to ${it.employeeName}",
                    timestamp = it.paymentDate,
                    type = ActivityType.SALARY,
                    amount = it.amountPaid,
                    isIncome = false
                )
            )
        }
        items.sortedByDescending { it.timestamp }.take(15)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- Database Initialization/Pre-population ---
    init {
        viewModelScope.launch {
            // Check if DB is empty, if so, pre-populate standard small-business dataset
            employees.firstOrNull()?.let { currentEmployees ->
                if (currentEmployees.isEmpty()) {
                    prePopulateDatabase()
                }
            }
        }
    }

    private suspend fun prePopulateDatabase() {
        // Add default mechanics
        val mech1 = Employee(name = "Tapu Sen", phone = "+1 (555) 019-2831", role = "Lead Mechanic", avatarUrl = "avatar_1")
        val mech2 = Employee(name = "Rahul Sharma", phone = "+1 (555) 014-9923", role = "Engine Specialist", avatarUrl = "avatar_2")
        val mech3 = Employee(name = "David Carter", phone = "+1 (555) 012-7485", role = "Electrical Specialist", avatarUrl = "avatar_3")
        val id1 = repository.insertEmployee(mech1).toInt()
        val id2 = repository.insertEmployee(mech2).toInt()
        val id3 = repository.insertEmployee(mech3).toInt()

        // Add default stock parts
        val part1 = Part(name = "Premium Brake Pads", brand = "Bosch", stockQuantity = 18, stockInDate = "2026-07-01", warrantyPeriod = "6 Months", conditionType = "New", unitPrice = 45.0, notes = "Suitable for sedans and compact SUVs.")
        val part2 = Part(name = "Synthetic Engine Oil (5W-30)", brand = "Mobil 1", stockQuantity = 12, stockInDate = "2026-07-05", warrantyPeriod = "None", conditionType = "New", unitPrice = 35.0, notes = "High performance lubrication.")
        val part3 = Part(name = "Laser Iridium Spark Plug", brand = "NGK", stockQuantity = 3, stockInDate = "2026-07-02", warrantyPeriod = "3 Months", conditionType = "New", unitPrice = 12.5, notes = "Fuel efficiency upgrade spark plug. LOW STOCK ALERT!")
        val part4 = Part(name = "12V Sealed Lead Acid Battery", brand = "Exide", stockQuantity = 5, stockInDate = "2026-06-25", warrantyPeriod = "1 Year", conditionType = "Reconditioned", unitPrice = 85.0, notes = "Fully tested and reconditioned with 1 year replacement policy.")
        val part5 = Part(name = "Oil Filter CF-102", brand = "Fram", stockQuantity = 22, stockInDate = "2026-07-03", warrantyPeriod = "None", conditionType = "New", unitPrice = 8.0, notes = "Standard spin-on filter.")
        val pId1 = repository.insertPart(part1).toInt()
        val pId2 = repository.insertPart(part2).toInt()
        val pId3 = repository.insertPart(part3).toInt()
        val pId4 = repository.insertPart(part4).toInt()
        val pId5 = repository.insertPart(part5).toInt()

        // Add default tools
        repository.insertTool(Tool(name = "Hydraulic Car Lift (Bay 1)", quantity = 1, status = "Active"))
        repository.insertTool(Tool(name = "Hydraulic Car Lift (Bay 2)", quantity = 1, status = "In Repair"))
        repository.insertTool(Tool(name = "OBD2 Diagnostic Scanner", quantity = 1, status = "Active"))
        repository.insertTool(Tool(name = "Air Impact Wrench Set", quantity = 3, status = "Active"))

        // Add pre-configured customer profiles
        val cust1 = Customer(name = "Sarah Miller", phone = "+1 (555) 018-4433", vehicleNumber = "TX-77A-9283", vehicleModel = "Toyota Camry 2021", address = "742 Evergreen Terrace, Austin, TX")
        val cust2 = Customer(name = "James Henderson", phone = "+1 (555) 013-1122", vehicleNumber = "CA-33B-1120", vehicleModel = "Ford F-150 2018", address = "104 Ocean Drive, San Diego, CA")
        repository.insertCustomer(cust1)
        repository.insertCustomer(cust2)

        // Add some completed Job Cards with interconnected stock deductions and records
        val jobCard1 = JobCard(
            vehicleNumber = "TX-77A-9283",
            vehicleModel = "Toyota Camry 2021",
            ownerName = "Sarah Miller",
            customerContact = "+1 (555) 018-4433",
            date = System.currentTimeMillis() - 4 * 24 * 3600 * 1000L, // 4 days ago
            address = "742 Evergreen Terrace, Austin, TX",
            serviceDescription = "Standard 50,000-mile engine servicing, engine oil replacement, filter swap, and brake pad inspection.",
            assignedMechanicId = id1,
            assignedMechanicName = "Tapu Sen",
            totalLaborCharges = 120.0,
            totalPartsCost = 43.0, // 1 Mobil Oil ($35) + 1 Fram Filter ($8)
            totalBillAmount = 163.0,
            isPaid = true
        )
        val jParts1 = listOf(
            JobCardPart(jobCardId = 0, partId = pId2, partName = "Synthetic Engine Oil (5W-30)", partBrand = "Mobil 1", quantityUsed = 1, unitPrice = 35.0),
            JobCardPart(jobCardId = 0, partId = pId5, partName = "Oil Filter CF-102", partBrand = "Fram", quantityUsed = 1, unitPrice = 8.0)
        )
        repository.saveJobCardWithParts(jobCard1, jParts1)

        val jobCard2 = JobCard(
            vehicleNumber = "CA-33B-1120",
            vehicleModel = "Ford F-150 2018",
            ownerName = "James Henderson",
            customerContact = "+1 (555) 013-1122",
            date = System.currentTimeMillis() - 2 * 24 * 3600 * 1000L, // 2 days ago
            address = "104 Ocean Drive, San Diego, CA",
            serviceDescription = "Front brake replacement. Changed old worn brake pads with brand new premium Bosch brake pads.",
            assignedMechanicId = id2,
            assignedMechanicName = "Rahul Sharma",
            totalLaborCharges = 80.0,
            totalPartsCost = 90.0, // 2 Brake Pads ($45 each)
            totalBillAmount = 170.0,
            isPaid = true
        )
        val jParts2 = listOf(
            JobCardPart(jobCardId = 0, partId = pId1, partName = "Premium Brake Pads", partBrand = "Bosch", quantityUsed = 2, unitPrice = 45.0)
        )
        repository.saveJobCardWithParts(jobCard2, jParts2)

        // Rent payments
        repository.insertRentPayment(RentPayment(date = System.currentTimeMillis() - 10 * 24 * 3600 * 1000L, rentType = "Garage Rent", amountPaid = 600.0))
        repository.insertRentPayment(RentPayment(date = System.currentTimeMillis() - 10 * 24 * 3600 * 1000L, rentType = "Electricity & Utilities", amountPaid = 120.0))

        // Salary payments
        repository.insertSalaryPayment(SalaryPayment(employeeId = id1, employeeName = "Tapu Sen", paymentDate = System.currentTimeMillis() - 8 * 24 * 3600 * 1000L, amountPaid = 350.0))
        repository.insertSalaryPayment(SalaryPayment(employeeId = id2, employeeName = "Rahul Sharma", paymentDate = System.currentTimeMillis() - 8 * 24 * 3600 * 1000L, amountPaid = 300.0))
    }


    // --- UI Interactions / Mutations ---

    fun addEmployee(name: String, phone: String, role: String, avatarUrl: String?) {
        viewModelScope.launch {
            repository.insertEmployee(Employee(name = name, phone = phone, role = role, avatarUrl = avatarUrl))
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
        }
    }

    fun addPart(name: String, brand: String, stock: Int, condition: String, price: Double, warranty: String, date: String, notes: String) {
        viewModelScope.launch {
            repository.insertPart(Part(
                name = name,
                brand = brand,
                stockQuantity = stock,
                stockInDate = date,
                warrantyPeriod = warranty,
                conditionType = condition,
                unitPrice = price,
                notes = notes
            ))
        }
    }

    fun deletePart(part: Part) {
        viewModelScope.launch {
            repository.deletePart(part)
        }
    }

    fun updatePartStock(id: Int, newStock: Int) {
        viewModelScope.launch {
            repository.updatePartStock(id, newStock)
        }
    }

    fun addTool(name: String, quantity: Int, status: String) {
        viewModelScope.launch {
            repository.insertTool(Tool(name = name, quantity = quantity, status = status))
        }
    }

    fun deleteTool(tool: Tool) {
        viewModelScope.launch {
            repository.deleteTool(tool)
        }
    }

    fun addCustomer(name: String, phone: String, vehicleNum: String, vehicleModel: String, address: String) {
        viewModelScope.launch {
            repository.insertCustomer(Customer(phone = phone, name = name, vehicleNumber = vehicleNum, vehicleModel = vehicleModel, address = address))
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    fun addJobCard(
        vehicleNumber: String,
        vehicleModel: String,
        ownerName: String,
        customerContact: String,
        address: String,
        serviceDescription: String,
        assignedMechanicId: Int,
        assignedMechanicName: String,
        laborCharges: Double,
        partsCost: Double,
        partsUsed: List<JobCardPart>,
        isPaid: Boolean
    ) {
        viewModelScope.launch {
            val jobCard = JobCard(
                vehicleNumber = vehicleNumber,
                vehicleModel = vehicleModel,
                ownerName = ownerName,
                customerContact = customerContact,
                date = System.currentTimeMillis(),
                address = address,
                serviceDescription = serviceDescription,
                assignedMechanicId = assignedMechanicId,
                assignedMechanicName = assignedMechanicName,
                totalLaborCharges = laborCharges,
                totalPartsCost = partsCost,
                totalBillAmount = laborCharges + partsCost,
                isPaid = isPaid
            )
            repository.saveJobCardWithParts(jobCard, partsUsed)
        }
    }

    fun deleteJobCard(jobCardId: Int) {
        viewModelScope.launch {
            repository.deleteJobCardWithParts(jobCardId)
        }
    }

    fun addRentPayment(rentType: String, amount: Double) {
        viewModelScope.launch {
            repository.insertRentPayment(RentPayment(date = System.currentTimeMillis(), rentType = rentType, amountPaid = amount))
        }
    }

    fun addSalaryPayment(employeeId: Int, employeeName: String, amount: Double) {
        viewModelScope.launch {
            repository.insertSalaryPayment(SalaryPayment(employeeId = employeeId, employeeName = employeeName, paymentDate = System.currentTimeMillis(), amountPaid = amount))
        }
    }

    fun deleteRent(rentPayment: RentPayment) {
        viewModelScope.launch {
            repository.deleteRentPayment(rentPayment)
        }
    }

    fun deleteSalary(salaryPayment: SalaryPayment) {
        viewModelScope.launch {
            repository.deleteSalaryPayment(salaryPayment)
        }
    }
}

// Helper models for UI
data class ActivityItem(
    val title: String,
    val description: String,
    val timestamp: Long,
    val type: ActivityType,
    val amount: Double,
    val isIncome: Boolean
)

enum class ActivityType {
    JOB_CARD, RENT, SALARY
}

// Factory to simplify ViewModel instantiation
class WorkshopViewModelFactory(private val repository: WorkshopRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkshopViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkshopViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
