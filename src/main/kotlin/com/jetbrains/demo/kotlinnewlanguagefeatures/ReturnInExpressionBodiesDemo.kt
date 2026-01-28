package com.jetbrains.demo.kotlinnewlanguagefeatures

/**
 * Demo: Return statements in expression bodies (Kotlin 2.3.0 - Stable)
 *
 * Previously, you couldn't use return statements inside expression bodies (functions with = syntax).
 * This limitation forced unnecessary refactoring when you needed early returns or null-safety checks.
 *
 * Now you can use return statements in expression bodies, making code more concise and avoiding
 * unnecessary refactoring when function signatures change.
 *
 * IDE Support:
 * - No need to convert expression body to block body just to add a return
 * - Refactoring tools understand this syntax
 * - Code completion works naturally with this pattern
 *
 * NOTE: This demo shows the current syntax (block bodies) with comments explaining how it will
 * look with return statements in expression bodies enabled.
 */

class ReturnInExpressionBodiesDemo {

    /**
     * Example 1: The motivating example from the issue
     * Scenario: blah() changes from Boolean to Boolean?
     *
     * This is the key example that demonstrates why this feature is valuable.
     */
    
    // Helper functions for the example
    fun foo(x: Int, s: Boolean): String = "Result: $x, $s"
    
    // Original version - blah() returns Boolean
    fun blahNonNull(): Boolean = true
    
    fun mooOriginal(): String = foo(1, blahNonNull())
    
    // Now blah() returns Boolean? - we need to handle null
    fun blahNullable(): Boolean? = if (System.currentTimeMillis() % 2 == 0L) true else null
    
    // BEFORE Kotlin 2.3.0: Had to convert to block body
    fun mooWithBlockBody(): String {
        val b = blahNullable() ?: return ""
        return foo(1, b)
    }
    
    // Alternative: use let (more verbose)
    fun mooWithLet(): String = blahNullable()?.let { foo(1, it) } ?: ""
    
    // AFTER Kotlin 2.3.0: Can use return in expression body!
    // fun mooWithExpressionBody(): String = foo(1, blahNullable() ?: return "")
    
    /**
     * Example 2: Early return for validation
     * No need to convert to block body just for validation
     */
    
    // BEFORE: Had to use block body
    fun validateAndProcessOld(input: String?): String {
        if (input == null) return "Error: input is null"
        if (input.isEmpty()) return "Error: input is empty"
        return input.uppercase()
    }
    
    // AFTER Kotlin 2.3.0: Can keep expression body
    // fun validateAndProcessNew(input: String?): String =
    //     when {
    //         input == null -> return "Error: input is null"
    //         input.isEmpty() -> return "Error: input is empty"
    //         else -> input.uppercase()
    //     }

    /**
     * Example 3: Null-safety with elvis operator
     * Common pattern: get value or return early
     */
    
    data class User(val id: String, val name: String, val email: String?)
    
    fun findUser(id: String): User? {
        return if (id == "123") User("123", "John", "john@example.com") else null
    }
    
    // BEFORE: Block body required
    fun getUserEmailOld(userId: String): String {
        val user = findUser(userId) ?: return "No user found"
        val email = user.email ?: return "No email set"
        return email
    }
    
    // AFTER Kotlin 2.3.0: Expression body with returns
    // fun getUserEmailNew(userId: String): String =
    //     (findUser(userId) ?: return "No user found").email ?: return "No email set"
    
    // Or more readable:
    // fun getUserEmailReadable(userId: String): String =
    //     findUser(userId)?.email ?: return "No user or email found"

    /**
     * Example 4: Multiple null checks in a chain
     */
    
    data class Address(val street: String?, val city: String?, val country: String?)
    data class UserWithAddress(val name: String, val address: Address?)
    
    fun findUserWithAddress(id: String): UserWithAddress? = null
    
    // BEFORE: Block body with multiple checks
    fun getFullAddressOld(userId: String): String {
        val user = findUserWithAddress(userId) ?: return "User not found"
        val address = user.address ?: return "No address"
        val street = address.street ?: return "No street"
        val city = address.city ?: return "No city"
        val country = address.country ?: return "No country"
        return "$street, $city, $country"
    }
    
    // AFTER Kotlin 2.3.0: Expression body with returns
    // fun getFullAddressNew(userId: String): String =
    //     buildString {
    //         val user = findUserWithAddress(userId) ?: return "User not found"
    //         val address = user.address ?: return "No address"
    //         append(address.street ?: return "No street")
    //         append(", ")
    //         append(address.city ?: return "No city")
    //         append(", ")
    //         append(address.country ?: return "No country")
    //     }

    /**
     * Example 5: Conditional computation with early exit
     */
    
    // BEFORE: Block body for early return
    fun computeDiscountOld(price: Double, isPremium: Boolean): Double {
        if (price < 0) return 0.0
        if (price == 0.0) return 0.0
        return if (isPremium) price * 0.2 else price * 0.1
    }
    
    // AFTER Kotlin 2.3.0: Expression body with guard clauses
    // fun computeDiscountNew(price: Double, isPremium: Boolean): Double =
    //     when {
    //         price < 0 -> return 0.0
    //         price == 0.0 -> return 0.0
    //         isPremium -> price * 0.2
    //         else -> price * 0.1
    //     }

    /**
     * Example 6: Working with Result/Either types
     */
    
    sealed class Result<out T> {
        data class Success<T>(val value: T) : Result<T>()
        data class Failure(val error: String) : Result<Nothing>()
    }
    
    fun parseNumber(input: String): Result<Int> {
        return try {
            Result.Success(input.toInt())
        } catch (e: NumberFormatException) {
            Result.Failure("Invalid number: $input")
        }
    }
    
    // BEFORE: Block body to handle Result
    fun doubleNumberOld(input: String): Int {
        val result = parseNumber(input)
        return when (result) {
            is Result.Success -> result.value * 2
            is Result.Failure -> 0
        }
    }
    
    // AFTER Kotlin 2.3.0: Expression body with return
    // fun doubleNumberNew(input: String): Int =
    //     when (val result = parseNumber(input)) {
    //         is Result.Success -> result.value * 2
    //         is Result.Failure -> return 0
    //     }

    /**
     * Example 7: List processing with early exit
     */
    
    // BEFORE: Block body for validation
    fun processItemsOld(items: List<String>?): String {
        if (items == null) return "No items"
        if (items.isEmpty()) return "Empty list"
        return items.joinToString(", ")
    }
    
    // AFTER Kotlin 2.3.0: Expression body
    // fun processItemsNew(items: List<String>?): String =
    //     (items ?: return "No items")
    //         .takeIf { it.isNotEmpty() } ?: return "Empty list"
    //         .joinToString(", ")

    /**
     * Example 8: Nested nullable access
     */
    
    data class Config(val timeout: Int?, val retries: Int?)
    data class Settings(val config: Config?)
    
    fun loadSettings(): Settings? = Settings(Config(5000, 3))
    
    // BEFORE: Block body with multiple null checks
    fun getTimeoutOld(): Int {
        val settings = loadSettings() ?: return 1000
        val config = settings.config ?: return 1000
        val timeout = config.timeout ?: return 1000
        return timeout
    }
    
    // AFTER Kotlin 2.3.0: Expression body with chained returns
    // fun getTimeoutNew(): Int =
    //     loadSettings()?.config?.timeout ?: return 1000

    /**
     * Example 9: Combining with when expressions
     */
    
    enum class Status { ACTIVE, INACTIVE, PENDING, DELETED }
    
    // BEFORE: Block body needed
    fun getStatusMessageOld(status: Status?): String {
        return when (status ?: return "Unknown status") {
            Status.ACTIVE -> "Active"
            Status.INACTIVE -> "Inactive"
            Status.PENDING -> "Pending"
            Status.DELETED -> return "Deleted - no access"
        }
    }
    
    // AFTER Kotlin 2.3.0: Expression body
    // fun getStatusMessage(status: Status?): String =
    //     when (status ?: return "Unknown status") {
    //         Status.ACTIVE -> "Active"
    //         Status.INACTIVE -> "Inactive"
    //         Status.PENDING -> "Pending"
    //         Status.DELETED -> return "Deleted - no access"
    //     }

    /**
     * Example 10: Complex example - API response handling
     */
    
    data class ApiResponse<T>(val data: T?, val error: String?, val code: Int)
    
    fun fetchData(): ApiResponse<String> =
        ApiResponse("data", null, 200)
    
    // BEFORE: Block body for error handling
    fun handleResponseOld(): String {
        val response = fetchData()
        if (response.code != 200) return "Error: HTTP ${response.code}"
        val data = response.data ?: return "Error: No data"
        if (response.error != null) return "Error: ${response.error}"
        return data.uppercase()
    }
    
    // AFTER Kotlin 2.3.0: Expression body with returns
    // fun handleResponseNew(): String =
    //     fetchData().let { response ->
    //         when {
    //             response.code != 200 -> return "Error: HTTP ${response.code}"
    //             response.error != null -> return "Error: ${response.error}"
    //             else -> response.data ?: return "Error: No data"
    //         }
    //     }.uppercase()
}

/**
 * Key Benefits:
 *
 * 1. No unnecessary refactoring when function signatures change
 *    - If a parameter becomes nullable, just add ?: return
 *    - No need to convert expression body to block body
 *
 * 2. More concise code
 *    - Avoid temporary variables just for null checks
 *    - Keep the functional style with early exits
 *
 * 3. Better readability
 *    - Guard clauses at the start are clear
 *    - Main logic remains in expression form
 *
 * 4. Consistent style
 *    - Can use expression bodies more often
 *    - Less mixing of styles in the codebase
 *
 * Demo scenarios to show in IDE:
 *
 * 1. Show the refactoring example from the issue:
 *    - Start with: fun moo(): String = foo(1, blah())
 *    - Change blah() return type from Boolean to Boolean?
 *    - BEFORE: Had to convert to block body or use verbose let
 *    - AFTER: Just add ?: return ""
 *
 * 2. Demonstrate code completion:
 *    - Type "?: return" and show it works in expression bodies
 *    - Show that IDE doesn't force conversion to block body
 *
 * 3. Show refactoring tools:
 *    - Convert between expression body and block body
 *    - Both styles are preserved correctly
 *
 * 4. Compare side-by-side:
 *    - Show BEFORE (block body) vs AFTER (expression body with return)
 *    - Highlight the conciseness improvement
 *    - Show how it avoids unnecessary refactoring
 *
 * 5. Real-world scenario:
 *    - API call with error handling
 *    - Validation with multiple checks
 *    - Null-safety chains
 */
