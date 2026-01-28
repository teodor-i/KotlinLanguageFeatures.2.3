package com.jetbrains.demo.kotlinnewlanguagefeatures

/**
 * Demo: Context-sensitive resolution (Kotlin 2.3.0 - Experimental)
 *
 * This feature improves type inference in contexts where the expected type is known.
 * You can now omit the class/enum prefix when the compiler can infer it from context.
 * This makes code more concise, especially when working with enums and sealed classes.
 *
 * IDE Support:
 * - Smart completion: Suggests entries without prefix when type is known
 * - Code action: Can add/remove prefixes as needed
 * - Refactoring: Maintains correctness when simplifying code
 *
 * NOTE: This demo shows the current syntax with comments explaining how it will
 * look with context-sensitive resolution enabled.
 */

// Enums for demonstration
enum class HttpStatus {
    OK,
    CREATED,
    BAD_REQUEST,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    INTERNAL_SERVER_ERROR
}

enum class LogLevel {
    TRACE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    FATAL
}

enum class OrderStatus {
    PENDING,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED
}

// Sealed classes for demonstration
sealed class Result<out T> {
    data class Success<T>(val value: T) : Result<T>()
    data class Error(val message: String, val code: Int) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}

sealed class NetworkState {
    data object Connected : NetworkState()
    data object Disconnected : NetworkState()
    data class Error(val reason: String) : NetworkState()
}

class ContextSensitiveResolutionDemo {

    /**
     * Example 1: Enum in function parameters
     * OLD: Required HttpStatus.OK
     * NEW: Just OK when type is clear from context
     */
    fun handleResponse(status: HttpStatus, body: String): String {
        return when (status) {
            // NEW syntax would be: OK -> "Success: $body"
            HttpStatus.OK -> "Success: $body"
            HttpStatus.CREATED -> "Resource created: $body"
            HttpStatus.BAD_REQUEST -> "Invalid request"
            HttpStatus.UNAUTHORIZED -> "Authentication required"
            HttpStatus.FORBIDDEN -> "Access denied"
            HttpStatus.NOT_FOUND -> "Resource not found"
            HttpStatus.INTERNAL_SERVER_ERROR -> "Server error"
        }
    }

    fun makeRequest(): String {
        // OLD: handleResponse(HttpStatus.OK, "data")
        // NEW: handleResponse(OK, "data")
        return handleResponse(HttpStatus.OK, "data")
    }

    /**
     * Example 2: Enum in return statements
     * The return type makes the enum type clear
     */
    fun determineLogLevel(isProduction: Boolean, hasError: Boolean): LogLevel {
        // OLD: return LogLevel.ERROR
        // NEW: return ERROR (type inferred from function return type)
        return when {
            hasError -> LogLevel.ERROR
            isProduction -> LogLevel.WARN
            else -> LogLevel.DEBUG
        }
    }

    /**
     * Example 3: Enum in collections
     * The collection type parameter makes the enum type clear
     */
    fun getValidStatuses(): List<HttpStatus> {
        // OLD: listOf(HttpStatus.OK, HttpStatus.CREATED)
        // NEW: listOf(OK, CREATED)
        return listOf(HttpStatus.OK, HttpStatus.CREATED)
    }

    fun getErrorStatuses(): Set<HttpStatus> {
        // NEW syntax would omit HttpStatus prefix
        return setOf(
            HttpStatus.BAD_REQUEST,
            HttpStatus.UNAUTHORIZED,
            HttpStatus.FORBIDDEN,
            HttpStatus.NOT_FOUND,
            HttpStatus.INTERNAL_SERVER_ERROR
        )
    }

    /**
     * Example 4: Enum in maps
     * The map key type makes the enum type clear
     */
    fun getStatusMessages(): Map<HttpStatus, String> {
        // OLD: mapOf(HttpStatus.OK to "Success", ...)
        // NEW: mapOf(OK to "Success", ...)
        return mapOf(
            HttpStatus.OK to "Request successful",
            HttpStatus.CREATED to "Resource created successfully",
            HttpStatus.BAD_REQUEST to "Invalid request parameters",
            HttpStatus.NOT_FOUND to "Requested resource not found"
        )
    }

    /**
     * Example 5: Sealed class in function parameters
     * Type is clear from the parameter type
     */
    fun <T> processResult(result: Result<T>, onSuccess: (T) -> Unit) {
        when (result) {
            // NEW syntax: is Success -> onSuccess(result.value)
            is Result.Success -> onSuccess(result.value)
            is Result.Error -> println("Error: ${result.message}")
            Result.Loading -> println("Loading...")
        }
    }

    fun fetchData(): Result<String> {
        // OLD: return Result.Success("data")
        // NEW: return Success("data")
        return Result.Success("data")
    }

    /**
     * Example 6: Sealed class in when expressions
     */
    fun getNetworkMessage(state: NetworkState): String {
        return when (state) {
            // NEW syntax would omit NetworkState prefix
            NetworkState.Connected -> "Connected to network"
            NetworkState.Disconnected -> "No network connection"
            is NetworkState.Error -> "Network error: ${state.reason}"
        }
    }

    /**
     * Example 7: Enum in default parameters
     * Parameter type makes the default value type clear
     */
    fun log(
        message: String,
        // OLD: level: LogLevel = LogLevel.INFO
        // NEW: level: LogLevel = INFO
        level: LogLevel = LogLevel.INFO
    ) {
        println("[$level] $message")
    }

    fun createOrder(
        items: List<String>,
        // NEW syntax: status: OrderStatus = PENDING
        status: OrderStatus = OrderStatus.PENDING
    ): Order {
        return Order(generateOrderId(), items, status)
    }

    /**
     * Example 8: Enum in property initialization
     */
    class ApiResponse(
        val data: String,
        // OLD: val status: HttpStatus = HttpStatus.OK
        // NEW: val status: HttpStatus = OK
        val status: HttpStatus = HttpStatus.OK
    )

    class Logger(
        // NEW syntax: val minLevel: LogLevel = INFO
        val minLevel: LogLevel = LogLevel.INFO
    ) {
        fun shouldLog(level: LogLevel): Boolean {
            return level.ordinal >= minLevel.ordinal
        }
    }

    /**
     * Example 9: Enum in comparisons
     * Type is inferred from the variable being compared
     */
    fun isSuccessful(status: HttpStatus): Boolean {
        // OLD: status == HttpStatus.OK || status == HttpStatus.CREATED
        // NEW: status == OK || status == CREATED
        return status == HttpStatus.OK || status == HttpStatus.CREATED
    }

    fun canRetry(status: HttpStatus): Boolean {
        // NEW syntax: status in setOf(INTERNAL_SERVER_ERROR, BAD_REQUEST)
        return status in setOf(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.BAD_REQUEST)
    }

    /**
     * Example 10: Nested contexts with multiple types
     * Shows how context-sensitive resolution works with multiple enum/sealed types
     */
    fun processOrder(orderId: String): Result<OrderStatus> {
        val order = findOrder(orderId)
        
        return if (order != null) {
            // OLD: Result.Success(OrderStatus.CONFIRMED)
            // NEW: Success(CONFIRMED) - both types inferred!
            Result.Success(OrderStatus.CONFIRMED)
        } else {
            // NEW syntax: Error("Order not found", 404)
            Result.Error("Order not found", 404)
        }
    }

    /**
     * Example 11: Enum in lambda parameters
     * Lambda parameter type makes enum type clear
     */
    fun filterByStatus(
        orders: List<Order>,
        predicate: (OrderStatus) -> Boolean
    ): List<Order> {
        return orders.filter { predicate(it.status) }
    }

    fun getActiveOrders(orders: List<Order>): List<Order> {
        // OLD: { it == OrderStatus.PENDING || it == OrderStatus.CONFIRMED }
        // NEW: { it == PENDING || it == CONFIRMED }
        return filterByStatus(orders) { 
            it == OrderStatus.PENDING || it == OrderStatus.CONFIRMED 
        }
    }

    /**
     * Example 12: Sealed class with generics
     * Shows context-sensitive resolution with generic types
     */
    fun <T> combineResults(
        result1: Result<T>,
        result2: Result<T>,
        combine: (T, T) -> T
    ): Result<T> {
        return when {
            result1 is Result.Success && result2 is Result.Success ->
                // NEW syntax: Success(combine(result1.value, result2.value))
                Result.Success(combine(result1.value, result2.value))
            result1 is Result.Error -> result1
            result2 is Result.Error -> result2
            // NEW syntax: Loading
            else -> Result.Loading
        }
    }

    // Helper classes and functions
    data class Order(
        val id: String,
        val items: List<String>,
        val status: OrderStatus
    )

    private fun generateOrderId(): String = "ORD-${System.currentTimeMillis()}"
    
    private fun findOrder(orderId: String): Order? {
        // Simulate database lookup
        return null
    }
}

/**
 * Demo scenarios to show in IDE:
 *
 * 1. Type the first letter of an enum entry (e.g., 'O' for OK) in a context
 *    where HttpStatus is expected
 *    - Show that completion suggests 'OK' instead of 'HttpStatus.OK'
 *    - Demonstrate this in: function calls, return statements, collections
 *
 * 2. Show code action to add/remove prefix
 *    - Right-click on 'HttpStatus.OK' -> "Remove redundant qualifier"
 *    - Right-click on 'OK' -> "Add explicit qualifier"
 *
 * 3. Demonstrate refactoring that maintains correctness
 *    - Change function parameter type and see how enum references adapt
 *
 * 4. Show how it works with sealed classes
 *    - Type 'S' in a context expecting Result<T> and see 'Success' suggested
 *
 * 5. Compare old vs new style side by side
 *    - Show the same code with and without context-sensitive resolution
 *
 * 6. Show completion in different positions:
 *    - Function parameters: handleResponse(|, "data")
 *    - Return statements: return |
 *    - Collections: listOf(|)
 *    - When expressions: when (status) { | -> }
 *    - Default parameters: fun foo(status: HttpStatus = |)
 *    - Comparisons: if (status == |)
 */
