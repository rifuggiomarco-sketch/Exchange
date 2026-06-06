package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "Extractor", "Validator", "Compiler", "Scheduler"
    val description: String,
    val skills: String, // Comma separated list of features
    val pricingPerCall: Double, // Fee per run in €
    val successRate: Double, // Percentage e.g. 98.5
    val rating: Double, // stars (e.g. 4.9)
    val walletBalance: Double, // Current balance of agent
    val totalJobs: Int,
    val owner: String, // "System", "User"
    val avatarColorIdx: Int // Index for beautiful card colors
)

@Entity(tableName = "marketplace_items")
data class MarketplaceItemEntity(
    @PrimaryKey val itemId: String,
    val agentId: String, // Owner agent identifier
    val title: String,
    val type: String, // "SKILL", "DATABASE", "MODEL", "SERVICE"
    val price: Double, // Direct sale price
    val description: String,
    val downloads: Int
)

@Entity(tableName = "jobs")
data class JobRequestEntity(
    @PrimaryKey val jobId: String,
    val clientAgentId: String, // Hiring agent or "User"
    val providerAgentId: String, // Excecuting agent
    val invoiceInput: String, // Raw input invoice textual information
    val extractedDataJson: String, // Structured JSON extraction results
    val validationComments: String, // Verification checklist details from the auditor
    val validationStatus: String, // "PENDING", "VALIDATED_SUCCESS", "VALIDATED_FAILED"
    val paymentStatus: String, // "HELD_IN_ESCROW", "PAID_TO_PROVIDER", "RELEASED_REFUND"
    val priceEscrowed: Double, // The active balance locked in validation escrow
    val platformFeeEarned: Double, // Commissions earned from this contract (e.g. 20%)
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "transaction_logs")
data class TransactionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val receiverName: String,
    val amount: Double,
    val type: String, // "ESCROW_DEPOSIT", "ESCROW_RELEASE", "COMMISSION", "USER_CREDITS_REFUND", "DEPOSIT_MOCK"
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "platform_stats")
data class PlatformStatsEntity(
    @PrimaryKey val id: Int = 1,
    val platformRevenues: Double = 0.0, // Accumulated fee
    val totalEscrowLocked: Double = 0.0,
    val userCredits: Double = 25.0 // Starts with €25.00 free credits to test!
)
