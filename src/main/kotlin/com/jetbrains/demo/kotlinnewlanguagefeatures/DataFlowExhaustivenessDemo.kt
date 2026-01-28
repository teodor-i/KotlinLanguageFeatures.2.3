package com.jetbrains.demo.kotlinnewlanguagefeatures

/**
 * Demo: Data-flow based exhaustiveness checking (Kotlin 2.3.0 - Stable)
 *
 * This feature improves exhaustiveness checking by analyzing data flow.
 * The compiler now understands when all cases are covered even without explicit else branches,
 * based on the control flow analysis.
 *
 * IDE Support:
 * - Inspection: Warns when exhaustiveness can be improved
 * - Quick Fix: Adds missing branches or removes unnecessary else
 */

sealed class PaymentStatus {
    data object Pending : PaymentStatus()
    data object Completed : PaymentStatus()
    data object Failed : PaymentStatus()
    data object Refunded : PaymentStatus()
}

sealed class UserRole {
    data object Admin : UserRole()
    data object Moderator : UserRole()
    data object User : UserRole()
    data object Guest : UserRole()
}

class DataFlowExhaustivenessDemo {

    /**
     * Example 1: Smart exhaustiveness with early returns
     * Before: Required an else branch even though all cases are covered
     * After: Compiler recognizes exhaustiveness through data flow
     */
    fun getPaymentMessage(status: PaymentStatus): String {
        // Early returns for some cases
        if (status is PaymentStatus.Pending) return "Payment is being processed"
        if (status is PaymentStatus.Completed) return "Payment successful"
        
        // When expression now knows only Failed and Refunded are possible
        return when (status) {
            is PaymentStatus.Failed -> "Payment failed"
            is PaymentStatus.Refunded -> "Payment refunded"
            // No else needed! Compiler knows all cases are covered
            is PaymentStatus.Pending -> error("Already handled")
            is PaymentStatus.Completed -> error("Already handled")
        }
    }

    /**
     * Example 2: Exhaustiveness with nullable types and smart casts
     */
    fun processUserAction(role: UserRole?, action: String): String {
        // Null check eliminates null case
        if (role == null) return "Guest access only"
        
        // After null check, compiler knows role is non-null
        return when (role) {
            is UserRole.Admin -> "Admin: $action allowed"
            is UserRole.Moderator -> "Moderator: $action requires approval"
            is UserRole.User -> "User: $action submitted"
            is UserRole.Guest -> "Guest: $action denied"
            // Exhaustive without else!
        }
    }

    /**
     * Example 3: Complex data flow with multiple conditions
     */
    fun calculateDiscount(status: PaymentStatus, isPremium: Boolean): Double {
        // Handle special cases first
        if (status is PaymentStatus.Failed || status is PaymentStatus.Refunded) {
            return 0.0
        }
        
        // Now compiler knows only Pending and Completed are possible
        val baseDiscount = when (status) {
            is PaymentStatus.Pending -> 0.05
            is PaymentStatus.Completed -> 0.10
            is PaymentStatus.Failed -> error("Already handled")
            is PaymentStatus.Refunded -> error("Already handled")
        }
        
        return if (isPremium) baseDiscount * 2 else baseDiscount
    }

    /**
     * Example 4: Exhaustiveness with boolean conditions
     */
    fun getAccessLevel(role: UserRole): Int {
        val isPrivileged = role is UserRole.Admin || role is UserRole.Moderator
        
        if (isPrivileged) {
            return when (role) {
                is UserRole.Admin -> 100
                is UserRole.Moderator -> 50
                // No need to handle User and Guest here
                else -> error("Unreachable")
            }
        }
        
        // Compiler knows role is User or Guest here
        return when (role) {
            is UserRole.User -> 10
            is UserRole.Guest -> 1
            is UserRole.Admin -> error("Already handled")
            is UserRole.Moderator -> error("Already handled")
        }
    }

    /**
     * Example 5: Nested exhaustiveness checking
     */
    fun getStatusPriority(status: PaymentStatus, isUrgent: Boolean): String {
        when {
            status is PaymentStatus.Failed -> return "HIGH: Failed payment"
            status is PaymentStatus.Pending && isUrgent -> return "HIGH: Urgent pending"
            status is PaymentStatus.Pending -> return "MEDIUM: Normal pending"
        }
        
        // Compiler knows: status is Completed or Refunded
        return when (status) {
            is PaymentStatus.Completed -> "LOW: Completed"
            is PaymentStatus.Refunded -> "MEDIUM: Refunded"
            is PaymentStatus.Failed -> error("Already handled")
            is PaymentStatus.Pending -> error("Already handled")
        }
    }
}

/**
 * Demo scenarios to show in IDE:
 *
 * 1. Show inspection highlighting when else is unnecessary
 * 2. Show quick fix to remove redundant else branch
 * 3. Show inspection when a case is missing
 * 4. Show quick fix to add missing branches
 * 5. Demonstrate how refactoring maintains exhaustiveness
 */
