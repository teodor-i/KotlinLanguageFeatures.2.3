package com.jetbrains.demo.kotlinnewlanguagefeatures

/**
 * Demo: Unused return value checker (Kotlin 2.3.0 - Experimental)
 *
 * This feature detects when a function's return value is ignored but should be used.
 * It helps catch bugs where important results (like validation results, error codes,
 * or modified collections) are accidentally discarded.
 *
 * IDE Support:
 * - Inspection: Warns when a return value is unused
 * - Quick Fix: Assigns the result to a variable or uses it appropriately
 */

data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String>
)

data class User(
    val id: String,
    val name: String,
    val email: String
)

class UnusedReturnValueDemo {

    /**
     * Example 1: Validation result that should not be ignored
     * Common bug: calling validation but not checking the result
     */
    fun validateEmail(email: String): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (!email.contains("@")) {
            errors.add("Email must contain @")
        }
        if (email.length < 5) {
            errors.add("Email too short")
        }
        
        return ValidationResult(errors.isEmpty(), errors)
    }

    fun registerUser(name: String, email: String): User? {
        // BAD: Validation result is ignored! IDE will warn about this
        // validateEmail(email)
        
        // GOOD: Use the validation result
        val validation = validateEmail(email)
        if (!validation.isValid) {
            println("Validation failed: ${validation.errors}")
            return null
        }
        
        return User(generateId(), name, email)
    }

    /**
     * Example 2: Collection operations that return new collections
     * Common bug: thinking operations modify in place
     */
    fun processItems(items: List<String>): List<String> {
        val mutableItems = items.toMutableList()
        
        // BAD: filter() returns a new list, doesn't modify mutableItems
        // mutableItems.filter { it.isNotEmpty() }
        
        // GOOD: Assign the result
        val filtered = mutableItems.filter { it.isNotEmpty() }
        
        // BAD: map() returns a new list
        // filtered.map { it.uppercase() }
        
        // GOOD: Return the result
        return filtered.map { it.uppercase() }
    }

    /**
     * Example 3: Builder pattern where intermediate results matter
     */
    class QueryBuilder {
        private val conditions = mutableListOf<String>()
        
        fun where(condition: String): QueryBuilder {
            conditions.add(condition)
            return this
        }
        
        fun and(condition: String): QueryBuilder {
            conditions.add("AND $condition")
            return this
        }
        
        fun build(): String = conditions.joinToString(" ")
    }

    fun buildQuery(): String {
        val builder = QueryBuilder()
        
        // BAD: Ignoring the returned builder (breaks the chain)
        // builder.where("status = 'active'")
        // builder.and("age > 18")
        
        // GOOD: Use the returned builder
        return builder
            .where("status = 'active'")
            .and("age > 18")
            .build()
    }

    /**
     * Example 4: Error codes that should be checked
     */
    enum class OperationResult {
        SUCCESS,
        FAILURE,
        PARTIAL_SUCCESS,
        RETRY_NEEDED
    }

    fun saveToDatabase(data: String): OperationResult {
        // Simulate database operation
        return if (data.isNotEmpty()) {
            OperationResult.SUCCESS
        } else {
            OperationResult.FAILURE
        }
    }

    fun processData(data: String) {
        // BAD: Ignoring the operation result
        // saveToDatabase(data)
        
        // GOOD: Check the result and handle accordingly
        val result = saveToDatabase(data)
        when (result) {
            OperationResult.SUCCESS -> println("Data saved successfully")
            OperationResult.FAILURE -> println("Failed to save data")
            OperationResult.PARTIAL_SUCCESS -> println("Partially saved, retrying...")
            OperationResult.RETRY_NEEDED -> println("Retry needed")
        }
    }

    /**
     * Example 5: String operations that return new strings
     */
    fun sanitizeInput(input: String): String {
        var result = input
        
        // BAD: These return new strings, don't modify result
        // result.trim()
        // result.lowercase()
        // result.replace("[^a-zA-Z0-9]".toRegex(), "")
        
        // GOOD: Chain the operations and assign
        result = result
            .trim()
            .lowercase()
            .replace("[^a-zA-Z0-9]".toRegex(), "")
        
        return result
    }

    /**
     * Example 6: Optional values that should be handled
     */
    fun findUserById(id: String): User? {
        // Simulate database lookup
        return if (id == "123") {
            User("123", "John Doe", "john@example.com")
        } else {
            null
        }
    }

    fun displayUserInfo(userId: String) {
        // BAD: Ignoring the nullable result
        // findUserById(userId)
        
        // GOOD: Handle the nullable result
        val user = findUserById(userId)
        if (user != null) {
            println("User: ${user.name} (${user.email})")
        } else {
            println("User not found")
        }
    }

    /**
     * Example 7: Copying with modifications
     */
    data class Config(
        val timeout: Int,
        val retries: Int,
        val debug: Boolean
    )

    fun updateConfig(config: Config): Config {
        // BAD: copy() returns a new instance, doesn't modify config
        // config.copy(timeout = 5000)
        
        // GOOD: Return or use the new instance
        val updatedConfig = config.copy(timeout = 5000, retries = 3)
        return updatedConfig
    }

    /**
     * Example 8: Async operations that return important handles
     */
    interface Task {
        fun cancel()
        fun isCompleted(): Boolean
    }

    fun scheduleTask(action: () -> Unit): Task {
        return object : Task {
            private var completed = false
            
            override fun cancel() {
                completed = true
            }
            
            override fun isCompleted() = completed
        }
    }

    fun runBackgroundJob() {
        // BAD: Ignoring the task handle means you can't cancel or check status
        // scheduleTask { println("Background work") }
        
        // GOOD: Keep the task reference for later use
        val task = scheduleTask { println("Background work") }
        
        // Now you can manage the task
        if (!task.isCompleted()) {
            println("Task is still running")
        }
    }

    // Helper function
    private fun generateId(): String = System.currentTimeMillis().toString()
}

/**
 * Demo scenarios to show in IDE:
 *
 * 1. Show inspection highlighting unused return values
 * 2. Show quick fix to assign result to a variable
 * 3. Show quick fix to use result in a chain
 * 4. Demonstrate how it catches common bugs with collections
 * 5. Show how it helps with validation and error handling
 * 6. Demonstrate builder pattern issues
 */
